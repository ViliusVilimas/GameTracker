package lt.viko.eif.GameTracker.controller;

import jakarta.ws.rs.GET;
import lt.viko.eif.GameTracker.service.SteamApiService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/steam")
@CrossOrigin(origins = "http://localhost:3000") // ──> ALLOWS YOUR FRONT-END TO TALK TO THIS CONTROLLER
public class SteamApiController {

    private final SteamApiService steamApiService;

    public SteamApiController(SteamApiService steamApiService) {
        this.steamApiService = steamApiService;
    }
    /**
     * To use this endpoint, you need to pass the Steam ID as a query parameter.
     * For example: http://localhost:8080/api/steam/player?steamId=76561198000000001"
     */
    @GET
    @GetMapping("/player")
    public ResponseEntity<Object> getPlayerProfile(@RequestParam String steamId) {
        try {
            Object playerData = steamApiService.getPlayerSummaries(steamId);
            return ResponseEntity.ok(playerData);
        } catch (Exception e) {
            return ResponseEntity.status(500).body("Error: " + e.getMessage());
        }
    }
}