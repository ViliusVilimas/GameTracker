package lt.viko.eif.GameTracker.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

@Service
public class SteamApiService {

    private final RestClient restClient;

    @Value("${steam.api.key}")
    private String apiKey;

    public SteamApiService(@Value("${steam.api.base-url}") String baseUrl) {
        // We removed the RestClient.Builder from the parameters
        // and instantiate it directly here instead.
        this.restClient = RestClient.builder()
                .baseUrl(baseUrl)
                .build();
    }

    /**
     * Fetches public profile information for a given Steam ID.
     */

    public Object getPlayerSummaries(String steamId) {
        return restClient.get()
                .uri(uriBuilder -> uriBuilder
                        .path("/ISteamUser/GetPlayerSummaries/v0002/")
                        .queryParam("key", apiKey)
                        .queryParam("steamids", steamId)
                        .build())
                .retrieve()
                .body(Object.class); // Spring automatically parses this map/object structure
    }
}