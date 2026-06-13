package lt.viko.eif.GameTracker.controller;

import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import lt.viko.eif.GameTracker.dto.GameDto;
import lt.viko.eif.GameTracker.service.EnhancedSteamDataService;
import org.springframework.stereotype.Component;

import java.util.Optional;

/**
 * Controller for game-related operations
 * All GET methods check database first, then fetch from API if not found
 */
@Component
@Path("/api/games")
public class GameController {

    private final EnhancedSteamDataService enhancedSteamDataService;

    public GameController(EnhancedSteamDataService enhancedSteamDataService) {
        this.enhancedSteamDataService = enhancedSteamDataService;
    }

    /**
     * Get game information with global achievements and categories
     * GET /api/games/{appId}
     * Checks database first, fetches from API if not found
     */
    @GET
    @Path("/{appId}")
    @Produces(MediaType.APPLICATION_JSON)
    public Response getGame(@PathParam("appId") Integer appId) {
        try {
            Optional<GameDto> game = enhancedSteamDataService.getGame(appId);

            if (game.isPresent()) {
                return Response.ok(game.get()).build();
            } else {
                return Response.status(Response.Status.NOT_FOUND)
                    .entity("{\"error\": \"Game not found\"}")
                    .build();
            }

        } catch (Exception e) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                .entity("{\"error\": \"" + e.getMessage() + "\"}")
                .build();
        }
    }
}
