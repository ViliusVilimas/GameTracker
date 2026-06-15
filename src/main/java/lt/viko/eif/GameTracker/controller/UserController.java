package lt.viko.eif.GameTracker.controller;

import jakarta.ws.rs.*;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.UriInfo;
import lt.viko.eif.GameTracker.dto.OwnedGameDto;
import lt.viko.eif.GameTracker.dto.SteamDtos;
import lt.viko.eif.GameTracker.dto.UserInfoDto;
import lt.viko.eif.GameTracker.service.EnhancedSteamDataService;
import lt.viko.eif.GameTracker.service.UserAccountService;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * REST Endpoint Controller overseeing security provisioning, user account registrations,
 * session authentications, and external Steam profile data matrix discovery.
 * <p>
 * Satisfies the REST HATEOAS constraint by embedding self-descriptive operational navigation state
 * hypermedia pointers within output payloads, eliminating structural string-escaping anti-patterns.
 * </p>
 *
 * @author GameTracker Team
 * @version 2.2
 */
@Component
@Path("/api/users")
public class UserController {

    private final UserAccountService userAccountService;
    private final EnhancedSteamDataService enhancedSteamDataService;

    /**
     * Constructs the user domain API interface boundary with required processing abstractions.
     * Consforms to the Dependency Inversion Principle (DIP).
     *
     * @param userAccountService        the core security framework boundary for registry and login states
     * @param enhancedSteamDataService the data collection layout aggregator providing synchronized telemetry profile blocks
     */
    public UserController(UserAccountService userAccountService,
                          EnhancedSteamDataService enhancedSteamDataService) {
        this.userAccountService = userAccountService;
        this.enhancedSteamDataService = enhancedSteamDataService;
    }

    /**
     * Provisions a brand-new local user application identity node record.
     * <p>URL Example: {@code POST http://localhost:8080/api/users/register}</p>
     *
     * @param request data transfer object carrying credentials and optional third-party indicators
     * @param uriInfo injected request context details facilitating hypermedia navigation discovery paths
     * @return a JAX-RS {@link Response} signaling structural generation status code along with state transitions
     */
    @POST
    @Path("/register")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Response register(RegisterRequest request, @Context UriInfo uriInfo) {
        if (request.getUsername() == null || request.getUsername().isBlank() ||
                request.getPassword() == null || request.getPassword().isBlank()) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity(new ApiError("Missing mandatory credentials. Username and password fields are required."))
                    .build();
        }

        try {
            userAccountService.register(
                    request.getUsername(),
                    request.getPassword(),
                    request.getSteamId()
            );

            HypermediaResponse<ApiMessage> response = new HypermediaResponse<>(
                    new ApiMessage("User account registered successfully!")
            );
            response.addLink("self", uriInfo.getAbsolutePathBuilder().build().toString());
            response.addLink("login", uriInfo.getBaseUriBuilder().path(UserController.class).path("login").build().toString());

            return Response.status(Response.Status.CREATED).entity(response).build();

        } catch (IllegalArgumentException e) {
            return Response.status(Response.Status.CONFLICT)
                    .entity(new ApiError(e.getMessage()))
                    .build();
        } catch (Exception e) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity(new ApiError(e.getMessage()))
                    .build();
        }
    }

    /**
     * Establishes a synchronized dependency reference pointing an unlinked identity toward an active Steam account.
     * <p>URL Example: {@code POST http://localhost:8080/api/users/alex123/link-steam}</p>
     *
     * @param username the target local tracking system client reference handle identifier
     * @param request  payload data payload enclosing the authenticated remote index profile value
     * @param uriInfo  injected request context details facilitating hypermedia navigation discovery paths
     * @return a JAX-RS {@link Response} validating successful relational link configurations
     */
    @POST
    @Path("/{username}/link-steam")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Response linkSteamProfile(@PathParam("username") String username, LinkSteamRequest request, @Context UriInfo uriInfo) {
        try {
            if (request.getSteamId() == null || request.getSteamId().isBlank()) {
                return Response.status(Response.Status.BAD_REQUEST)
                        .entity(new ApiError("Missing required 'steamId' payload entry inside the parameters body context."))
                        .build();
            }

            userAccountService.linkSteamProfile(username, request.getSteamId());

            HypermediaResponse<ApiMessage> response = new HypermediaResponse<>(
                    new ApiMessage("Steam profile linked successfully")
            );
            response.addLink("self", uriInfo.getAbsolutePathBuilder().build().toString());
            response.addLink("userProfile", uriInfo.getBaseUriBuilder().path(UserController.class).path(username).build().toString());

            return Response.ok(response).build();

        } catch (Exception e) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity(new ApiError(e.getMessage()))
                    .build();
        }
    }

    /**
     * Extracts an aggregated representation layout documenting structural components, friend circles, and linked indicators.
     * <p>URL Example: {@code GET http://localhost:8080/api/users/alex123}</p>
     *
     * @param username targeted search system look-up account identity mapping name
     * @param uriInfo  injected request context details facilitating hypermedia navigation discovery paths
     * @return a JAX-RS {@link Response} capturing user structural dimensions augmented with HATEOAS paths
     */
    @GET
    @Path("/{username}")
    @Produces(MediaType.APPLICATION_JSON)
    public Response getUserInfo(@PathParam("username") String username, @Context UriInfo uriInfo) {
        try {
            Optional<UserInfoDto> userInfo = enhancedSteamDataService.getUserInfo(username);

            if (userInfo.isPresent()) {
                HypermediaResponse<UserInfoDto> response = new HypermediaResponse<>(userInfo.get());
                response.addLink("self", uriInfo.getAbsolutePathBuilder().build().toString());
                response.addLink("profileAlias", uriInfo.getBaseUriBuilder().path(UserController.class).path(username).path("profile").build().toString());
                response.addLink("linkSteamTemplate", uriInfo.getBaseUriBuilder().path(UserController.class).path(username).path("link-steam").toTemplate());

                return Response.ok(response).build();
            } else {
                return Response.status(Response.Status.NOT_FOUND)
                        .entity(new ApiError("User account entry not found or appropriate downstream profiles have not been linked."))
                        .build();
            }

        } catch (Exception e) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity(new ApiError(e.getMessage()))
                    .build();
        }
    }

    /**
     * Aliased gateway endpoint querying and resolving profile metrics information states.
     * <p>URL Example: {@code GET http://localhost:8080/api/users/alex123/profile}</p>
     *
     * @param username profile mapping record evaluation handle target
     * @param uriInfo  injected request context details facilitating hypermedia navigation discovery paths
     * @return a JAX-RS {@link Response} wrapper matching structural account detail models
     */
    @GET
    @Path("/{username}/profile")
    @Produces(MediaType.APPLICATION_JSON)
    public Response getUserProfile(@PathParam("username") String username, @Context UriInfo uriInfo) {
        try {
            Optional<UserInfoDto> profile = enhancedSteamDataService.getUserInfo(username);

            if (profile.isPresent()) {
                HypermediaResponse<UserInfoDto> response = new HypermediaResponse<>(profile.get());
                response.addLink("self", uriInfo.getAbsolutePathBuilder().build().toString());
                response.addLink("rootUserContext", uriInfo.getBaseUriBuilder().path(UserController.class).path(username).build().toString());

                return Response.ok(response).build();
            } else {
                return Response.status(Response.Status.NOT_FOUND)
                        .entity(new ApiError("Target profile entity context could not be located."))
                        .build();
            }
        } catch (Exception e) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity(new ApiError(e.getMessage()))
                    .build();
        }
    }

    /**
     * Queries downstream repositories for tracking entries detailing a specific underlying raw Steam account.
     * <p>URL Example: {@code GET http://localhost:8080/api/users/steam/76561198000000001}</p>
     *
     * @param steamId localized external identity tracker platform specific key
     * @param uriInfo injected request context details facilitating hypermedia navigation discovery paths
     * @return a JAX-RS {@link Response} carrying mapped platform layout models accompanied by validation state links
     */
    @GET
    @Path("/steam/{steamId}")
    @Produces(MediaType.APPLICATION_JSON)
    public Response getSteamUser(@PathParam("steamId") String steamId, @Context UriInfo uriInfo) {
        try {
            Optional<SteamDtos.SteamUserDto> steamUser = enhancedSteamDataService.getSteamUser(steamId);

            if (steamUser.isPresent()) {
                HypermediaResponse<SteamDtos.SteamUserDto> response = new HypermediaResponse<>(steamUser.get());
                response.addLink("self", uriInfo.getAbsolutePathBuilder().build().toString());
                response.addLink("ownedGames", uriInfo.getBaseUriBuilder().path(UserController.class).path("steam").path(steamId).path("games").build().toString());

                return Response.ok(response).build();
            } else {
                return Response.status(Response.Status.NOT_FOUND)
                        .entity(new ApiError("Target physical platform account matching data parameters was not discovered."))
                        .build();
            }

        } catch (Exception e) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity(new ApiError(e.getMessage()))
                    .build();
        }
    }

    /**
     * Resolves software catalogs containing catalog items currently owned by a designated external profile identity.
     * <p>URL Example: {@code GET http://localhost:8080/api/users/steam/76561198000000001/games}</p>
     *
     * @param steamId unique identifier code targeting third-party system components
     * @param uriInfo injected request context details facilitating hypermedia navigation discovery paths
     * @return a JAX-RS {@link Response} mapping owned games dataset parameters
     */
    @GET
    @Path("/steam/{steamId}/games")
    @Produces(MediaType.APPLICATION_JSON)
    public Response getOwnedGames(@PathParam("steamId") String steamId, @Context UriInfo uriInfo) {
        try {
            List<OwnedGameDto> ownedGames = enhancedSteamDataService.getOwnedGames(steamId);

            HypermediaResponse<List<OwnedGameDto>> response = new HypermediaResponse<>(ownedGames);
            response.addLink("self", uriInfo.getAbsolutePathBuilder().build().toString());
            response.addLink("steamProfile", uriInfo.getBaseUriBuilder().path(UserController.class).path("steam").path(steamId).build().toString());

            return Response.ok(response).build();

        } catch (Exception e) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity(new ApiError(e.getMessage()))
                    .build();
        }
    }

    /**
     * Authorizes and challenge matches credentials, fetching complete platform telemetry components upon success.
     * <p>URL Example: {@code POST http://localhost:8080/api/users/login}</p>
     *
     * @param request payload capturing username configuration tags and plain text passes
     * @param uriInfo injected request context details facilitating hypermedia navigation discovery paths
     * @return a JAX-RS {@link Response} envelope housing contextual profile analytics dashboards on success
     */
    @POST
    @Path("/login")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Response login(LoginRequest request, @Context UriInfo uriInfo) {
        if (request.getUsername() == null || request.getUsername().isBlank() ||
                request.getPassword() == null || request.getPassword().isBlank()) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity(new ApiError("Username and password are required fields."))
                    .build();
        }

        try {
            Optional<UserInfoDto> userInfoOpt = userAccountService.login(
                    request.getUsername(),
                    request.getPassword()
            );

            if (userInfoOpt.isPresent()) {
                HypermediaResponse<UserInfoDto> response = new HypermediaResponse<>(userInfoOpt.get());
                response.addLink("self", uriInfo.getAbsolutePathBuilder().build().toString());
                response.addLink("profileDetails", uriInfo.getBaseUriBuilder().path(UserController.class).path(request.getUsername()).build().toString());

                return Response.ok(response).build();
            } else {
                return Response.status(Response.Status.UNAUTHORIZED)
                        .entity(new ApiError("Invalid system validation mismatch: Check username or credential parameters."))
                        .build();
            }

        } catch (Exception e) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity(new ApiError(e.getMessage()))
                    .build();
        }
    }

    // =========================================================================
    // Supporting Domain Payload Encapsulations (Satisfies SRP Requirement)
    // =========================================================================

    /**
     * Standard hypermedia structure ensuring delivery constraints map absolute pathways dynamically.
     *
     * @param <T> data model configuration sequence bound to core content segments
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
     * Decoupled structured object block rendering clean processing exceptions.
     */
    public static class ApiError {
        private final String error;

        public ApiError(String error) {
            this.error = error;
        }

        public String getError() { return error; }
    }

    /**
     * Decoupled object container layout for tracking positive operation notification messages.
     */
    public static class ApiMessage {
        private final String message;

        public ApiMessage(String message) {
            this.message = message;
        }

        public String getMessage() { return message; }
    }

    // =========================================================================
    // Request Data Transfer Specifications
    // =========================================================================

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