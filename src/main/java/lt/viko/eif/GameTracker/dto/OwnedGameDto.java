package lt.viko.eif.GameTracker.dto;

import java.util.List;

/**
 * DTO for Owned Game information sent to front-end
 * Contains: game's name, description, image icon, logo and the steam user's achievements
 */
public class OwnedGameDto {
    private String gameName;
    private String gameDescription;
    private String imgIconUrl;
    private String imgLogoUrl;
    private Integer playtime2weeks;
    private Integer playtimeForever;
    private List<UserAchievementDto> userAchievements;

    public OwnedGameDto() {}

    public String getGameName() {
        return gameName;
    }

    public void setGameName(String gameName) {
        this.gameName = gameName;
    }

    public String getGameDescription() {
        return gameDescription;
    }

    public void setGameDescription(String gameDescription) {
        this.gameDescription = gameDescription;
    }

    public String getImgIconUrl() {
        return imgIconUrl;
    }

    public void setImgIconUrl(String imgIconUrl) {
        this.imgIconUrl = imgIconUrl;
    }

    public String getImgLogoUrl() {
        return imgLogoUrl;
    }

    public void setImgLogoUrl(String imgLogoUrl) {
        this.imgLogoUrl = imgLogoUrl;
    }

    public Integer getPlaytime2weeks() {
        return playtime2weeks;
    }

    public void setPlaytime2weeks(Integer playtime2weeks) {
        this.playtime2weeks = playtime2weeks;
    }

    public Integer getPlaytimeForever() {
        return playtimeForever;
    }

    public void setPlaytimeForever(Integer playtimeForever) {
        this.playtimeForever = playtimeForever;
    }

    public List<UserAchievementDto> getUserAchievements() {
        return userAchievements;
    }

    public void setUserAchievements(List<UserAchievementDto> userAchievements) {
        this.userAchievements = userAchievements;
    }
}
