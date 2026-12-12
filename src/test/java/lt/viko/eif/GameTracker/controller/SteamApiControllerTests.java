package lt.viko.eif.GameTracker.controller;

import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.UriBuilder;
import jakarta.ws.rs.core.UriInfo;
import lt.viko.eif.GameTracker.dto.GameAchievementsDto;
import lt.viko.eif.GameTracker.dto.SteamDtos;
import lt.viko.eif.GameTracker.service.SteamApiService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.net.URI;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class SteamApiControllerTests {

    @Mock
    private SteamApiService steamApiService;

    @Mock
    private UriInfo uriInfo;

    @Mock
    private UriBuilder uriBuilder;

    private SteamApiController steamApiController;

    @BeforeEach
    void setUp() {
        steamApiController = new SteamApiController(steamApiService);
    }

    @Nested
    @DisplayName("Player endpoint testai")
    class PlayerTests {
        @Test
        @DisplayName("Jei Steam ID galiojantis ir žaidėjas egzistuoja, turėtų grąžinti „OK“")
        void getPlayerProfile_ValidSteamId_ReturnsOk() {

            String steamId = "76561198000000001";
            SteamDtos.SteamUserDto playerData = mock(SteamDtos.SteamUserDto.class);
            when(steamApiService.getPlayerSummaries(steamId)).thenReturn(Optional.of(playerData));

            when(uriInfo.getAbsolutePathBuilder()).thenReturn(uriBuilder);
            when(uriInfo.getBaseUriBuilder()).thenReturn(uriBuilder);
            when(uriBuilder.path(any(Class.class))).thenReturn(uriBuilder);
            when(uriBuilder.path(anyString())).thenReturn(uriBuilder);
            when(uriBuilder.queryParam(anyString(), any(Object[].class))).thenReturn(uriBuilder);
            when(uriBuilder.build()).thenReturn(URI.create("http://localhost:8080/api/steam/player"));

            Response response = steamApiController.getPlayerProfile(steamId, uriInfo);
            assertEquals(Response.Status.OK.getStatusCode(), response.getStatus());
            SteamApiController.HypermediaResponse<?> body = (SteamApiController.HypermediaResponse<?>) response.getEntity();

            assertEquals(playerData, body.getData());
            assertTrue(body.get_links().containsKey("self"));
            assertTrue(body.get_links().containsKey("ownedGames"));
            assertTrue(body.get_links().containsKey("recentGames"));

            verify(steamApiService).getPlayerSummaries(steamId);
        }

        @Test
        @DisplayName("Jei Steam ID yra null, turėtų grąžinti „BAD_REQUEST“")
        void getPlayerProfile_NullSteamId_ReturnsBadRequest() {

            Response response = steamApiController.getPlayerProfile(null, uriInfo);

            assertEquals(Response.Status.BAD_REQUEST.getStatusCode(), response.getStatus());

            verifyNoInteractions(steamApiService);
        }

        @Test
        @DisplayName("Jei Steam ID tuščias, turėtų grąžinti „BAD_REQUEST“")
        void getPlayerProfile_EmptySteamId_ReturnsBadRequest() {

            Response response = steamApiController.getPlayerProfile("", uriInfo);

            assertEquals(Response.Status.BAD_REQUEST.getStatusCode(), response.getStatus());

            verifyNoInteractions(steamApiService);
        }

        @Test
        @DisplayName("Jei Steam profilis nerastas, turėtų grąžinti „NOT_FOUND“")
        void getPlayerProfile_PlayerNotFound_ReturnsNotFound() {

            String steamId = "76561198000000001";

            when(steamApiService.getPlayerSummaries(steamId))
                    .thenReturn(Optional.empty());

            Response response = steamApiController.getPlayerProfile(steamId, uriInfo);

            assertEquals(Response.Status.NOT_FOUND.getStatusCode(), response.getStatus());

            verify(steamApiService).getPlayerSummaries(steamId);
        }

        @Test
        @DisplayName("Jei įvyksta klaida gaunant Steam profilio duomenis, turėtų grąžinti „INTERNAL_SERVER_ERROR“")
        void getPlayerProfile_ServiceThrowsException_ReturnsServerError() {

            String steamId = "76561198000000001";

            when(steamApiService.getPlayerSummaries(steamId))
                    .thenThrow(new RuntimeException("Steam API unavailable"));

            Response response = steamApiController.getPlayerProfile(steamId, uriInfo);

            assertEquals(Response.Status.INTERNAL_SERVER_ERROR.getStatusCode(), response.getStatus());

            verify(steamApiService).getPlayerSummaries(steamId);
        }
    }

    @Nested
    @DisplayName("Owned-games endpoint tests")
    class OwnedGamesTests {
        @Test
        @DisplayName ("Jei Steam ID yra galiojatis ir žaidimai egzistuoja, turėtų gražinti „OK“")
        void getOwnedGames_Sucess_ReturnsOK(){

            String steamId = "76561198000000001";
            boolean includeAppInfo = true;
            boolean includeFreeGames = true;

            SteamDtos.OwnedGamesRoot gamesData = 
                mock(SteamDtos.OwnedGamesRoot.class);

            when(steamApiService.getOwnedGames(steamId, includeAppInfo, includeFreeGames))
            .thenReturn(Optional.of(gamesData));

            when(uriInfo.getBaseUriBuilder()).thenReturn(uriBuilder);
            when(uriBuilder.path(any(Class.class))).thenReturn(uriBuilder);
            when(uriBuilder.path(anyString())).thenReturn(uriBuilder);
            when(uriBuilder.queryParam(anyString(), any(Object[].class))).thenReturn(uriBuilder);
            when(uriBuilder.build()).thenReturn(URI.create("http://localhost:8080/api/steam/player"));
            when(uriInfo.getRequestUri()).thenReturn(URI.create("http://localhost:8080/api/steam/owned-games?steamId=" + steamId));

            Response response = steamApiController.getOwnedGames(steamId, includeAppInfo, includeFreeGames, uriInfo);
            assertEquals(Response.Status.OK.getStatusCode(), response.getStatus());
            verify(steamApiService).getOwnedGames(steamId, includeAppInfo, includeFreeGames);
        }

        @Test
        @DisplayName("Jei Steam ID null, turėtų grąžinti „BAD_REQUEST“")
        void getOwnedGames_NullSteamId_ReturnsBadRequest(){
            Response response = steamApiController.getOwnedGames(null, false, false, uriInfo);
            assertEquals(Response.Status.BAD_REQUEST.getStatusCode(), response.getStatus());
            verifyNoInteractions(steamApiService);
        }

        @Test
        @DisplayName("Jei Steam ID tuščias, turėtų grąžinti „BAD_REQUEST“")
        void getOwnedGames_EmptySteamId_ReturnsBadRequest(){
            Response response = steamApiController.getOwnedGames("", true, true, uriInfo);
            assertEquals(Response.Status.BAD_REQUEST.getStatusCode(), response.getStatus());
            verifyNoInteractions(steamApiService);
        }

        @Test
        @DisplayName("Jei Steam žaidimų duomenys nerasti, turėtų grąžinti „NOT_FOUND“")
        void getOwnedGames_NoGamesFound_ReturnsNotFound() {
            String steamId = "76561198000000001";
            boolean includeAppInfo = false;
            boolean includeFreeGames = false;
            when(steamApiService.getOwnedGames(steamId, includeAppInfo, includeFreeGames)).thenReturn(Optional.empty());
            Response response = steamApiController.getOwnedGames(steamId, includeAppInfo, includeFreeGames, uriInfo);
            assertEquals(Response.Status.NOT_FOUND.getStatusCode(), response.getStatus());
            verify(steamApiService).getOwnedGames(steamId, includeAppInfo, includeFreeGames);
        }

        @Test
        @DisplayName("Jei įvyksta klaida gaunant žaidimų duomenis, turėtų grąžinti „INTERNAL_SERVER_ERROR“")
        void getOwnedGames_Exception_ReturnsServerError() {
            String steamId = "76561198000000001";
            boolean includeAppInfo = false;
            boolean includeFreeGames = false;
            when(steamApiService.getOwnedGames(steamId, includeAppInfo, includeFreeGames)).thenThrow(new RuntimeException("Steam API unavailable"));
            Response response = steamApiController.getOwnedGames(steamId, includeAppInfo, includeFreeGames, uriInfo);
            assertEquals(Response.Status.INTERNAL_SERVER_ERROR.getStatusCode(), response.getStatus());
            verify(steamApiService).getOwnedGames(steamId, includeAppInfo, includeFreeGames);

        }
    }

    @Nested
    @DisplayName("RecentGames endpoint tests")
    class RecentGamesTests {
        @Test
        @DisplayName("Jei Steam ID galiojantis ir žaidėjas egzistuoja, turėtų grąžinti „OK“")
        void getRecentlyPlayedGames_ValidSteamId_ReturnsOk() {
            String steamId = "76561198000000001";
            Integer count = 5;

            SteamDtos.RecentlyPlayedRoot gamesData = mock(SteamDtos.RecentlyPlayedRoot.class);

            when(steamApiService.getRecentlyPlayedGames(steamId, count)).thenReturn(Optional.of(gamesData));

            when(uriInfo.getBaseUriBuilder()).thenReturn(uriBuilder);
            when(uriBuilder.path(any(Class.class))).thenReturn(uriBuilder);
            when(uriBuilder.path(anyString())).thenReturn(uriBuilder);
            when(uriBuilder.queryParam(anyString(), any(Object[].class))).thenReturn(uriBuilder);
            when(uriBuilder.build()).thenReturn(URI.create("http://localhost:8080/api/steam/player"));
            when(uriInfo.getRequestUri()).thenReturn(URI.create("http://localhost:8080/api/steam/recent-games?steamId=" + steamId));

            Response response = steamApiController.getRecentlyPlayedGames(steamId, count, uriInfo);

            assertEquals(Response.Status.OK.getStatusCode(), response.getStatus());
            verify(steamApiService).getRecentlyPlayedGames(steamId, count);
        }

        @Test
        @DisplayName("Jei Steam ID null, turėtų grąžinti „BAD_REQUEST“")
        void getRecentlyPlayedGames_NullSteamId_ReturnsBadRequest(){
            Response response = steamApiController.getRecentlyPlayedGames(null, 5, uriInfo);
            assertEquals(Response.Status.BAD_REQUEST.getStatusCode(), response.getStatus());
            verifyNoInteractions(steamApiService);
        }

        @Test
        @DisplayName("Jei Steam ID tuščias, turėtų grąžinti „BAD_REQUEST“")
        void getRecentlyPlayedGames_EmptySteamId_ReturnsBadRequest(){
            Response response = steamApiController.getRecentlyPlayedGames("", 5, uriInfo);
            assertEquals(Response.Status.BAD_REQUEST.getStatusCode(), response.getStatus());
            verifyNoInteractions(steamApiService);
        }

        @Test
        @DisplayName("Jei Steam žaidimų duomenys nerasti, turėtų grąžinti „NOT_FOUND“")
        void getRecentlyPlayedGames_NoGamesFound_ReturnsNotFound() {
            String steamId = "76561198000000001";
            Integer count = 5;
            when(steamApiService.getRecentlyPlayedGames(steamId, count)).thenReturn(Optional.empty());
            Response response = steamApiController.getRecentlyPlayedGames(steamId, count, uriInfo);
            assertEquals(Response.Status.NOT_FOUND.getStatusCode(), response.getStatus());
            verify(steamApiService).getRecentlyPlayedGames(steamId, count);
        }

        @Test
        @DisplayName("Jei įvyksta klaida gaunant žaidimų duomenis, turėtų grąžinti „INTERNAL_SERVER_ERROR“")
        void getRecentlyPlayedGames_Exception_ReturnsServerError() {
            String steamId = "76561198000000001";
            Integer count = 2;
            when(steamApiService.getRecentlyPlayedGames(steamId, count)).thenThrow(new RuntimeException("Steam API unavailable"));
            Response response = steamApiController.getRecentlyPlayedGames(steamId, count, uriInfo);
            assertEquals(Response.Status.INTERNAL_SERVER_ERROR.getStatusCode(), response.getStatus());
            verify(steamApiService).getRecentlyPlayedGames(steamId, count);

        }
    }

    @Nested
    @DisplayName("Global achievements endpoint tests")
    class GlobalAchievementsTests {

        @Test
        @DisplayName("Jei App ID galiojantis ir pasiekimų duomenys egzistuoja, turėtų grąžinti „OK“")
        void getGlobalAchievements_ValidAppId_ReturnsOk() {
            String appId = "730";
            SteamDtos.GlobalAchievementsRoot achievementData = mock(SteamDtos.GlobalAchievementsRoot.class);

            when(steamApiService.getGlobalAchievementPercentagesForApp(appId)).thenReturn(Optional.of(achievementData));
            when(uriInfo.getAbsolutePathBuilder()).thenReturn(uriBuilder);
            when(uriInfo.getBaseUriBuilder()).thenReturn(uriBuilder);
            when(uriBuilder.queryParam(anyString(), any(Object[].class))).thenReturn(uriBuilder);
            when(uriBuilder.path(any(Class.class))).thenReturn(uriBuilder);
            when(uriBuilder.path(anyString())).thenReturn(uriBuilder);
            when(uriBuilder.build()).thenReturn(URI.create("http://localhost:8080/api/steam/global-achievements?appId=730"));

            Response response = steamApiController.getGlobalAchievements(appId, uriInfo);
            assertEquals(Response.Status.OK.getStatusCode(), response.getStatus());
            verify(steamApiService).getGlobalAchievementPercentagesForApp(appId);
        }
    }

    @Nested
    @DisplayName("User achievements endpoint tests")
    class UserAchievementsTests {

        @Test
        @DisplayName("Jei App ID ir Steam ID galiojantys, turėtų grąžinti „OK“")
        void getUserAchievements_ValidParameters_ReturnsOk() {
            String appId = "730";
            String steamId = "76561198000000001";
            String language = "english";

            GameAchievementsDto achievementData = mock(GameAchievementsDto.class);
            when(steamApiService.getUserAchievements(appId, steamId, language)).thenReturn(Optional.of(achievementData));
            when(uriInfo.getRequestUri()).thenReturn(URI.create("http://localhost:8080/api/steam/user-achievements?appId=730&steamId=" + steamId));
            when(uriInfo.getBaseUriBuilder()).thenReturn(uriBuilder);
            when(uriBuilder.path(any(Class.class))).thenReturn(uriBuilder);
            when(uriBuilder.path(anyString())).thenReturn(uriBuilder);
            when(uriBuilder.queryParam(anyString(), any(Object[].class))).thenReturn(uriBuilder);
            when(uriBuilder.build()).thenReturn(URI.create("http://localhost:8080/api/steam/global-achievements?appId=730"));

            Response response = steamApiController.getUserAchievements(appId, steamId, language, uriInfo);
            assertEquals(Response.Status.OK.getStatusCode(), response.getStatus());
            verify(steamApiService).getUserAchievements(appId, steamId, language);
        }
    }
}
