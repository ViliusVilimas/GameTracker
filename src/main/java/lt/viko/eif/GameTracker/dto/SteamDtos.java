package lt.viko.eif.GameTracker.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;

public class SteamDtos {

    // --- Player Summaries ---
    public record PlayerSummariesRoot(PlayerSummariesResponse response) {}
    public record PlayerSummariesResponse(List<PlayerSummary> players) {}
    public record PlayerSummary(
            String steamid,
            String personaname,
            String profileurl,
            String avatar,
            String avatarmedium,
            String avatarfull,
            int personastate,
            int communityvisibilitystate
    ) {}

    // --- Owned Games ---
    public record OwnedGamesRoot(OwnedGamesResponse response) {}
    public record OwnedGamesResponse(
            @JsonProperty("game_count") int gameCount,
            List<OwnedGame> games
    ) {}
    public record OwnedGame(
            int appid,
            String name,
            @JsonProperty("playtime_forever") int playtimeForever,
            @JsonProperty("img_icon_url") String imgIconUrl
    ) {}

    // --- Recently Played Games ---
    public record RecentlyPlayedRoot(RecentlyPlayedResponse response) {}
    public record RecentlyPlayedResponse(
            @JsonProperty("total_count") int totalCount,
            List<RecentlyPlayedGame> games
    ) {}
    public record RecentlyPlayedGame(
            int appid,
            String name,
            @JsonProperty("playtime_2weeks") int playtime2Weeks,
            @JsonProperty("playtime_forever") int playtimeForever
    ) {}
}