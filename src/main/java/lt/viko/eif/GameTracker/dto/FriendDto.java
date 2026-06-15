package lt.viko.eif.GameTracker.dto;

import java.time.LocalDate;

/**
 * DTO for Friend information sent to front-end
 */
public class FriendDto {
    private String friendSteamUserId;
    private String friendUsername;
    private String friendAvatarUrl;
    private String relationship;
    private LocalDate friendSince;

    public FriendDto() {}

    public FriendDto(String friendSteamUserId, String friendUsername, String friendAvatarUrl,
                     String relationship, LocalDate friendSince) {
        this.friendSteamUserId = friendSteamUserId;
        this.friendUsername = friendUsername;
        this.friendAvatarUrl = friendAvatarUrl;
        this.relationship = relationship;
        this.friendSince = friendSince;
    }

    public String getFriendSteamUserId() {
        return friendSteamUserId;
    }

    public void setFriendSteamUserId(String friendSteamUserId) {
        this.friendSteamUserId = friendSteamUserId;
    }

    public String getFriendUsername() {
        return friendUsername;
    }

    public void setFriendUsername(String friendUsername) {
        this.friendUsername = friendUsername;
    }

    public String getFriendAvatarUrl() {
        return friendAvatarUrl;
    }

    public void setFriendAvatarUrl(String friendAvatarUrl) {
        this.friendAvatarUrl = friendAvatarUrl;
    }

    public String getRelationship() {
        return relationship;
    }

    public void setRelationship(String relationship) {
        this.relationship = relationship;
    }

    public LocalDate getFriendSince() {
        return friendSince;
    }

    public void setFriendSince(LocalDate friendSince) {
        this.friendSince = friendSince;
    }
}
