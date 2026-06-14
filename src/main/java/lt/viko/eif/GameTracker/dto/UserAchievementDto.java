package lt.viko.eif.GameTracker.dto;

/**
 * DTO for User's achievement in a game
 */
public class UserAchievementDto {
    private String achievementName;
    private String achievementDescription;
    private int achieved;
    private String unlockDate;

    public UserAchievementDto() {}

    public UserAchievementDto(String achievementName, String achievementDescription, int achieved, String unlockDate) {
        this.achievementName = achievementName;
        this.achievementDescription = achievementDescription;
        this.achieved = achieved;
        this.unlockDate = unlockDate;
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

    public int getAchieved() {
        return achieved;
    }

    public void setAchieved(int achieved) {
        this.achieved = achieved;
    }

    public String getUnlockDate() {
        return unlockDate;
    }

    public void setUnlockDate(String unlockDate) {
        this.unlockDate = unlockDate;
    }
}
