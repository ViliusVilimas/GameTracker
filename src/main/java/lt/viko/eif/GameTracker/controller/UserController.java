package lt.viko.eif.GameTracker.controller;

import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import lt.viko.eif.GameTracker.dto.*;
import lt.viko.eif.GameTracker.entity.SteamLogin;
import lt.viko.eif.GameTracker.service.EnhancedSteamDataService;
import lt.viko.eif.GameTracker.service.UserAccountService;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

/**
 * Controller for user-related operations
 */
@Component
@Path("/api/users")
public class UserController {

    private final UserAccountService userAccountService;
    private final EnhancedSteamDataService enhancedSteamDataService;

    public UserController(UserAccountService userAccountService,
                         EnhancedSteamDataService enhancedSteamDataService) {
        this.userAccountService = userAccountService;
        this.enhancedSteamDataService = enhancedSteamDataService;
    }

    /**
     * Create a new user account with or without an accompanying steam ID
     * POST /api/users/register
     * Body format with Steam: {"username": "u1", "password": "p1", "steamId": "765611..."}
     * Body format without Steam: {"username": "u1", "password": "p1"}
     */
    @POST
    @Path("/register")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Response register(RegisterRequest request) {
        // MODIFIED: Only username and password parameters are strictly mandatory now
        if (request.getUsername() == null || request.getUsername().isBlank() ||
                request.getPassword() == null || request.getPassword().isBlank()) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity("{\"error\": \"Missing mandatory credentials. Username and password fields are required.\"}")
                    .build();
        }

        try {
            // Passes steamId down (which can cleanly be null or empty string now)
            userAccountService.register(
                    request.getUsername(),
                    request.getPassword(),
                    request.getSteamId()
            );

            return Response.status(Response.Status.CREATED)
                    .entity("{\"message\": \"User account registered successfully!\"}")
                    .build();

        } catch (IllegalArgumentException e) {
            return Response.status(Response.Status.CONFLICT)
                    .entity("{\"error\": \"" + e.getMessage() + "\"}")
                    .build();
        } catch (Exception e) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity("{\"error\": \"" + e.getMessage() + "\"}")
                    .build();
        }
    }

    /**
     * Link steam profile to existing account
     * POST /api/users/{username}/link-steam
     * Body: {"steamId": "76561198000000001"}
     */
    @POST
    @Path("/{username}/link-steam")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Response linkSteamProfile(@PathParam("username") String username, LinkSteamRequest request) {
        try {
            if (request.getSteamId() == null) {
                return Response.status(Response.Status.BAD_REQUEST)
                    .entity("{\"error\": \"Missing steamId in request body\"}")
                    .build();
            }

            userAccountService.linkSteamProfile(username, request.getSteamId());

            return Response.ok()
                .entity("{\"message\": \"Steam profile linked successfully\"}")
                .build();

        } catch (Exception e) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                .entity("{\"error\": \"" + e.getMessage() + "\"}")
                .build();
        }
    }

    /**
     * Get user information (Name, steam profile, friend list)
     * GET /api/users/{username}
     */
    @GET
    @Path("/{username}")
    @Produces(MediaType.APPLICATION_JSON)
    public Response getUserInfo(@PathParam("username") String username) {
        try {
            Optional<UserInfoDto> userInfo = enhancedSteamDataService.getUserInfo(username);

            if (userInfo.isPresent()) {
                return Response.ok(userInfo.get()).build();
            } else {
                return Response.status(Response.Status.NOT_FOUND)
                    .entity("{\"error\": \"User not found or steam profile not linked\"}")
                    .build();
            }

        } catch (Exception e) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                .entity("{\"error\": \"" + e.getMessage() + "\"}")
                .build();
        }
    }

    /**
     * Get steam user profile
     * GET /api/users/steam/{steamId}
     */
    @GET
    @Path("/steam/{steamId}")
    @Produces(MediaType.APPLICATION_JSON)
    public Response getSteamUser(@PathParam("steamId") String steamId) {
        try {
            Optional<SteamDtos.SteamUserDto> steamUser = enhancedSteamDataService.getSteamUser(steamId);

            if (steamUser.isPresent()) {
                return Response.ok(steamUser.get()).build();
            } else {
                return Response.status(Response.Status.NOT_FOUND)
                    .entity("{\"error\": \"Steam user not found\"}")
                    .build();
            }

        } catch (Exception e) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                .entity("{\"error\": \"" + e.getMessage() + "\"}")
                .build();
        }
    }

    /**
     * Get owned games for a steam user
     * GET /api/users/steam/{steamId}/games
     */
    @GET
    @Path("/steam/{steamId}/games")
    @Produces(MediaType.APPLICATION_JSON)
    public Response getOwnedGames(@PathParam("steamId") String steamId) {
        try {
            List<OwnedGameDto> ownedGames = enhancedSteamDataService.getOwnedGames(steamId);

            return Response.ok(ownedGames).build();

        } catch (Exception e) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                .entity("{\"error\": \"" + e.getMessage() + "\"}")
                .build();
        }
    }

    /**
     * Authenticate user credentials
     * POST /api/users/login
     * Body: {"username": "user123", "password": "mypassword"}
     */
    @POST
    @Path("/login")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Response login(LoginRequest request) {
        if (request.getUsername() == null || request.getUsername().isBlank() ||
                request.getPassword() == null || request.getPassword().isBlank()) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity("{\"error\": \"Username and password are required fields.\"}")
                    .build();
        }

        try {
            // Authenticate and fetch full front-end context DTO
            Optional<UserInfoDto> userInfoOpt = userAccountService.login(
                    request.getUsername(),
                    request.getPassword()
            );

            if (userInfoOpt.isPresent()) {
                // Return 200 OK along with the populated UserInfoDto containing Steam info
                return Response.ok(userInfoOpt.get()).build();
            } else {
                // Return 401 Unauthorized if bad credentials or account doesn't exist
                return Response.status(Response.Status.UNAUTHORIZED)
                        .entity("{\"error\": \"Invalid username or password.\"}")
                        .build();
            }

        } catch (Exception e) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity("{\"error\": \"" + e.getMessage() + "\"}")
                    .build();
        }
    }

    @GET
    @Path("/{username}/profile")
    @Produces(MediaType.APPLICATION_JSON)
    public Response getUserProfile(@PathParam("username") String username) {
        try {
            // Update method calls to expect the nested record definition
            Optional<UserInfoDto> profile = enhancedSteamDataService.getUserInfo(username);

            if (profile.isPresent()) {
                return Response.ok(profile.get()).build();
            } else {
                return Response.status(Response.Status.NOT_FOUND)
                        .entity("{\"error\": \"User profile not found\"}")
                        .build();
            }
        } catch (Exception e) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity("{\"error\": \"" + e.getMessage() + "\"}")
                    .build();
        }
    }

    // Request DTOs for POST endpoints
    public static class RegisterRequest {
        private String username;
        private String password;
        private String steamId;

        public String getUsername() { return username; }
        public void setUsername(String username) { this.username = username; }
        public String getPassword() { return password; }
        public void setPassword(String password) { this.password = password; }
        public String getSteamId() { return steamId; }
        public void setSteamId(String steamId) { this.steamId = steamId; }
    }

    public static class LinkSteamRequest {
        private String steamId;

        public String getSteamId() { return steamId; }
        public void setSteamId(String steamId) { this.steamId = steamId; }
    }
    public static class LoginRequest {
        private String username;
        private String password;

        public String getUsername() { return username; }
        public void setUsername(String username) { this.username = username; }
        public String getPassword() { return password; }
        public void setPassword(String password) { this.password = password; }
    }

}
