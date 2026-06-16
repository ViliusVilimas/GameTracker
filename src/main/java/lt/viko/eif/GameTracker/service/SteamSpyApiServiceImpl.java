package lt.viko.eif.GameTracker.service;

import lt.viko.eif.GameTracker.dto.SteamDtos;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;

import java.util.Map;
import java.util.Optional;
import java.util.function.Supplier;

/**
 * Concrete implementation orchestrating communication and safe serialization routines
 * with the external SteamSpy analytics endpoints.
 * <p>
 * This class complies with the Open/Closed Principle (OCP) by exposing configurable property placeholders
 * for remote endpoint structures and adheres to the Single Responsibility Principle (SRP) by isolating
 * network resilient processing logic from the core tracking domain.
 * </p>
 *
 * @author GameTracker Team
 * @version 2.1
 */
@Service
public class SteamSpyApiServiceImpl implements SteamSpyApiService {

    private static final Logger log = LoggerFactory.getLogger(SteamSpyApiServiceImpl.class);
    private final RestClient restClient;

    /**
     * Initializes the resilient REST communication instance using externalized configuration settings.
     *
     * @param baseUrl the target base API server destination path injected from environment property keys
     */
    public SteamSpyApiServiceImpl(@Value("${steamspy.api.base-url:https://steamspy.com}") String baseUrl) {
        this.restClient = RestClient.builder()
                .baseUrl(baseUrl)
                .build();
    }

    /**
     * {@inheritDoc}
     * <p>
     * Captures and stores responses inside the {@code gameDetails} cache layout region.
     * Directs query parameters specifying the {@code appdetails} request constraint directive.
     * </p>
     */
    @Override
    @Cacheable("gameDetails")
    public Optional<SteamDtos.SteamSpyGameDetailsDto> getGameDetails(int appId) {
        return executeSafe(() -> restClient.get()
                .uri(uriBuilder -> uriBuilder
                        .path("/api.php")
                        .queryParam("request", "appdetails")
                        .queryParam("appid", appId)
                        .build())
                .retrieve()
                .body(SteamDtos.SteamSpyGameDetailsDto.class));
    }

    /**
     * {@inheritDoc}
     * <p>
     * Captures and stores responses inside the {@code top100RecentGames} cache region.
     * Employs specialized generic type reference structures to correctly map JSON arrays into indexed summaries.
     * </p>
     */
    @Override
    @Cacheable("top100RecentGames")
    public Optional<Map<String, SteamDtos.SteamSpySummaryDto>> getTop100RecentGames() {
        return executeSafe(() -> restClient.get()
                .uri(uriBuilder -> uriBuilder
                        .path("/api.php")
                        .queryParam("request", "top100in2weeks")
                        .build())
                .retrieve()
                .body(new ParameterizedTypeReference<Map<String, SteamDtos.SteamSpySummaryDto>>() {}));
    }

    /**
     * {@inheritDoc}
     * <p>
     * Captures and stores responses inside the {@code gamesForGenre} cache region.
     * Forwards explicit genre descriptive tags to map specific market segment representations.
     * </p>
     */
    @Override
    @Cacheable("gamesForGenre")
    public Optional<Map<String, SteamDtos.SteamSpySummaryDto>> getGamesByGenre(String genreName) {
        return executeSafe(() -> restClient.get()
                .uri(uriBuilder -> uriBuilder
                        .path("/api.php")
                        .queryParam("request", "genre")
                        .queryParam("genre", genreName)
                        .build())
                .retrieve()
                .body(new ParameterizedTypeReference<Map<String, SteamDtos.SteamSpySummaryDto>>() {}));
    }

    /**
     * Guard wrapper block designed to wrap outbound client executions in a resilient network handler shell.
     * Separates error capture logging concerns from structural mapping calls to satisfy SRP.
     *
     * @param <T>        the return type mapping structure
     * @param clientCall functional callback processing unit executing the web call sequence
     * @return an {@link Optional} capturing data responses safely, or an empty instance on transport failures
     */
    private <T> Optional<T> executeSafe(Supplier<T> clientCall) {
        try {
            return Optional.ofNullable(clientCall.get());
        } catch (RestClientResponseException e) {
            log.error("SteamSpy API Error: HTTP Status Code: [{}], Response Payload: [{}]",
                    e.getStatusCode(), e.getResponseBodyAsString());
            return Optional.empty();
        } catch (Exception e) {
            log.error("Unexpected network or data parsing exception encountered during SteamSpy channel exchange", e);
            return Optional.empty();
        }
    }
}