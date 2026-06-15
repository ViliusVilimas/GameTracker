package lt.viko.eif.GameTracker.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

public class SteamDtos {

    // --- Player Summaries ---
    public record PlayerSummariesRoot(PlayerSummariesResponse response) {}

    // Updated to use the unified SteamUserDto record name instead of PlayerSummary
    public record PlayerSummariesResponse(List<SteamUserDto> players) {}

    // Unified Record: combines Steam API fields with your custom frontend fields
    @JsonIgnoreProperties(ignoreUnknown = true)
    public record SteamUserDto(
            @JsonProperty("steamid") String steamid, // Kept explicitly as String
            @JsonProperty("personaname") String personaname,
            @JsonProperty("avatarfull") String avatarfull,
            @JsonProperty("communityvisibilitystate")int communityvisibilitystate,
            @JsonProperty("lastlogoff") Integer  lastLogoff
    ) {}

    // --- Owned Games ---
    public record OwnedGamesRoot(OwnedGamesResponse response) {}
    public record OwnedGamesResponse(
            @JsonProperty("game_count") Integer gameCount, // FIXED: Changed int to Integer
            List<OwnedGame> games
    ) {}
    public record OwnedGame(
            Integer appid, // FIXED: Changed int to Integer
            String name,
            @JsonProperty("playtime_forever") Integer playtimeForever,
            @JsonProperty("playtime_2weeks") Integer playtime2Weeks,// FIXED: Changed int to Integer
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
            @JsonProperty("playtime_2weeks") int playtime2weeks,
            @JsonProperty("playtime_forever") int playtimeForever,
            @JsonProperty("img_icon_url") String imgIconUrl
    ) {}

    // --- Global Achievement Percentages ---
    public record GlobalAchievementsRoot(GlobalAchievementsResponse achievementpercentages) {}
    public record GlobalAchievementsResponse(List<AchievementPercentage> achievements) {}
    public record AchievementPercentage(
            String name,
            double percent
    ) {}

    public record SteamSpyGameDetailsDto(
            int appid,
            String name,
            String developer,
            String publisher,
            String owners,
            int price,
            int initialprice,
            int discount,
            int ccu,
            @JsonProperty("average_forever") int averageForever,
            @JsonProperty("median_forever") int medianForever,
            Map<String, Integer> tags
    ) {}

    // --- Genre / Top Lists DTO ---
    public record SteamSpyBulkResponse(Map<String, SteamSpySummaryDto> games) {}

    public record SteamSpySummaryDto(
            int appid,
            String name,
            String developer,
            String publisher,
            String owners,
            int price,
            int initialprice,
            int discount,
            int ccu,
            @JsonProperty("average_forever") int averageForever,
            @JsonProperty("median_forever") int medianForever
    ) {}
}