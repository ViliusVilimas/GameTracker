package lt.viko.eif.GameTracker.service;

import lt.viko.eif.GameTracker.dto.SteamDtos;
import lt.viko.eif.GameTracker.entity.Game;
import lt.viko.eif.GameTracker.entity.PopularGame;
import lt.viko.eif.GameTracker.repository.GameRepository;
import lt.viko.eif.GameTracker.repository.PopularGameRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Concrete implementation of the popular game synchronization engine.
 * This service coordinates pulling data from SteamSpy and official Steam APIs,
 * maps them to internal domain entities, and handles transactional slicing to optimize persistence cycles.
 */
@Service
public class PopularGameSyncServiceImpl implements PopularGameSyncService {

    private static final Logger log = LoggerFactory.getLogger(PopularGameSyncServiceImpl.class);

    private final SteamSpyApiService steamSpyApiService;
    private final SteamApiService steamApiService;
    private final DataPersistenceService dataPersistenceService;
    private final PopularGameRepository popularGameRepository;
    private final GameRepository gameRepository;

    /**
     * Constructs the synchronization engine with necessary api services and persistence repositories.
     *
     * @param steamSpyApiService     the external api client for retrieving trendy game summaries and metadata
     * @param steamApiService        the external api client for retrieving global telemetry metrics like achievements
     * @param dataPersistenceService the orchestration layer facilitating safe cross-entity structural saving operations
     * @param popularGameRepository  the repository abstraction managing the leaderboard entity context
     * @param gameRepository          the repository abstraction managing primary title data structures
     */
    public PopularGameSyncServiceImpl(SteamSpyApiService steamSpyApiService,
                                      SteamApiService steamApiService,
                                      DataPersistenceService dataPersistenceService,
                                      PopularGameRepository popularGameRepository,
                                      GameRepository gameRepository) {
        this.steamSpyApiService = steamSpyApiService;
        this.steamApiService = steamApiService;
        this.dataPersistenceService = dataPersistenceService;
        this.popularGameRepository = popularGameRepository;
        this.gameRepository = gameRepository;
    }

    /**
     * {@inheritDoc}
     * <p>
     * This implementation manages the top-level orchestration transaction. It begins by clearing the previous
     * snapshot historical records. Then, it iterates through external api data logs, streaming standalone items
     * into isolated sub-transactions up to a fixed rank cap of 100.
     * </p>
     */
    @Override
    @Transactional
    public void syncTop100Games() {
        LocalDate today = LocalDate.now();

        Optional<Map<String, SteamDtos.SteamSpySummaryDto>> top100Data = steamSpyApiService.getTop100RecentGames();

        if (top100Data.isEmpty() || top100Data.get().isEmpty()) {
            log.error("Failed to fetch top 100 games from SteamSpy or received empty data.");
            return;
        }

        clearPriorEntries();
        log.info("Cleared prior popular game records for processing sequence starting: {}", today);

        Map<String, SteamDtos.SteamSpySummaryDto> gameMap = top100Data.get();
        int rank = 1;
        int savedCount = 0;

        for (Map.Entry<String, SteamDtos.SteamSpySummaryDto> entry : gameMap.entrySet()) {
            try {
                Integer appId = Integer.parseInt(entry.getKey());
                processGameEntry(appId, entry.getValue(), rank, today);

                savedCount++;
                rank++;

                if (rank > 100) {
                    break;
                }
            } catch (Exception e) {
                log.error("Error processing standalone game entry for App ID: {}", entry.getKey(), e);
            }
        }
        log.info("Successfully synchronized {} popular games for tracking date: {}", savedCount, today);
    }

    /**
     * Isolated transactional processing unit for transforming single game items.
     * <p>
     * Employs {@link Propagation#REQUIRES_NEW} to ensure that any processing or integration failure
     * on an isolated title context will not compromise or roll back the rest of the execution batch.
     * If advanced details are missing from downstream providers, a baseline configuration fallback strategy is deployed.
     * </p>
     *
     * @param appId    the internal/external software registry index tracker
     * @param gameData the summary dataset provided by the trending aggregator response block
     * @param rank     the relative position score achieved within the trending dataset array
     * @param today    the system evaluation sequence execution timestamp tracking code
     */
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void processGameEntry(Integer appId, SteamDtos.SteamSpySummaryDto gameData, int rank, LocalDate today) {
        Game game;
        Optional<SteamDtos.SteamSpyGameDetailsDto> fullGameDetails = steamSpyApiService.getGameDetails(appId);

        if (fullGameDetails.isPresent()) {
            game = dataPersistenceService.saveGame(appId, fullGameDetails.get());
            processGameCategories(game, fullGameDetails.get());
        } else {
            game = fallbackToBasicGame(appId, gameData);
        }

        fetchAndApplyAchievements(appId);

        PopularGame popularGame = new PopularGame();
        popularGame.setGame(game);
        popularGame.setRankPosition(rank);
        popularGame.setConcurrentUsers(0);
        popularGame.setFetchDate(today);

        popularGameRepository.save(popularGame);
    }

    /**
     * Extracts, sorts, and limits categorical tag labels for a target game profile.
     * <p>
     * Analyzes tag weights, limits the list to the top 5 most prominent descriptions,
     * and maps them via the persistence pipeline.
     * </p>
     *
     * @param game    the managed entity structure instance
     * @param details the external structural response packet containing tag mappings
     */
    private void processGameCategories(Game game, SteamDtos.SteamSpyGameDetailsDto details) {
        if (details.tags() != null && !details.tags().isEmpty()) {
            List<String> categoryNames = new ArrayList<>(details.tags().keySet());
            categoryNames = categoryNames.stream()
                    .sorted((a, b) -> details.tags().get(b).compareTo(details.tags().get(a)))
                    .limit(5)
                    .toList();
            dataPersistenceService.saveGameCategories(game, categoryNames);
        }
    }

    /**
     * Fallback construction mechanic parsing minimized profile fields when deep analysis metadata is unavailable.
     * Checks database history before instantiating safe structural properties with safe string caps.
     *
     * @param appId    the software index identifier key
     * @param gameData the baseline metadata envelope structure
     * @return a verified persistent or newly instantiated baseline {@link Game} node
     */
    private Game fallbackToBasicGame(Integer appId, SteamDtos.SteamSpySummaryDto gameData) {
        return gameRepository.findById(appId).orElseGet(() -> {
            Game newGame = new Game();
            newGame.setId(appId);
            newGame.setTitle(truncate(gameData.name(), 255));
            newGame.setDeveloper(truncate(gameData.developer(), 100));
            newGame.setPublisher(truncate(gameData.publisher(), 100));
            return gameRepository.save(newGame);
        });
    }

    /**
     * Dispatches external lookups to resolve percentage data points for specialized achievement models.
     * Safe failures inside ensure network connection issues don't drop structural processing steps.
     *
     * @param appId the unique tracking configuration lookup index parameter
     */
    private void fetchAndApplyAchievements(Integer appId) {
        try {
            Optional<SteamDtos.GlobalAchievementsRoot> achievementsData =
                    steamApiService.getGlobalAchievementPercentagesForApp(String.valueOf(appId));

            if (achievementsData.isPresent() &&
                    achievementsData.get().achievementpercentages() != null &&
                    achievementsData.get().achievementpercentages().achievements() != null) {

                List<SteamDtos.AchievementPercentage> achievements =
                        achievementsData.get().achievementpercentages().achievements();

                if (!achievements.isEmpty()) {
                    dataPersistenceService.saveGlobalAchievements(appId, achievements);
                }
            }
        } catch (Exception e) {
            log.warn("Could not fetch achievements for game context {}: {}", appId, e.getMessage());
        }
    }

    /**
     * Truncates popular table rows ahead of incoming routine sequence metrics.
     * Uses an isolated transaction loop context block to commit the clean state efficiently.
     */
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void clearPriorEntries() {
        popularGameRepository.deleteAll();
    }

    /**
     * Safety tool ensuring text strings fit within strict db column bounds without throwing fatal exceptions.
     *
     * @param value     the raw unvetted input string property
     * @param maxLength the ceiling index boundary setting for the target column field
     * @return the truncated safe variant of the string, or the string itself if under limits
     */
    private String truncate(String value, int maxLength) {
        if (value == null) {
            return null;
        }
        return value.length() > maxLength ? value.substring(0, maxLength) : value;
    }
}