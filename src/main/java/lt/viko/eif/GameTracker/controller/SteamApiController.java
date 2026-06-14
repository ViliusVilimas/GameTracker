package lt.viko.eif.GameTracker.controller;

import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.DefaultValue;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import lt.viko.eif.GameTracker.dto.SteamDtos;
import lt.viko.eif.GameTracker.service.SteamApiService;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component // Tells Spring to manage this bean so it can inject SteamApiService
@Path("/api/steam")
public class SteamApiController {

    private final SteamApiService steamApiService;
    public SteamApiController(SteamApiService steamApiService) {
        this.steamApiService = steamApiService;
    }

    /**
     * Fetch public profile summaries.
     * URL Example: http://localhost:8080/api/steam/player?steamId=76561198000000001
     */
    @GET
    @Path("/player")
    @Produces(MediaType.APPLICATION_JSON)
    public Response getPlayerProfile(@QueryParam("steamId") String steamId) {
        try {
            // Unwrapping the Optional returned by the cacheable service layer
            Optional<SteamDtos.PlayerSummariesRoot> playerData = steamApiService.getPlayerSummaries(steamId);

            if (playerData.isPresent()) {
                return Response.ok(playerData.get()).build();
            } else {
                return Response.status(Response.Status.NOT_FOUND)
                        .entity("{\"error\": \"Player summaries could not be obtained from Steam.\"}")
                        .build();
            }
        } catch (Exception e) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity("{\"error\": \"" + e.getMessage() + "\"}")
                    .build();
        }
    }

    /**
     * Fetch games owned by a player.
     * URL Example: http://localhost:8080/api/steam/owned-games?steamId=76561198000000001&includeAppInfo=true&includeFreeGames=false
     */
    @GET
    @Path("/owned-games")
    @Produces(MediaType.APPLICATION_JSON)
    public Response getOwnedGames(
            @QueryParam("steamId") String steamId,
            @QueryParam("includeAppInfo") @DefaultValue("true") boolean includeAppInfo,
            @QueryParam("includeFreeGames") @DefaultValue("false") boolean includeFreeGames) {
        if (steamId == null || steamId.isBlank()) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity("{\"error\": \"Missing or invalid steamId query parameter.\"}")
                    .build();
        }
        try {
            return steamApiService.getOwnedGames(steamId, includeAppInfo, includeFreeGames)
                    .map(gamesData -> Response.ok(gamesData).build())
                    .orElseGet(() -> Response.status(Response.Status.NOT_FOUND)
                            .entity("{\"error\": \"Could not retrieve owned games. Profile might be private.\"}")
                            .build());
        } catch (Exception e) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity("{\"error\": \"" + e.getMessage() + "\"}")
                    .build();
        }
    }

    /**
     * Fetch recently played games by a player.
     * URL Example: http://localhost:8080/api/steam/recent-games?steamId=76561198000000001&count=5
     */
    @GET
    @Path("/recent-games")
    @Produces(MediaType.APPLICATION_JSON)
    public Response getRecentlyPlayedGames(
            @QueryParam("steamId") String steamId,
            @QueryParam("count") Integer count) {
        if (steamId == null || steamId.isBlank()) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity("{\"error\": \"Missing or invalid steamId query parameter.\"}")
                    .build();
        }
        try {
            return steamApiService.getRecentlyPlayedGames(steamId, count)
                    .map(recentData -> Response.ok(recentData).build())
                    .orElseGet(() -> Response.status(Response.Status.NOT_FOUND)
                            .entity("{\"error\": \"Could not retrieve recently played games.\"}")
                            .build());
        } catch (Exception e) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity("{\"error\": \"" + e.getMessage() + "\"}")
                    .build();
        }
    }

    /**
     * Fetch news for a specific game application.
     * URL Example: http://localhost:8080/api/steam/game-news?appId=440&count=3&maxLength=300
     */
    @GET
    @Path("/game-news")
    @Produces(MediaType.APPLICATION_JSON) // Explicitly sets response type to JSON
    public Response getGameNews(
            @QueryParam("appId") String appId,
            @QueryParam("count") Integer count,
            @QueryParam("maxLength") Integer maxLength) {

        if (appId == null || appId.isBlank()) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity("{\"error\": \"Missing or invalid appId query parameter.\"}")
                    .build();
        }
        try {
            return steamApiService.getNewsForApp(appId, count, maxLength)
                    .map(newsData -> Response.ok(newsData).build())
                    .orElseGet(() -> Response.status(Response.Status.NOT_FOUND)
                            .entity("{\"error\": \"Could not retrieve news for the specified game.\"}")
                            .build());
        } catch (Exception e) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity("{\"error\": \"" + e.getMessage() + "\"}")
                    .build();
        }
    }

    /**
     * Fetch global achievement unlock percentages for a game.
     * URL Example: http://localhost:8080/api/steam/global-achievements?appId=440
     */
    @GET
    @Path("/global-achievements")
    @Produces(MediaType.APPLICATION_JSON)
    public Response getGlobalAchievements(@QueryParam("appId") String appId) {
        if (appId == null || appId.isBlank()) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity("{\"error\": \"Missing or invalid appId query parameter.\"}")
                    .build();
        }

        try {
            return steamApiService.getGlobalAchievementPercentagesForApp(appId)
                    .map(achievementData -> Response.ok(achievementData).build())
                    .orElseGet(() -> Response.status(Response.Status.NOT_FOUND)
                            .entity("{\"error\": \"Could not retrieve achievement data for the specified game.\"}")
                            .build());
        } catch (Exception e) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity("{\"error\": \"" + e.getMessage() + "\"}")
                    .build();
        }
    }

    @GET
    @Path("/user-achievements")
    @Produces(MediaType.APPLICATION_JSON)
    public Response getUserAchievements(
            @QueryParam("appId") String appId,
            @QueryParam("steamId") String steamId) {

        if (appId == null || appId.isBlank() ||
                steamId == null || steamId.isBlank()) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity("{\"error\":\"Missing appId or steamId\"}")
                    .build();
        }

        try {
            return steamApiService.getUserAchievements(appId, steamId)
                    .map(data -> Response.ok(data).build())
                    .orElseGet(() -> Response.status(Response.Status.NOT_FOUND)
                            .entity("{\"error\":\"No achievements returned\"}")
                            .build());
        } catch (Exception e) {
            e.printStackTrace();
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity("{\"error\":\"" + e.getMessage() + "\"}")
                    .build();
        }
    }

    @GET
    @Path("/game-schema")
    @Produces(MediaType.APPLICATION_JSON)
    public Response getGameSchema(@QueryParam("appId") String appId) {

        if (appId == null || appId.isBlank()) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity("{\"error\":\"Missing appId\"}")
                    .build();
        }

        return steamApiService.getGameSchema(appId)
                .map(data -> Response.ok(data).build())
                .orElseGet(() -> Response.status(Response.Status.NOT_FOUND)
                        .entity("{\"error\":\"Schema not found\"}")
                        .build());
    }
}