package lt.viko.eif.GameTracker.dto;

import java.time.LocalDate;

/**
 * DTO for Steam User information sent to front-end
 * Contains: username, country, date joined, last_login, avatar_url, community visibility state, last log off
 */
public class SteamUserDto {
    private Integer id;
    private String username;
    private String country;
    private LocalDate dateJoined;
    private String lastLogin;
    private String avatarUrl;
    private Integer communityVisibilityState;
    private Integer lastLogoff;

    public SteamUserDto() {}

    public SteamUserDto(Integer id, String username, String country, LocalDate dateJoined, 
                        String lastLogin, String avatarUrl, Integer communityVisibilityState, 
                        Integer lastLogoff) {
        this.id = id;
        this.username = username;
        this.country = country;
        this.dateJoined = dateJoined;
        this.lastLogin = lastLogin;
        this.avatarUrl = avatarUrl;
        this.communityVisibilityState = communityVisibilityState;
        this.lastLogoff = lastLogoff;
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getCountry() {
        return country;
    }

    public void setCountry(String country) {
        this.country = country;
    }

    public LocalDate getDateJoined() {
        return dateJoined;
    }

    public void setDateJoined(LocalDate dateJoined) {
        this.dateJoined = dateJoined;
    }

    public String getLastLogin() {
        return lastLogin;
    }

    public void setLastLogin(String lastLogin) {
        this.lastLogin = lastLogin;
    }

    public String getAvatarUrl() {
        return avatarUrl;
    }

    public void setAvatarUrl(String avatarUrl) {
        this.avatarUrl = avatarUrl;
    }

    public Integer getCommunityVisibilityState() {
        return communityVisibilityState;
    }

    public void setCommunityVisibilityState(Integer communityVisibilityState) {
        this.communityVisibilityState = communityVisibilityState;
    }

    public Integer getLastLogoff() {
        return lastLogoff;
    }

    public void setLastLogoff(Integer lastLogoff) {
        this.lastLogoff = lastLogoff;
    }
}
