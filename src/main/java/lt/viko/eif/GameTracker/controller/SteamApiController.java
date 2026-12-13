package lt.viko.eif.GameTracker.controller;

import jakarta.validation.constraints.Pattern;
import jakarta.websocket.server.PathParam;
import jakarta.ws.rs.DefaultValue;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.UriInfo;
import lt.viko.eif.GameTracker.dto.SteamDtos;
import lt.viko.eif.GameTracker.service.SteamApiService;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

/**
 * REST Endpoint Controller managing access to remote Steam Web API user profile matrices,
 * owned software repositories, and contextual application milestones.
 * <p>
 * Implements the REST HATEOAS constraint by dynamically computing valid execution transition pathways
 * inside the response body payload context and strictly aligns with SOLID structural design clean-coding standards.
 * </p>
 *
 * @author GameTracker Team
 * @version 2.1
 */
@Component
@Path("/api/steam")
public class SteamApiController {

    private final SteamApiService steamApiService;

    /**
     * Initializes the controller configuration with an instance of the backing Steam API client abstraction.
     * Consforms to the Dependency Inversion Principle (DIP).
     *
     * @param steamApiService the core communication gateway orchestrating downstream Web API transactions
     */
    public SteamApiController(SteamApiService steamApiService) {
        this.steamApiService = steamApiService;
    }

    /**
     * Fetches public profile summaries matching a specific user account identification string.
     * <p>URL Example: {@code http://localhost:8080/api/steam/player?steamId=76561198000000001}</p>
     *
     * @param steamId unique identification string targeting a target user account configuration
     * @param uriInfo injected infrastructure context allowing absolute target path assembly maps
     * @return a JAX-RS {@link Response} envelope containing the targeted hypermedia wrapped profile model
     */

    @GET
    @Path("/player")
    @Produces(MediaType.APPLICATION_JSON)
    public Response getPlayerProfile(
            @QueryParam("steamId")
            @Pattern(regexp = "^\\d{17}$", message = "The 'steamId' query parameter must be exactly 17 digits")
            String steamId,
            @Context UriInfo uriInfo) {
        if (steamId == null || steamId.isBlank()) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity(new ApiError("Missing or invalid 'steamId' query parameter."))
                    .build();
        }

        try {
            return steamApiService.getPlayerSummaries(steamId)
                    .map(playerData -> {
                        HypermediaResponse<SteamDtos.SteamUserDto> response = new HypermediaResponse<>(playerData);

                        response.addLink("self", uriInfo.getAbsolutePathBuilder().queryParam("steamId", steamId).build().toString());
                        response.addLink("ownedGames", uriInfo.getBaseUriBuilder().path(SteamApiController.class).path("owned-games").queryParam("steamId", steamId).build().toString());
                        response.addLink("recentGames", uriInfo.getBaseUriBuilder().path(SteamApiController.class).path("recent-games").queryParam("steamId", steamId).build().toString());

                        return Response.ok(response).build();
                    })
                    .orElseGet(() -> Response.status(Response.Status.NOT_FOUND)
                            .entity(new ApiError("Player summaries could not be obtained from Steam. Profile may be hidden."))
                            .build());
        } catch (Exception e) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity(new ApiError(e.getMessage()))
                    .build();
        }
    }

    /**
     * Fetches a listing collection detailing individual software assets owned by a specific player account entity.
     * <p>URL Example: {@code http://localhost:8080/api/steam/owned-games?steamId=76561198000000001}</p>
     *
     * @param steamId          unique account identity indicator string context
     * @param includeAppInfo   flag property declaring whether complete metadata descriptions populate records
     * @param includeFreeGames flag declaring whether free application packages parse into the final result map
     * @param uriInfo          injected infrastructure context allowing absolute target path assembly maps
     * @return a JAX-RS {@link Response} mapping owned application data details bounded to hypermedia state links
     */
    @GET
    @Path("/owned-games")
    @Produces(MediaType.APPLICATION_JSON)
    public Response getOwnedGames(
            @QueryParam("steamId") String steamId,
            @QueryParam("includeAppInfo") @DefaultValue("true") boolean includeAppInfo,
            @QueryParam("includeFreeGames") @DefaultValue("false") boolean includeFreeGames,
            @Context UriInfo uriInfo) {
        if (steamId == null || steamId.isBlank()) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity(new ApiError("Missing or invalid 'steamId' query parameter."))
                    .build();
        }
        try {
            return steamApiService.getOwnedGames(steamId, includeAppInfo, includeFreeGames)
                    .map(gamesData -> {
                        HypermediaResponse<SteamDtos.OwnedGamesRoot> response = new HypermediaResponse<>(gamesData);

                        response.addLink("self", uriInfo.getRequestUri().toString());
                        response.addLink("playerProfile", uriInfo.getBaseUriBuilder().path(SteamApiController.class).path("player").queryParam("steamId", steamId).build().toString());

                        return Response.ok(response).build();
                    })
                    .orElseGet(() -> Response.status(Response.Status.NOT_FOUND)
                            .entity(new ApiError("Could not retrieve owned games. Profile configuration states might be private."))
                            .build());
        } catch (Exception e) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity(new ApiError(e.getMessage()))
                    .build();
        }
    }

    /**
     * Pulls chronological usage logs identifying applications recently run by a specific user profile context.
     * <p>URL Example: {@code http://localhost:8080/api/steam/recent-games?steamId=76561198000000001&count=5}</p>
     *
     * @param steamId unique string format key tracking profiles
     * @param count   numeric tracking evaluation limit depth bounds
     * @param uriInfo injected infrastructure context allowing absolute target path assembly maps
     * @return a JAX-RS {@link Response} envelope detailing active engagement history and dynamic execution pathways
     */
    @GET
    @Path("/recent-games")
    @Produces(MediaType.APPLICATION_JSON)
    public Response getRecentlyPlayedGames(
            @QueryParam("steamId") String steamId,
            @QueryParam("count") Integer count,
            @Context UriInfo uriInfo) {
        if (steamId == null || steamId.isBlank()) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity(new ApiError("Missing or invalid 'steamId' query parameter."))
                    .build();
        }
        try {
            return steamApiService.getRecentlyPlayedGames(steamId, count)
                    .map(recentData -> {
                        HypermediaResponse<SteamDtos.RecentlyPlayedRoot> response = new HypermediaResponse<>(recentData);

                        response.addLink("self", uriInfo.getRequestUri().toString());
                        response.addLink("playerProfile", uriInfo.getBaseUriBuilder().path(SteamApiController.class).path("player").queryParam("steamId", steamId).build().toString());

                        return Response.ok(response).build();
                    })
                    .orElseGet(() -> Response.status(Response.Status.NOT_FOUND)
                            .entity(new ApiError("Could not retrieve recently played games data records."))
                            .build());
        } catch (Exception e) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity(new ApiError(e.getMessage()))
                    .build();
        }
    }

    /**
     * Resolves distribution metrics documenting overall completion rates for platform trophies across game populations.
     * <p>URL Example: {@code http://localhost:8080/api/steam/global-achievements?appId=440}</p>
     *
     * @param appId   unique application tracking identifier code sequence
     * @param uriInfo injected infrastructure context allowing absolute target path assembly maps
     * @return a JAX-RS {@link Response} housing standard ratios integrated inside a hypermedia envelope structure
     */
    @GET
    @Path("/global-achievements")
    @Produces(MediaType.APPLICATION_JSON)
    public Response getGlobalAchievements(@QueryParam("appId") String appId, @Context UriInfo uriInfo) {
        if (appId == null || appId.isBlank()) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity(new ApiError("Missing or invalid 'appId' query parameter."))
                    .build();
        }

        try {
            return steamApiService.getGlobalAchievementPercentagesForApp(appId)
                    .map(achievementData -> {
                        HypermediaResponse<SteamDtos.GlobalAchievementsRoot> response = new HypermediaResponse<>(achievementData);

                        response.addLink("self", uriInfo.getAbsolutePathBuilder().queryParam("appId", appId).build().toString());
                        response.addLink("gameSchema", uriInfo.getBaseUriBuilder().path(SteamApiController.class).path("game-schema").queryParam("appId", appId).build().toString());

                        return Response.ok(response).build();
                    })
                    .orElseGet(() -> Response.status(Response.Status.NOT_FOUND)
                            .entity(new ApiError("Could not retrieve achievement data for the specified game application."))
                            .build());
        } catch (Exception e) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity(new ApiError(e.getMessage()))
                    .build();
        }
    }

    /**
     * Maps and correlates unique user completion records against core application baseline milestones.
     * <p>URL Example: {@code http://localhost:8080/api/steam/user-achievements?appId=440&steamId=76561198000000001}</p>
     *
     * @param appId    unique system index reference targeting a precise software module
     * @param steamId  unique identification string capturing a single targeted individual profile layer
     * @param language translation locale localization context routing configurations
     * @param uriInfo  injected infrastructure context allowing absolute target path assembly maps
     * @return a JAX-RS {@link Response} mapping overall milestones matching individual account bounds
     */
    @GET
    @Path("/user-achievements")
    @Produces(MediaType.APPLICATION_JSON)
    public Response getUserAchievements(
            @QueryParam("appId") String appId,
            @QueryParam("steamId") String steamId,
            @QueryParam("language") @DefaultValue("english") String language,
            @Context UriInfo uriInfo) {

        if (appId == null || appId.isBlank() || steamId == null || steamId.isBlank()) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity(new ApiError("Missing required parameters. 'appId' and 'steamId' must both be populated."))
                    .build();
        }

        return steamApiService.getUserAchievements(appId, steamId, language)
                .map(data -> {
                    HypermediaResponse<Object> response = new HypermediaResponse<>(data);

                    response.addLink("self", uriInfo.getRequestUri().toString());
                    response.addLink("globalPercentages", uriInfo.getBaseUriBuilder().path(SteamApiController.class).path("global-achievements").queryParam("appId", appId).build().toString());
                    response.addLink("playerProfile", uriInfo.getBaseUriBuilder().path(SteamApiController.class).path("player").queryParam("steamId", steamId).build().toString());

                    return Response.ok(response).build();
                })
                .orElseGet(() -> Response.status(Response.Status.NOT_FOUND)
                        .entity(new ApiError("Could not resolve personalized user achievement states for this game context."))
                        .build());
    }

    /**
     * Resolves structural application specifications, schema properties, localization templates and string tables.
     * <p>URL Example: {@code http://localhost:8080/api/steam/game-schema?appId=440}</p>
     *
     * @param appId    unique target module software reference tag
     * @param language target regional localization context configuration
     * @param uriInfo  injected infrastructure context allowing absolute target path assembly maps
     * @return a JAX-RS {@link Response} parsing configuration models enriched with discovery resource states
     */
    @GET
    @Path("/game-schema")
    @Produces(MediaType.APPLICATION_JSON)
    public Response getGameSchema(
            @QueryParam("appId") String appId,
            @QueryParam("language") @DefaultValue("english") String language,
            @Context UriInfo uriInfo) {

        if (appId == null || appId.isBlank()) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity(new ApiError("The query parameter 'appId' is required and must not be empty."))
                    .build();
        }

        return steamApiService.getGameSchema(appId, language)
                .map(data -> {
                    HypermediaResponse<String> response = new HypermediaResponse<>(data);

                    response.addLink("self", uriInfo.getRequestUri().toString());
                    response.addLink("globalPercentages", uriInfo.getBaseUriBuilder().path(SteamApiController.class).path("global-achievements").queryParam("appId", appId).build().toString());

                    return Response.ok(response).build();
                })
                .orElseGet(() -> Response.status(Response.Status.NOT_FOUND)
                        .entity(new ApiError("Target platform schema structural definition configuration file not discovered."))
                        .build());
    }

    /**
     * Wrapper layer encapsulating state validation response structures with hypermedia discovery paths.
     *
     * @param <T> the data content type being carried within the payload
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
     * Standardized error response layout separating core model formatting logic.
     */
    public static class ApiError {
        private final String error;

        public ApiError(String error) {
            this.error = error;
        }

        public String getError() { return error; }
    }
}