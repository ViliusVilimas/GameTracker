package lt.viko.eif.GameTracker.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lt.viko.eif.GameTracker.dto.GameAchievementsDto;
import lt.viko.eif.GameTracker.dto.SteamDtos;
import lt.viko.eif.GameTracker.dto.UserAchievementDto;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;

import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.function.Supplier;
import java.util.stream.Collectors;
import java.util.stream.StreamSupport;

/**
 * Concrete implementation orchestrating communications with remote outbound Steam Web API endpoints.
 * Provides abstracted JSON schema traversal, standard DTO transformations, and performance caching layers.
 */
@Service
public class SteamApiServiceImpl implements SteamApiService {

    private static final Logger log = LoggerFactory.getLogger(SteamApiServiceImpl.class);

    private final RestClient restClient;
    private final ObjectMapper mapper;

    @Value("${steam.api.key}")
    private String apiKey;

    @Value("${gametracker.date-format.default:yyyy-MM-dd HH:mm:ss}")
    private String defaultDateFormat;

    @Value("${steam.api.errors.no-stats-msg:Requested app has no stats}")
    private String noStatsErrorMessage;

    /**
     * Initializes the client infrastructure with a decoupled base gateway target URL routing configuration.
     *
     * @param baseUrl the configured target root URL domain pointing to the external Steam API services
     * @param mapper  the shared application object mapper dependency instance
     */
    public SteamApiServiceImpl(@Value("${steam.api.base-url}") String baseUrl, ObjectMapper mapper) {
        this.restClient = RestClient.builder()
                .baseUrl(baseUrl)
                .build();
        this.mapper = mapper;
    }

    /**
     * {@inheritDoc}
     * <p>
     * This implementation reaches out to the {@code /ISteamUser/GetPlayerSummaries/v2/} endpoint
     * using the injected API token key to return raw player visibility metrics.
     * </p>
     */
    @Override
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
                return Optional.of(root.response().players().getFirst());
            }
            return Optional.empty();
        } catch (Exception e) {
            log.error("Failed fetching player summary for ID: {}", steamId, e);
            return Optional.empty();
        }
    }

    /**
     * {@inheritDoc}
     * <p>
     * Results are cached inside the {@code ownedGames} cache region. Interacts directly
     * with the {@code /IPlayerService/GetOwnedGames/v0001/} HTTP routing pipeline.
     * </p>
     */
    @Override
    @Cacheable("ownedGames")
    public Optional<SteamDtos.OwnedGamesRoot> getOwnedGames(String steamId, boolean includeAppInfo, boolean includeFreeGames) {
        return executeSafe(() -> restClient.get()
                .uri(uriBuilder -> uriBuilder
                        .path("/IPlayerService/GetOwnedGames/v0001/")
                        .queryParam("key", apiKey)
                        .queryParam("steamid", steamId)
                        .queryParam("include_appinfo", includeAppInfo ? 1 : 0)
                        .queryParam("include_played_free_games", includeFreeGames ? 1 : 0)
                        .queryParam("format", "json")
                        .build())
                .retrieve()
                .body(SteamDtos.OwnedGamesRoot.class));
    }

    /**
     * {@inheritDoc}
     * <p>
     * Results are cached inside the {@code recentlyPlayedGames} cache region. Interacts directly
     * with the {@code /IPlayerService/GetRecentlyPlayedGames/v0001/} remote endpoint.
     * </p>
     */
    @Override
    @Cacheable("recentlyPlayedGames")
    public Optional<SteamDtos.RecentlyPlayedRoot> getRecentlyPlayedGames(String steamId, Integer count) {
        return executeSafe(() -> restClient.get()
                .uri(uriBuilder -> uriBuilder
                        .path("/IPlayerService/GetRecentlyPlayedGames/v0001/")
                        .queryParam("key", apiKey)
                        .queryParam("steamid", steamId)
                        .queryParamIfPresent("count", java.util.Optional.ofNullable(count))
                        .build())
                .retrieve()
                .body(SteamDtos.RecentlyPlayedRoot.class));
    }

    /**
     * {@inheritDoc}
     * <p>
     * Results are cached inside the {@code globalAchievementPercentagesForApp} cache region. Interacts directly
     * with the {@code /ISteamUserStats/GetGlobalAchievementPercentagesForApp/v0002/} API path.
     * </p>
     */
    @Override
    @Cacheable("globalAchievementPercentagesForApp")
    public Optional<SteamDtos.GlobalAchievementsRoot> getGlobalAchievementPercentagesForApp(String appId) {
        return executeSafe(() -> restClient.get()
                .uri(uriBuilder -> uriBuilder
                        .path("/ISteamUserStats/GetGlobalAchievementPercentagesForApp/v0002/")
                        .queryParam("gameid", appId)
                        .build())
                .retrieve()
                .body(SteamDtos.GlobalAchievementsRoot.class));
    }

    /**
     * {@inheritDoc}
     * <p>
     * Results are cached inside the {@code userAchievements} cache region. This routine fetches user logs
     * from {@code /ISteamUserStats/GetPlayerAchievements/v0001/}, requests localization blueprints from the
     * schema subsystem, and synthesizes them into an aggregated DTO.
     * </p>
     */
    @Override
    @Cacheable("userAchievements")
    public Optional<GameAchievementsDto> getUserAchievements(String appId, String steamId, String language) {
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

            String schemaResponse = getGameSchema(appId, language)
                    .orElseThrow(() -> new IllegalStateException("Schema metadata definition map was not reachable"));

            return Optional.of(processAchievementsPayload(appId, response, schemaResponse));

        } catch (RestClientResponseException e) {
            handleRestClientException(appId, e);
            return Optional.empty();
        } catch (Exception e) {
            log.error("Unexpected error processing achievements for AppId {}", appId, e);
            return Optional.empty();
        }
    }

    /**
     * {@inheritDoc}
     * <p>
     * Results are cached inside the {@code gameSchema} cache region. Dispatches requests to
     * {@code /ISteamUserStats/GetSchemaForGame/v2/} targeting language-specific configurations.
     * </p>
     */
    @Override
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

            return Optional.ofNullable(response);
        } catch (Exception e) {
            log.error("Failed fetching static schema structure metadata layout specs for AppId {}", appId, e);
            return Optional.empty();
        }
    }

    /**
     * Isolated processing parser that maps raw JSON inputs into domain DTO projections.
     * Optimized cross-reference lookup using a Map layout to establish O(N + M) complexity efficiency.
     *
     * @param appId          the target application indexing token code
     * @param rawUserJson    the raw achievement progress data payload received for the individual user
     * @param rawSchemaJson  the localized global specification map defining display names and details
     * @return a mapped and calculated {@link GameAchievementsDto} detailing progress states
     * @throws Exception if an issue occurs parsing structural Jackson tree properties
     */
    private GameAchievementsDto processAchievementsPayload(String appId, String rawUserJson, String rawSchemaJson) throws Exception {
        JsonNode root = mapper.readTree(rawUserJson);
        JsonNode schemaRoot = mapper.readTree(rawSchemaJson);

        JsonNode playerAchievements = root.path("playerstats").path("achievements");
        JsonNode schemaAchievements = schemaRoot.path("game").path("availableGameStats").path("achievements");

        Map<String, JsonNode> schemaMap = StreamSupport.stream(schemaAchievements.spliterator(), false)
                .collect(Collectors.toMap(
                        node -> node.path("name").asText(),
                        node -> node,
                        (existing, replacement) -> existing
                ));

        List<UserAchievementDto> result = new ArrayList<>();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern(defaultDateFormat);

        for (JsonNode achievement : playerAchievements) {
            String apiName = achievement.path("apiname").asText();
            boolean isAchieved = achievement.path("achieved").asInt() == 1 || achievement.path("achieved").asBoolean(false);

            JsonNode schemaMatch = schemaMap.get(apiName);
            String displayName = (schemaMatch != null) ? schemaMatch.path("displayName").asText(apiName) : apiName;
            String description = (schemaMatch != null) ? schemaMatch.path("description").asText("") : "";

            long unlockTime = achievement.path("unlocktime").asLong();
            String unlockDate = unlockTime > 0
                    ? Instant.ofEpochSecond(unlockTime).atZone(ZoneId.systemDefault()).format(formatter)
                    : null;

            result.add(new UserAchievementDto(displayName, description, isAchieved ? 1 : 0, unlockDate));
        }

        int completedAchievements = (int) result.stream().filter(a -> a.getAchieved() == 1).count();
        String gameName = root.path("playerstats").path("gameName").asText("Unknown game");

        return new GameAchievementsDto(appId, gameName, result, playerAchievements.size(), completedAchievements);
    }

    /**
     * Evaluates RestClient network layer communication exceptions.
     * Gracefully captures HTTP 400 anomalies caused by unconfigured game telemetry parameters on Steam servers.
     *
     * @param appId the application indexing lookup parameter
     * @param e     the captured downstream network client exception reference
     */
    private void handleRestClientException(String appId, RestClientResponseException e) {
        String responseBody = e.getResponseBodyAsString();
        if (e.getStatusCode().value() == 400 && responseBody != null && responseBody.contains(noStatsErrorMessage)) {
            log.warn("Steam API: AppId {} has no stats or achievements configured on Steam servers.", appId);
        } else {
            log.error("Steam API HTTP Error for AppId {}: Status {}, Body {}", appId, e.getStatusCode(), responseBody);
        }
    }

    /**
     * Wraps execution blocks in safe handling boundaries to intercept runtime and web client exceptions.
     *
     * @param <T>        the return type mapping structure contained by the payload
     * @param clientCall the functional execution routine representing the remote API interaction
     * @return an {@link Optional} containing data payloads on success, or empty if a failure occurs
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
}