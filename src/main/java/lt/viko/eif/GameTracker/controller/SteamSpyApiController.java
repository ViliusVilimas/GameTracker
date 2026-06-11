package lt.viko.eif.GameTracker.controller;

import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.QueryParam;

import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import lt.viko.eif.GameTracker.service.SteamSpyApiService;
import org.springframework.stereotype.Component;

@Component
@Path("/api/steamspy")
public class SteamSpyApiController {

    private final SteamSpyApiService steamSpyApiService;

    public SteamSpyApiController(SteamSpyApiService steamSpyApiService) {
        this.steamSpyApiService = steamSpyApiService;
    }

    /**
     * Fetch game details for a specific game.
     * URL Example: http://localhost:8080/api/steamspy/game?appId=440
     */

    @GET
    @Path("/game")
    @Produces(MediaType.APPLICATION_JSON)
    public Response getGameDetails(@QueryParam("appId") int appId) {
        return steamSpyApiService.getGameDetails(appId)
                .map(data -> Response.ok(data).build())
                .orElseGet(() -> Response.status(Response.Status.NOT_FOUND)
                        .entity("{\"error\": \"Could not retrieve SteamSpy data for this appId.\"}")
                        .build());
    }

    /**
     * Fetch the global top 100 games.
     * URL Example: http://localhost:8080/api/steamspy/top100
     */

    @GET
    @Path("/top100")
    @Produces(MediaType.APPLICATION_JSON)
    public Response getTop100() {
        return steamSpyApiService.getTop100RecentGames()
                .map(data -> Response.ok(data).build()) // .values() returns just an array of items for cleaner frontend consumption
                .orElseGet(() -> Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                        .entity("{\"error\": \"Failed to retrieve global top 100 data.\"}")
                        .build());
    }

    /**
     * Fetch games by genre.
     * URL Example: http://localhost:8080/api/steamspy/genre?name=Action
     */

    @GET
    @Path("/genre")
    @Produces(MediaType.APPLICATION_JSON)
    public Response getByGenre(@QueryParam("name") String genreName) {
        if (genreName == null || genreName.isBlank()) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity("{\"error\": \"Query param 'name' is required.\"}")
                    .build();
        }
        return steamSpyApiService.getGamesByGenre(genreName)
                .map(data -> Response.ok(data.values()).build())
                .orElseGet(() -> Response.status(Response.Status.NOT_FOUND)
                        .entity("{\"error\": \"Failed to retrieve games for that genre.\"}")
                        .build());
    }
}