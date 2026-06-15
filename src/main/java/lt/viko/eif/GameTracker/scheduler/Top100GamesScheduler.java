package lt.viko.eif.GameTracker.scheduler;

import lt.viko.eif.GameTracker.service.PopularGameSyncService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * Scheduler responsible solely for triggering the periodic synchronization
 * of the top 100 popular games from external tracking sources into the local database.
 * <p>
 * This class strictly adheres to the Single Responsibility Principle (SRP) by
 * isolating the scheduling trigger from the underlying business execution logic.
 * </p>
 *
 * @author GameTracker Team
 * @version 2.0
 */
@Component
public class Top100GamesScheduler {

    private static final Logger log = LoggerFactory.getLogger(Top100GamesScheduler.class);

    private final PopularGameSyncService popularGameSyncService;

    /**
     * Constructs the scheduler with its required synchronization processing service.
     *
     * @param popularGameSyncService the service layer responsible for orchestrating the game synchronization data pipeline
     */
    public Top100GamesScheduler(PopularGameSyncService popularGameSyncService) {
        this.popularGameSyncService = popularGameSyncService;
    }

    /**
     * Scheduled task execution hook that triggers every Sunday at 6:00 PM (18:00).
     * <p>
     * Cron format: second, minute, hour, day of month, month, day of week.
     * Expression: "0 0 18 * * SUN"
     * </p>
     */
    @Scheduled(cron = "0 55 10 * * MON")
    public void updateTop100Games() {
        log.info("Scheduled trigger activated: Initiating top 100 games data synchronization pipeline.");

        try {
            popularGameSyncService.syncTop100Games();
            log.info("Scheduled top 100 games data synchronization pipeline completed successfully.");
        } catch (Exception e) {
            log.error("Critical failure during the scheduled top 100 games synchronization execution path", e);
        }
    }
}