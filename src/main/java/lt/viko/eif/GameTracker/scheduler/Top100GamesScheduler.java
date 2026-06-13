package lt.viko.eif.GameTracker.scheduler;

import lt.viko.eif.GameTracker.dto.SteamDtos;
import lt.viko.eif.GameTracker.entity.Game;
import lt.viko.eif.GameTracker.entity.PopularGame;
import lt.viko.eif.GameTracker.repository.GameRepository;
import lt.viko.eif.GameTracker.repository.PopularGameRepository;
import lt.viko.eif.GameTracker.service.DataPersistenceService;
import lt.viko.eif.GameTracker.service.SteamApiService;
import lt.viko.eif.GameTracker.service.SteamSpyApiService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Scheduler to fetch and update top 100 games from SteamSpy API
 * Runs at a specific day and time to update the database
 */
@Component
public class Top100GamesScheduler {

    private static final Logger log = LoggerFactory.getLogger(Top100GamesScheduler.class);

    private final SteamSpyApiService steamSpyApiService;
    private final SteamApiService steamApiService;
    private final DataPersistenceService dataPersistenceService;
    private final PopularGameRepository popularGameRepository;
    private final GameRepository gameRepository;

    public Top100GamesScheduler(SteamSpyApiService steamSpyApiService,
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
     * Scheduled to run every Sunday at 2:00 AM
     * Change cron expression as needed: "0 0 2 * * SUN"
     * Format: second, minute, hour, day of month, month, day of week
     */
    @Scheduled(cron = "0 25 17 * * SAT")
    @Transactional
    public void updateTop100Games() {
        log.info("Starting scheduled update of top 100 games from SteamSpy...");

        LocalDate today = LocalDate.now();

        try {
            // Fetch top 100 games from SteamSpy
            Optional<Map<String, SteamDtos.SteamSpySummaryDto>> top100Data =
                steamSpyApiService.getTop100RecentGames();

            if (top100Data.isEmpty() || top100Data.get().isEmpty()) {
                log.error("Failed to fetch top 100 games from SteamSpy or received empty data");
                return;
            }

            // Delete old entries for today (in case of re-run)
            deleteOldEntries(today);
            log.info("Deleted old popular games entries for date: {}", today);

            // Process and save new data
            Map<String, SteamDtos.SteamSpySummaryDto> gameMap = top100Data.get();
            int rank = 1;
            int savedCount = 0;

            for (Map.Entry<String, SteamDtos.SteamSpySummaryDto> entry : gameMap.entrySet()) {
                try {
                    String appIdStr = entry.getKey();
                    SteamDtos.SteamSpySummaryDto gameData = entry.getValue();

                    Integer appId = Integer.parseInt(appIdStr);

                    // Process each game in its own transaction
                    processGameEntry(appId, gameData, rank, today);
                    savedCount++;
                    rank++;

                    if (rank > 100) break; // Ensure we only save top 100

                } catch (Exception e) {
                    log.error("Error processing game entry: {}", entry.getKey(), e);
                    // Continue processing other games even if one fails
                }
            }

            log.info("Successfully updated {} popular games for date: {}", savedCount, today);

        } catch (Exception e) {
            log.error("Error during scheduled top 100 games update", e);
        }
    }

    /**
     * Process and save a single game entry in its own transaction
     * Fetches complete game data including achievements and categories
     */
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void processGameEntry(Integer appId, SteamDtos.SteamSpySummaryDto gameData, int rank, LocalDate today) {
        Game game;

        // Try to fetch full game details from SteamSpy
        Optional<SteamDtos.SteamSpyGameDetailsDto> fullGameDetails = steamSpyApiService.getGameDetails(appId);

        if (fullGameDetails.isPresent()) {
            // Save full game data
            game = dataPersistenceService.saveGame(appId, fullGameDetails.get());
            log.debug("Saved full game details for appId: {}", appId);

            // Save categories from tags
            SteamDtos.SteamSpyGameDetailsDto details = fullGameDetails.get();
            if (details.tags() != null && !details.tags().isEmpty()) {
                List<String> categoryNames = new ArrayList<>(details.tags().keySet());
                // Limit to top 5 tags by count
                categoryNames = categoryNames.stream()
                    .sorted((a, b) -> details.tags().get(b).compareTo(details.tags().get(a)))
                    .limit(5)
                    .toList();
                dataPersistenceService.saveGameCategories(game, categoryNames);
                log.debug("Saved {} categories for game: {}", categoryNames.size(), appId);
            }
        } else {
            // Fallback: save basic game info
            game = gameRepository.findById(appId).orElseGet(() -> {
                Game newGame = new Game();
                newGame.setId(appId);
                newGame.setTitle(truncate(gameData.name(), 255));
                newGame.setDeveloper(truncate(gameData.developer(), 100));
                newGame.setPublisher(truncate(gameData.publisher(), 100));
                return gameRepository.save(newGame);
            });
            log.debug("Saved basic game info for appId: {}", appId);
        }

        // Fetch and save global achievements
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
                    log.debug("Saved {} achievements for game: {}", achievements.size(), appId);
                }
            }
        } catch (Exception e) {
            log.warn("Could not fetch achievements for game {}: {}", appId, e.getMessage());
        }

        // Create PopularGame entry
        PopularGame popularGame = new PopularGame();
        popularGame.setGame(game);
        popularGame.setRankPosition(rank);
        popularGame.setConcurrentUsers(0); // SteamSpy doesn't provide real-time concurrent users
        popularGame.setFetchDate(today);

        popularGameRepository.save(popularGame);
        log.info("Successfully processed game {} (rank {})", game.getTitle(), rank);
    }

    /**
     * Delete old entries in a separate transaction
     */
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void deleteOldEntries(LocalDate date) {
        popularGameRepository.deleteAll();
    }

    /**
     * Helper method to truncate strings to specified length
     */
    private String truncate(String value, int maxLength) {
        if (value == null) {
            return null;
        }
        return value.length() > maxLength ? value.substring(0, maxLength) : value;
    }
}
