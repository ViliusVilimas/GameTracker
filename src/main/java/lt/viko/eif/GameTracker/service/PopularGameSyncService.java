package lt.viko.eif.GameTracker.service;

/**
 * Service handling the business synchronization routine for top-tier popular games.
 */
public interface PopularGameSyncService {

    /**
     * Fetches, cleanses, transforms, and persists the top 100 recent games
     * from external tracking providers.
     */
    void syncTop100Games();
}