package lt.viko.eif.GameTracker.controller;

import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.UriInfo;
import lt.viko.eif.GameTracker.dto.SteamDtos;
import lt.viko.eif.GameTracker.service.SteamSpyApiService;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

/**
 * REST Endpoint Controller managing access to public SteamSpy analytical catalog records.
 * <p>
 * Fully satisfies the REST HATEOAS engine constraint by dynamically providing hypermedia state
 * transition links alongside requested resources, and complies with SOLID principles by decoupling
 * data contracts from response assembly patterns.
 * </p>
 *
 * @author GameTracker Team
 * @version 2.1
 */
@Component
@Path("/api/steamspy")
public class SteamSpyApiController {

    private final SteamSpyApiService steamSpyApiService;

    /**
     * Constructs the controller with an implementation of the decoupled API client abstraction.
     * Consforms to the Dependency Inversion Principle (DIP).
     *
     * @param steamSpyApiService the service contract handling background external API exchanges
     */
    public SteamSpyApiController(SteamSpyApiService steamSpyApiService) {
        this.steamSpyApiService = steamSpyApiService;
    }

    /**
     * Fetches analytical catalog specifics and telemetry for a single application index.
     * <p>URL Example: {@code http://localhost:8080/api/steamspy/game?appId=440}</p>
     *
     * @param appId   the structural evaluation target application code identification key
     * @param uriInfo injected request context used to assemble dynamic hypermedia paths
     * @return a JAX-RS {@link Response} envelope detailing the target resource wrapped with HATEOAS links
     */
    @GET
    @Path("/game")
    @Produces(MediaType.APPLICATION_JSON)
    public Response getGameDetails(@QueryParam("appId") int appId, @Context UriInfo uriInfo) {
        return steamSpyApiService.getGameDetails(appId)
                .map(data -> {
                    HypermediaResponse<SteamDtos.SteamSpyGameDetailsDto> response = new HypermediaResponse<>(data);

                    // Core HATEOAS Self Link Assembly
                    response.addLink("self", uriInfo.getAbsolutePathBuilder().queryParam("appId", appId).build().toString());
                    // Discovery Navigation Link Assembly
                    response.addLink("top100", uriInfo.getBaseUriBuilder().path(SteamSpyApiController.class).path("top100").build().toString());

                    return Response.ok(response).build();
                })
                .orElseGet(() -> Response.status(Response.Status.NOT_FOUND)
                        .entity(new ApiError("Could not retrieve SteamSpy analytical data for App ID: " + appId))
                        .build());
    }

    /**
     * Fetches current trending metrics outlining the global top 100 recent game records.
     * <p>URL Example: {@code http://localhost:8080/api/steamspy/top100}</p>
     *
     * @param uriInfo injected request context used to assemble dynamic hypermedia paths
     * @return a JAX-RS {@link Response} envelope detailing the top 100 dataset wrapped with HATEOAS links
     */
    @GET
    @Path("/top100")
    @Produces(MediaType.APPLICATION_JSON)
    public Response getTop100(@Context UriInfo uriInfo) {
        return steamSpyApiService.getTop100RecentGames()
                .map(data -> {
                    HypermediaResponse<Map<String, SteamDtos.SteamSpySummaryDto>> response = new HypermediaResponse<>(data);

                    response.addLink("self", uriInfo.getAbsolutePathBuilder().build().toString());
                    response.addLink("gameDetailsTemplate", uriInfo.getBaseUriBuilder().path(SteamSpyApiController.class).path("game").toTemplate() + "?appId={appId}");

                    return Response.ok(response).build();
                })
                .orElseGet(() -> Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                        .entity(new ApiError("Failed to safely access or parse global top 100 analytics records."))
                        .build());
    }

    /**
     * Filters and collects catalog tracking nodes grouped under a explicit technical categorization genre flag.
     * <p>URL Example: {@code http://localhost:8080/api/steamspy/genre?name=Action}</p>
     *
     * @param genreName the exact naming label of the targeted segment parameter to analyze
     * @param uriInfo   injected request context used to assemble dynamic hypermedia paths
     * @return a JAX-RS {@link Response} envelope containing categorized data slices wrapped with HATEOAS links
     */
    @GET
    @Path("/genre")
    @Produces(MediaType.APPLICATION_JSON)
    public Response getByGenre(@QueryParam("name") String genreName, @Context UriInfo uriInfo) {
        if (genreName == null || genreName.isBlank()) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity(new ApiError("The query parameter 'name' is required and must not be empty."))
                    .build();
        }

        return steamSpyApiService.getGamesByGenre(genreName)
                .map(data -> {
                    HypermediaResponse<Object> response = new HypermediaResponse<>(data.values());

                    response.addLink("self", uriInfo.getAbsolutePathBuilder().queryParam("name", genreName).build().toString());
                    response.addLink("top100", uriInfo.getBaseUriBuilder().path(SteamSpyApiController.class).path("top100").build().toString());

                    return Response.ok(response).build();
                })
                .orElseGet(() -> Response.status(Response.Status.NOT_FOUND)
                        .entity(new ApiError("No valid tracking records discovered under the category index: " + genreName))
                        .build());
    }

    // =========================================================================
    // Support DTO Encapsulations (Satisfies SRP - Overcomes raw string hacks)
    // =========================================================================

    /**
     * Standardized JSON payload layout mapping hypermedia state properties alongside values.
     */
    public static class HypermediaResponse<T> {
        private final T data;
        private final Map<String, String> _links = new HashMap<>();

        public HypermediaResponse(T data) {
            this.data = data;
        }

        public void addLink(String rel, String href) {
            this._links.put(rel, href);
        }

        public T getData() { return data; }
        public Map<String, String> get_links() { return _links; }
    }

    /**
     * Standardized decoupled error serialization object block.
     */
    public static class ApiError {
        private final String error;

        public ApiError(String error) {
            this.error = error;
        }

        public String getError() { return error; }
    }
}