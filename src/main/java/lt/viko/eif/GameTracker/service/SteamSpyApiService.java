package lt.viko.eif.GameTracker.service;

import lt.viko.eif.GameTracker.dto.SteamDtos.*;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Map;
import java.util.Optional;
import java.util.function.Supplier;

@Service
public class SteamSpyApiService {

    private static final Logger log = LoggerFactory.getLogger(SteamSpyApiService.class);
    private final RestClient restClient;

    public SteamSpyApiService() {
        this.restClient = RestClient.builder()
                .baseUrl("https://steamspy.com")
                .build();
    }

    /**
     * Helper logic to handle SteamSpy API errors safely (429 Too Many Requests, 500s, etc.)
     */
    private <T> Optional<T> executeSafe(Supplier<T> clientCall) {
        try {
            return Optional.ofNullable(clientCall.get());
        } catch (RestClientResponseException e) {
            log.error("SteamSpy API Error: Status {}, Body {}", e.getStatusCode(), e.getResponseBodyAsString());
            return Optional.empty();
        } catch (Exception e) {
            log.error("Unexpected error fetching from SteamSpy API", e);
            return Optional.empty();
        }
    }

    // =========================================================================
    // Fetching Methods
    // =========================================================================

    /**
     * 1. Get detailed statistical information for a single specific game.
     * Use case: Perfect for loading your Game Details page or creating a historical snapshot.
     */
    @Cacheable("gameDetails")
    public Optional<SteamSpyGameDetailsDto> getGameDetails(int appId) {
        return executeSafe(() -> restClient.get()
                .uri(uriBuilder -> uriBuilder
                        .path("/api.php")
                        .queryParam("request", "appdetails")
                        .queryParam("appid", appId)
                        .build())
                .retrieve()
                .body(SteamSpyGameDetailsDto.class));
    }

    /**
     * 2. Get the Top 100 games played over the last two weeks by player count.
     * Use case: Discover what is trending globally right now.
     */
    @Cacheable("top100RecentGames")
    public Optional<Map<String, SteamSpySummaryDto>> getTop100RecentGames() {
        return executeSafe(() -> restClient.get()
                .uri(uriBuilder -> uriBuilder
                        .path("/api.php")
                        .queryParam("request", "top100in2weeks")
                        .build())
                .retrieve()
                .body(new ParameterizedTypeReference<>() {}));
    }

    /**
     * 3. Get games belonging to a specific genre.
     * Use case: Pulling dynamic competitive segments (e.g., "Action", "Strategy", "RPG").
     */
    @Cacheable("gamesForGenre")
    public Optional<Map<String, SteamSpySummaryDto>> getGamesByGenre(String genreName) {
        return executeSafe(() -> restClient.get()
                .uri(uriBuilder -> uriBuilder
                        .path("/api.php")
                        .queryParam("request", "genre")
                        .queryParam("genre", genreName)
                        .build())
                .retrieve()
                .body(new ParameterizedTypeReference<>() {}));
    }
}