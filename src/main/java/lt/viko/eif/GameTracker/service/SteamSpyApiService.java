package lt.viko.eif.GameTracker.service;

import lt.viko.eif.GameTracker.dto.SteamDtos;
import java.util.Map;
import java.util.Optional;

/**
 * High-level contract detailing communication gateways to the remote external SteamSpy API.
 * <p>
 * Abides by the Dependency Inversion Principle (DIP), ensuring consuming business layers
 * interact with clean abstractions rather than concrete HTTP network clients.
 * </p>
 *
 * @author GameTracker Team
 * @version 2.1
 */
public interface SteamSpyApiService {

    /**
     * Fetches detailed statistical analytics for a single specific game application.
     *
     * @param appId unique application identification code assigned to the target game
     * @return an {@link Optional} containing detailed SteamSpy metrics matching the application
     */
    Optional<SteamDtos.SteamSpyGameDetailsDto> getGameDetails(int appId);

    /**
     * Retrieves the top 100 ranking games played over the trailing two-week period, sorted by player count.
     *
     * @return an {@link Optional} map containing summary metrics indexed by their unique string application IDs
     */
    Optional<Map<String, SteamDtos.SteamSpySummaryDto>> getTop100RecentGames();

    /**
     * Pulls game metadata summaries belonging to a specific competitive or descriptive genre segment.
     *
     * @param genreName the exact name of the target genre catalog to query
     * @return an {@link Optional} map containing summary metrics of games matching the requested genre segment
     */
    Optional<Map<String, SteamDtos.SteamSpySummaryDto>> getGamesByGenre(String genreName);
}