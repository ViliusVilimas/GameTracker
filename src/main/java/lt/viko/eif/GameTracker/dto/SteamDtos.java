package lt.viko.eif.GameTracker.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;
import java.util.Map;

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
    public record AppNewsRoot(AppNewsResponse appnews) {}
    public record AppNewsResponse(
            int appid,
            @JsonProperty("newsitems") List<NewsItem> newsitems
    ) {}
    public record NewsItem(
            String gid,
            String title,
            String url,
            String author,
            String contents,
            long date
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
            int price,     // Stored in cents (e.g., 999 = $9.99)
            int initialprice,
            int discount,
            int ccu,       // Peak concurrent players yesterday
            @JsonProperty("average_forever") int averageForever, // Total average playtime in minutes
            @JsonProperty("median_forever") int medianForever,   // Total median playtime in minutes
            Map<String, Integer> tags // User tags (e.g., "Action": 1542, "Indie": 842)
    ) {}

    // --- 2. Genre / Top Lists DTO ---
    // SteamSpy's bulk endpoints return a dictionary/map where the key is the App ID string
    // e.g., {"730": { "appid": 730, "name": "CS2", ... }}
    public record SteamSpyBulkResponse(Map<String, SteamSpySummaryDto> games) {}

    public record SteamSpySummaryDto(
            int appid,
            String name,
            String developer,
            String publisher,
            String owners,
            int price,
            int ccu
    ) {}
}