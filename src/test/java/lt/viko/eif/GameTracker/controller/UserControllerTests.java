package lt.viko.eif.GameTracker.controller;

import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.UriBuilder;
import jakarta.ws.rs.core.UriInfo;
import lt.viko.eif.GameTracker.dto.OwnedGameDto;
import lt.viko.eif.GameTracker.dto.SteamDtos;
import lt.viko.eif.GameTracker.dto.UserInfoDto;
import lt.viko.eif.GameTracker.dto.UserRequestDtos;
import lt.viko.eif.GameTracker.service.EnhancedSteamDataService;
import lt.viko.eif.GameTracker.service.UserAccountService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import java.net.URI;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class UserControllerTests {

    @Mock
    private UserAccountService userAccountService;

    @Mock
    private EnhancedSteamDataService enhancedSteamDataService;

    @Mock
    private UriInfo uriInfo;

    @Mock
    private UriBuilder uriBuilder;

    private UserController userController;

    @BeforeEach
    void setUp() {
        userController = new UserController(userAccountService, enhancedSteamDataService);

        // Setup common UriInfo mock behavior
        when(uriInfo.getAbsolutePathBuilder()).thenReturn(uriBuilder);
        when(uriInfo.getBaseUriBuilder()).thenReturn(uriBuilder);
        when(uriBuilder.path(any(Class.class))).thenReturn(uriBuilder);
        when(uriBuilder.path(anyString())).thenReturn(uriBuilder);
        when(uriBuilder.build()).thenReturn(URI.create("http://localhost:8080/api/users"));
        when(uriBuilder.toTemplate()).thenReturn("http://localhost:8080/api/users/{username}/link-steam");
    }

    @Nested
    @DisplayName("Register endpoint testai")
    class RegisterTests {

        @Test
        @DisplayName("Jei registracija pavyko, turėtų būti grąžintas statusas „CREATED“")
        void register_Success_ReturnsCreated() {
            UserRequestDtos.RegistrationRequest request =
                    new UserRequestDtos.RegistrationRequest("testuser", "password123", "12345678901234567");

            doNothing().when(userAccountService).register(any());

            Response response = userController.register(request, uriInfo);

            assertEquals(Response.Status.CREATED.getStatusCode(), response.getStatus());
            verify(userAccountService).register(request);
        }

        @Test
        @DisplayName("Jei vartotojo vardas jau egzistuoja, turėtų grąžinti statusą „CONFLICT“")
        void register_UsernameExists_ReturnsConflict() {
            UserRequestDtos.RegistrationRequest request =
                    new UserRequestDtos.RegistrationRequest("existinguser", "password123", null);

            doThrow(new IllegalArgumentException("Username already taken"))
                    .when(userAccountService).register(any());

            Response response = userController.register(request, uriInfo);

            assertEquals(Response.Status.CONFLICT.getStatusCode(), response.getStatus());
        }

        @Test
        @DisplayName("Jei įvyksta netikėta išimtis, turėtų būti grąžinta INTERNAL_SERVER_ERROR")
        void register_UnexpectedException_ReturnsServerError() {
            UserRequestDtos.RegistrationRequest request =
                    new UserRequestDtos.RegistrationRequest("testuser", "password123", null);

            doThrow(new RuntimeException("Database connection failed"))
                    .when(userAccountService).register(any());

            Response response = userController.register(request, uriInfo);

            assertEquals(Response.Status.INTERNAL_SERVER_ERROR.getStatusCode(), response.getStatus());
        }
    }

    @Nested
    @DisplayName("Login endpoint testai")
    class LoginTests {

        @Test
        @DisplayName("Sėkmingai prisijungus turėtų būti grąžintas „OK“ su vartotojo informacija")
        void login_ValidCredentials_ReturnsOkWithUserInfo() {
            UserRequestDtos.LoginRequest request =
                    new UserRequestDtos.LoginRequest("testuser", "password123");
            UserInfoDto userInfo = mock(UserInfoDto.class);

            when(userAccountService.login(any())).thenReturn(Optional.of(userInfo));

            Response response = userController.login(request, uriInfo);

            assertEquals(Response.Status.OK.getStatusCode(), response.getStatus());
            assertNotNull(response.getEntity());
        }

        @Test
        @DisplayName("Jei prisijungimo duomenys neteisingi, turėtų būti grąžintas pranešimas „UNAUTHORIZED“")
        void login_InvalidCredentials_ReturnsUnauthorized() {
            UserRequestDtos.LoginRequest request =
                    new UserRequestDtos.LoginRequest("testuser", "wrongpassword");

            when(userAccountService.login(any())).thenReturn(Optional.empty());

            Response response = userController.login(request, uriInfo);

            assertEquals(Response.Status.UNAUTHORIZED.getStatusCode(), response.getStatus());
        }

        @Test
        @DisplayName("Jei prisijungimo metu kyla išimtis, turėtų būti grąžinta INTERNAL_SERVER_ERROR")
        void login_Exception_ReturnsServerError() {
            UserRequestDtos.LoginRequest request =
                    new UserRequestDtos.LoginRequest("testuser", "password123");

            when(userAccountService.login(any())).thenThrow(new RuntimeException("Service unavailable"));

            Response response = userController.login(request, uriInfo);

            assertEquals(Response.Status.INTERNAL_SERVER_ERROR.getStatusCode(), response.getStatus());
        }
    }

    @Nested
    @DisplayName("Get user info endpoint testai")
    class GetUserInfoTests {

        @Test
        @DisplayName("Jei vartotojas egzistuoja, turėtų grąžinti „OK“ su vartotojo informacija")
        void getUserInfo_UserExists_ReturnsOkWithInfo() {
            String username = "testuser";
            UserInfoDto userInfo = mock(UserInfoDto.class);

            when(enhancedSteamDataService.getUserInfo(username)).thenReturn(Optional.of(userInfo));

            Response response = userController.getUserInfo(username, uriInfo);

            assertEquals(Response.Status.OK.getStatusCode(), response.getStatus());
            assertNotNull(response.getEntity());
        }

        @Test
        @DisplayName("Jei vartotojo nėra, turėtų grąžinti NOT_FOUND")
        void getUserInfo_UserNotFound_ReturnsNotFound() {
            String username = "nonexistent";

            when(enhancedSteamDataService.getUserInfo(username)).thenReturn(Optional.empty());

            Response response = userController.getUserInfo(username, uriInfo);

            assertEquals(Response.Status.NOT_FOUND.getStatusCode(), response.getStatus());
        }
    }

    @Nested
    @DisplayName("Link Steam profile endpoint testai")
    class LinkSteamProfileTests {

        @Test
        @DisplayName("Jei „Steam“ profilis susietas sėkmingai, turėtų būti grąžintas „OK“")
        void linkSteamProfile_Success_ReturnsOk() {
            String username = "testuser";
            UserRequestDtos.LinkSteamRequest request =
                    new UserRequestDtos.LinkSteamRequest("12345678901234567");

            doNothing().when(userAccountService).linkSteamProfile(eq(username), any());

            Response response = userController.linkSteamProfile(username, request, uriInfo);

            assertEquals(Response.Status.OK.getStatusCode(), response.getStatus());
            verify(userAccountService).linkSteamProfile(username, request);
        }

        @Test
        @DisplayName("Jei susiejimas nepavyksta, turėtų būti grąžinta klaida „INTERNAL_SERVER_ERROR“")
        void linkSteamProfile_Failure_ReturnsServerError() {
            String username = "testuser";
            UserRequestDtos.LinkSteamRequest request =
                    new UserRequestDtos.LinkSteamRequest("12345678901234567");

            doThrow(new RuntimeException("Steam API error"))
                    .when(userAccountService).linkSteamProfile(eq(username), any());

            Response response = userController.linkSteamProfile(username, request, uriInfo);

            assertEquals(Response.Status.INTERNAL_SERVER_ERROR.getStatusCode(), response.getStatus());
        }
    }

    @Nested
    @DisplayName("Get Steam user endpoint testai")
    class GetSteamUserTests {

        @Test
        @DisplayName("Jei bus rasti „Steam“ vartotojo duomenys, turėtų grąžinti „OK“")
        void getSteamUser_UserExists_ReturnsOk() {
            String steamId = "12345678901234567";
            SteamDtos.SteamUserDto steamUser = mock(SteamDtos.SteamUserDto.class);

            when(enhancedSteamDataService.getSteamUser(steamId)).thenReturn(Optional.of(steamUser));

            Response response = userController.getSteamUser(steamId, uriInfo);

            assertEquals(Response.Status.OK.getStatusCode(), response.getStatus());
        }

        @Test
        @DisplayName("Jei „Steam“ vartotojo nėra, turėtų būti grąžintas NOT_FOUND")
        void getSteamUser_UserNotFound_ReturnsNotFound() {
            String steamId = "12345678901234567";

            when(enhancedSteamDataService.getSteamUser(steamId)).thenReturn(Optional.empty());

            Response response = userController.getSteamUser(steamId, uriInfo);

            assertEquals(Response.Status.NOT_FOUND.getStatusCode(), response.getStatus());
        }
    }

    @Nested
    @DisplayName("Get owned games endpoint testai")
    class GetOwnedGamesTests {

        @Test
        @DisplayName("Turėtų grąžinti „OK“ su žaidimų sąrašu")
        void getOwnedGames_Success_ReturnsOkWithGames() {
            String steamId = "12345678901234567";
            List<OwnedGameDto> games = List.of(mock(OwnedGameDto.class), mock(OwnedGameDto.class));

            when(enhancedSteamDataService.getOwnedGames(steamId)).thenReturn(games);

            Response response = userController.getOwnedGames(steamId, uriInfo);

            assertEquals(Response.Status.OK.getStatusCode(), response.getStatus());
        }

        @Test
        @DisplayName("Jei žaidėjų sąrašas tuščias, turėtų grąžinti „OK“")
        void getOwnedGames_NoGames_ReturnsOkWithEmptyList() {
            String steamId = "12345678901234567";

            when(enhancedSteamDataService.getOwnedGames(steamId)).thenReturn(List.of());

            Response response = userController.getOwnedGames(steamId, uriInfo);

            assertEquals(Response.Status.OK.getStatusCode(), response.getStatus());
        }

        @Test
        @DisplayName("Išimtinio atvejo atveju turėtų grąžinti INTERNAL_SERVER_ERROR")
        void getOwnedGames_Exception_ReturnsServerError() {
            String steamId = "12345678901234567";

            when(enhancedSteamDataService.getOwnedGames(steamId))
                    .thenThrow(new RuntimeException("Steam API unavailable"));

            Response response = userController.getOwnedGames(steamId, uriInfo);

            assertEquals(Response.Status.INTERNAL_SERVER_ERROR.getStatusCode(), response.getStatus());
        }
    }

    @Nested
    @DisplayName("HypermediaResponse testas")
    class HypermediaResponseTests {

        @Test
        @DisplayName("Turėtų teisingai saugoti duomenis ir nuorodas")
        void hypermediaResponse_StoresDataAndLinks() {
            String testData = "test data";
            UserController.HypermediaResponse<String> response =
                    new UserController.HypermediaResponse<>(testData);

            response.addLink("self", "http://localhost/self");
            response.addLink("next", "http://localhost/next");

            assertEquals(testData, response.getData());
            assertEquals(2, response.get_links().size());
            assertEquals("http://localhost/self", response.get_links().get("self"));
            assertEquals("http://localhost/next", response.get_links().get("next"));
        }
    }

    @Nested
    @DisplayName("ApiError testas")
    class ApiErrorTests {

        @Test
        @DisplayName("Turėtų teisingai išsaugoti klaidos pranešimą")
        void apiError_StoresErrorMessage() {
            String errorMessage = "Something went wrong";
            UserController.ApiError apiError = new UserController.ApiError(errorMessage);

            assertEquals(errorMessage, apiError.getError());
        }
    }

    @Nested
    @DisplayName("ApiMessage testai")
    class ApiMessageTests {

        @Test
        @DisplayName("Turėtų teisingai išsaugoti pranešimą")
        void apiMessage_StoresMessage() {
            String message = "Operation successful";
            UserController.ApiMessage apiMessage = new UserController.ApiMessage(message);

            assertEquals(message, apiMessage.getMessage());
        }
    }


}