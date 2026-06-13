package lt.viko.eif.GameTracker.dto;

/**
 * DTO for User's achievement in a game
 */
public class UserAchievementDto {
    private String achievementName;
    private String achievementDescription;
    private boolean achieved;

    public UserAchievementDto() {}

    public UserAchievementDto(String achievementName, String achievementDescription, boolean achieved) {
        this.achievementName = achievementName;
        this.achievementDescription = achievementDescription;
        this.achieved = achieved;
    }

    public String getAchievementName() {
        return achievementName;
    }

    public void setAchievementName(String achievementName) {
        this.achievementName = achievementName;
    }

    public String getAchievementDescription() {
        return achievementDescription;
    }

    public void setAchievementDescription(String achievementDescription) {
        this.achievementDescription = achievementDescription;
    }

    public boolean isAchieved() {
        return achieved;
    }

    public void setAchieved(boolean achieved) {
        this.achieved = achieved;
    }
}
