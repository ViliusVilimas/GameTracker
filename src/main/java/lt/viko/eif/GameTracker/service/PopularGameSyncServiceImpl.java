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
 * Handles API orchestration, transaction scoping, and data trunking.
 */
@Service
public class PopularGameSyncServiceImpl implements PopularGameSyncService {

    private static final Logger log = LoggerFactory.getLogger(PopularGameSyncServiceImpl.class);

    private final SteamSpyApiService steamSpyApiService;
    private final SteamApiService steamApiService;
    private final DataPersistenceService dataPersistenceService;
    private final PopularGameRepository popularGameRepository;
    private final GameRepository gameRepository;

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

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void clearPriorEntries() {
        popularGameRepository.deleteAll();
    }

    private String truncate(String value, int maxLength) {
        if (value == null) {
            return null;
        }
        return value.length() > maxLength ? value.substring(0, maxLength) : value;
    }
}