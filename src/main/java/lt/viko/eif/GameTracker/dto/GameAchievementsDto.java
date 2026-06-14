package lt.viko.eif.GameTracker.dto;

import java.util.List;

public class GameAchievementsDto {
    private String appId;
    private String gameName;
    private List<UserAchievementDto> achievements;
    private int totalAchievements;
    private int completedAchievements;

    public GameAchievementsDto() {
    }

    public GameAchievementsDto(String appId, String gameName, List<UserAchievementDto> achievements, int totalAchievements, int completedAchievements) {
        this.appId = appId;
        this.gameName = gameName;
        this.achievements = achievements;
        this.totalAchievements = totalAchievements;
        this.completedAchievements = completedAchievements;
    }

    public String getAppId() {
        return appId;
    }

    public void setAppId(String appId) {
        this.appId = appId;
    }

    public String getGameName() {
        return gameName;
    }

    public void setGameName(String gameName) {
        this.gameName = gameName;
    }

    public List<UserAchievementDto> getAchievements() {
        return achievements;
    }

    public void setAchievements(List<UserAchievementDto> achievements) {
        this.achievements = achievements;
    }

    public int getTotalAchievements() {
        return totalAchievements;
    }

    public void setTotalAchievements(int totalAchievements) {
        this.totalAchievements = totalAchievements;
    }

    public int getCompletedAchievements() {
        return completedAchievements;
    }

    public void setCompletedAchievements(int completedAchievements) {
        this.completedAchievements = completedAchievements;
    }
}
