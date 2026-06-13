package lt.viko.eif.GameTracker.dto;

/**
 * DTO for Global Achievement statistics
 */
public class GlobalAchievementDto {
    private String achievementName;
    private String achievementDescription;
    private Float unlockPercentage;

    public GlobalAchievementDto() {}

    public GlobalAchievementDto(String achievementName, String achievementDescription, Float unlockPercentage) {
        this.achievementName = achievementName;
        this.achievementDescription = achievementDescription;
        this.unlockPercentage = unlockPercentage;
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

    public Float getUnlockPercentage() {
        return unlockPercentage;
    }

    public void setUnlockPercentage(Float unlockPercentage) {
        this.unlockPercentage = unlockPercentage;
    }
}
