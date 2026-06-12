package lt.viko.eif.GameTracker.service;

import lt.viko.eif.GameTracker.dto.SteamDtos.*;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Map;
import java.util.Optional;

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
     * 1. Get detailed statistical information for a single specific game.
     * Use case: Perfect for loading your Game Details page or creating a historical snapshot.
     */
    @Cacheable("gameDetails")
    public Optional<SteamSpyGameDetailsDto> getGameDetails(int appId) {
        try {
            SteamSpyGameDetailsDto dto = restClient.get()
                    .uri(uriBuilder -> uriBuilder
                            .path("/api.php")
                            .queryParam("request", "appdetails")
                            .queryParam("appid", appId)
                            .build())
                    .retrieve()
                    .body(SteamSpyGameDetailsDto.class);
            return Optional.ofNullable(dto);
        } catch (Exception e) {
            log.error("Failed to fetch SteamSpy details for appId: {}", appId, e);
            return Optional.empty();
        }
    }

    /**
     * 2. Get the Top 100 games played over the last two weeks by player count.
     * Use case: Discover what is trending globally right now.
     */
    @Cacheable("top100RecentGames")
    public Optional<Map<String, SteamSpySummaryDto>> getTop100RecentGames() {
        try {
            Map<String, SteamSpySummaryDto> response = restClient.get()
                    .uri(uriBuilder -> uriBuilder
                            .path("/api.php")
                            .queryParam("request", "top100in2weeks")
                            .build())
                    .retrieve()
                    .body(new ParameterizedTypeReference<Map<String, SteamSpySummaryDto>>() {});
            return Optional.ofNullable(response);
        } catch (Exception e) {
            log.error("Failed to fetch SteamSpy Top 100 recent list", e);
            return Optional.empty();
        }
    }

    /**
     * 3. Get games belonging to a specific genre.
     * Use case: Pulling dynamic competitive segments (e.g., "Action", "Strategy", "RPG").
     */
    @Cacheable("gamesForGenre")
    public Optional<Map<String, SteamSpySummaryDto>> getGamesByGenre(String genreName) {
        try {
            Map<String, SteamSpySummaryDto> response = restClient.get()
                    .uri(uriBuilder -> uriBuilder
                            .path("/api.php")
                            .queryParam("request", "genre")
                            .queryParam("genre", genreName)
                            .build())
                    .retrieve()
                    .body(new ParameterizedTypeReference<Map<String, SteamSpySummaryDto>>() {});
            return Optional.ofNullable(response);
        } catch (Exception e) {
            log.error("Failed to fetch SteamSpy games for genre: {}", genreName, e);
            return Optional.empty();
        }
    }
}