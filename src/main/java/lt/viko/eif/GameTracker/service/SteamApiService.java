package lt.viko.eif.GameTracker.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.micrometer.observation.ObservationFilter;
import lt.viko.eif.GameTracker.dto.GameAchievementsDto;
import lt.viko.eif.GameTracker.dto.SteamDtos;
import lt.viko.eif.GameTracker.dto.SteamDtos.*;
import lt.viko.eif.GameTracker.dto.UserAchievementDto;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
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
    public Optional<SteamDtos.SteamUserDto> getPlayerSummaries(String steamId) {
        try {
            SteamDtos.PlayerSummariesRoot root = restClient.get()
                    .uri(uriBuilder -> uriBuilder
                            .path("/ISteamUser/GetPlayerSummaries/v2/")
                            .queryParam("key", apiKey)
                            .queryParam("steamids", steamId)
                            .build())
                    .retrieve()
                    .body(SteamDtos.PlayerSummariesRoot.class);

            if (root != null && root.response() != null && !root.response().players().isEmpty()) {
                return Optional.of(root.response().players().get(0));
            }
            return Optional.empty();
        } catch (Exception e) {
            log.error("Failed fetching player summary for ID: {}", steamId, e);
            return Optional.empty();
        }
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
//    @Cacheable("newsForApp")
//    public Optional<AppNewsRoot> getNewsForApp(String appId, Integer count, Integer maxLength) {
//        return executeSafe(() -> restClient.get()
//                .uri(uriBuilder -> uriBuilder
//                        .path("/ISteamNews/GetNewsForApp/v0002/")
//                        .queryParam("appid", appId)
//                        .queryParamIfPresent("count", java.util.Optional.ofNullable(count))
//                        .queryParamIfPresent("maxlength", java.util.Optional.ofNullable(maxLength))
//                        .build())
//                .retrieve()
//                .body(AppNewsRoot.class));
//    }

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


    @Cacheable("userAchievements")
    public Optional<GameAchievementsDto> getUserAchievements(
            String appId,
            String steamId,
            String language) {
        try {
            String response = restClient.get()
                    .uri(uriBuilder -> uriBuilder
                            .path("/ISteamUserStats/GetPlayerAchievements/v0001/")
                            .queryParam("appid", appId)
                            .queryParam("steamid", steamId)
                            .queryParam("key", apiKey)
                            .queryParam("format", "json")
                            .build())
                    .retrieve()
                    .body(String.class);

            ObjectMapper mapper = new ObjectMapper();
            JsonNode root = mapper.readTree(response);

            String schemaResponse = getGameSchema(appId, language)
                    .orElseThrow(() -> new RuntimeException("Schema not found"));

            JsonNode schemaRoot = mapper.readTree(schemaResponse);

            JsonNode playerAchievements = root
                    .path("playerstats")
                    .path("achievements");

            JsonNode schemaAchievements = schemaRoot
                    .path("game")
                    .path("availableGameStats")
                    .path("achievements");

            List<UserAchievementDto> result = new ArrayList<>();

            for (JsonNode achievement : playerAchievements) {
                boolean isAchieved = achievement.path("achieved").asInt() == 1
                        || achievement.path("achieved").asBoolean(false);

                String apiName = achievement.path("apiname").asText();

                String displayName = apiName;
                String description = "";

                for (JsonNode schemaAchievement : schemaAchievements) {
                    if (apiName.equals(schemaAchievement.path("name").asText())) {
                        displayName = schemaAchievement.path("displayName").asText(apiName);
                        description = schemaAchievement.path("description").asText("");
                        break;
                    }
                }

                long unlockTime = achievement.path("unlocktime").asLong();

                String unlockDate = unlockTime > 0
                        ? Instant.ofEpochSecond(unlockTime)
                        .atZone(ZoneId.systemDefault())
                        .format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"))
                        : null;

                result.add(new UserAchievementDto(
                        displayName,
                        description,
                        isAchieved ? 1 : 0,
                        unlockDate
                ));
            }

            int completedAchievements = 0;

            for (UserAchievementDto achievement : result) {
                if (achievement.getAchieved() == 1) {
                    completedAchievements++;
                }
            }

            GameAchievementsDto dto = new GameAchievementsDto(
                    appId,
                    root.path("playerstats").path("gameName").asText("Unknown game"),
                    result,
                    playerAchievements.size(),
                    completedAchievements
            );

            return Optional.of(dto);

        } catch (RestClientResponseException e) {
            // Handle Steam's 400 Bad Request payload gracefully when a game has no stats or achievements configured
            String responseBody = e.getResponseBodyAsString();
            if (e.getStatusCode().value() == 400 && responseBody != null && responseBody.contains("Requested app has no stats")) {
                log.warn("Steam API: AppId {} has no stats or achievements configured on Steam servers.", appId);
            } else {
                log.error("Steam API HTTP Error for AppId {}: Status {}, Body {}", appId, e.getStatusCode(), responseBody);
            }
            return Optional.empty();
        } catch (Exception e) {
            log.error("Unexpected error processing achievements for AppId {}", appId, e);
            return Optional.empty();
        }
    }

    @Cacheable("gameSchema")
    public Optional<String> getGameSchema(String appId, String language) {
        try {
            String response = restClient.get()
                    .uri(uriBuilder -> uriBuilder
                            .path("/ISteamUserStats/GetSchemaForGame/v2/")
                            .queryParam("appid", appId)
                            .queryParam("key", apiKey)
                            .queryParam("l", language)
                            .build())
                    .retrieve()
                    .body(String.class);

            return Optional.of(response);

        } catch (Exception e) {
            e.printStackTrace();
            return Optional.empty();
        }
    }
    }


