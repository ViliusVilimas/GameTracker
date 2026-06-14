package lt.viko.eif.GameTracker.service;

import lt.viko.eif.GameTracker.dto.SteamDtos.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Optional;
import java.util.function.Supplier;

@Service
public class SteamApiService {

    private static final Logger log = LoggerFactory.getLogger(SteamApiService.class);
    private final RestClient restClient;

    @Value("${steam.api.key}")
    private String apiKey;

    public SteamApiService(@Value("${steam.api.base-url}") String baseUrl) {
        this.restClient = RestClient.builder()
                .baseUrl(baseUrl)
                .build();
    }

    /**
     * Helper logic to handle Steam API errors safely (401s, 403s, etc.)
     */
    private <T> Optional<T> executeSafe(Supplier<T> clientCall) {
        try {
            return Optional.ofNullable(clientCall.get());
        } catch (RestClientResponseException e) {
            log.error("Steam API Error: Status {}, Body {}", e.getStatusCode(), e.getResponseBodyAsString());
            return Optional.empty();
        } catch (Exception e) {
            log.error("Unexpected error fetching from Steam API", e);
            return Optional.empty();
        }
    }

    // =========================================================================
    // Fetching Methods (Expecting 64-bit Steam IDs)
    // =========================================================================

    /**
     * Fetches public profile summaries for a given 64-bit Steam ID.
     */
    @Cacheable("playerSummaries")
    public Optional<PlayerSummariesRoot> getPlayerSummaries(String steamId) {
        return executeSafe(() -> restClient.get()
                .uri(uriBuilder -> uriBuilder
                        .path("/ISteamUser/GetPlayerSummaries/v0002/")
                        .queryParam("key", apiKey)
                        .queryParam("steamids", steamId)
                        .build())
                .retrieve()
                .body(PlayerSummariesRoot.class));
    }

    /**
     * Fetches games owned by a player using their 64-bit Steam ID.
     */
    @Cacheable("ownedGames")
    public Optional<OwnedGamesRoot> getOwnedGames(String steamId, boolean includeAppInfo, boolean includeFreeGames) {
        return executeSafe(() -> restClient.get()
                .uri(uriBuilder -> uriBuilder
                        .path("/IPlayerService/GetOwnedGames/v0001/")
                        .queryParam("key", apiKey)
                        .queryParam("steamid", steamId) // Handled as a clean String query parameter
                        .queryParam("include_appinfo", includeAppInfo ? 1 : 0)
                        .queryParam("include_played_free_games", includeFreeGames ? 1 : 0)
                        .queryParam("format", "json")
                        .build())
                .retrieve()
                .body(OwnedGamesRoot.class));
    }

    /**
     * Fetches recently played games for a given 64-bit Steam ID.
     */
    @Cacheable("recentlyPlayedGames")
    public Optional<RecentlyPlayedRoot> getRecentlyPlayedGames(String steamId, Integer count) {
        return executeSafe(() -> restClient.get()
                .uri(uriBuilder -> uriBuilder
                        .path("/IPlayerService/GetRecentlyPlayedGames/v0001/")
                        .queryParam("key", apiKey)
                        .queryParam("steamid", steamId)
                        .queryParamIfPresent("count", java.util.Optional.ofNullable(count))
                        .build())
                .retrieve()
                .body(RecentlyPlayedRoot.class));
    }

    /**
     * Fetches the latest news and updates for a specific game application.
     * @param appId The unique ID of the game (e.g., 440 for Team Fortress 2).
     * @param count How many news items to pull.
     * @param maxLength Length limit for the news body description text.
     */
    @Cacheable("newsForApp")
    public Optional<AppNewsRoot> getNewsForApp(String appId, Integer count, Integer maxLength) {
        return executeSafe(() -> restClient.get()
                .uri(uriBuilder -> uriBuilder
                        .path("/ISteamNews/GetNewsForApp/v0002/")
                        .queryParam("appid", appId)
                        .queryParamIfPresent("count", java.util.Optional.ofNullable(count))
                        .queryParamIfPresent("maxlength", java.util.Optional.ofNullable(maxLength))
                        .build())
                .retrieve()
                .body(AppNewsRoot.class));
    }

    /**
     * Fetches global achievement unlock percentages across all players for a specific game.
     * @param appId The unique ID of the game.
     */
    @Cacheable("globalAchievementPercentagesForApp")
    public Optional<GlobalAchievementsRoot> getGlobalAchievementPercentagesForApp(String appId) {
        return executeSafe(() -> restClient.get()
                .uri(uriBuilder -> uriBuilder
                        .path("/ISteamUserStats/GetGlobalAchievementPercentagesForApp/v0002/")
                        .queryParam("gameid", appId)
                        .build())
                .retrieve()
                .body(GlobalAchievementsRoot.class));
    }
}