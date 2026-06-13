package lt.viko.eif.GameTracker.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.hibernate.annotations.ColumnDefault;

import java.time.LocalDate;

@Entity
@Table(name = "steam_user")
public class SteamUser {
    @Id
    @Column(name = "Steam_user_ID", nullable = false)
    private Integer id;

    @Size(max = 100)
    @NotNull
    @Column(name = "Username", nullable = false, length = 100)
    private String username;

    @Size(max = 50)
    @Column(name = "Country", length = 50)
    private String country;

    @Column(name = "Date_joined")
    private LocalDate dateJoined;

    @Size(max = 50)
    @Column(name = "Last_login", length = 50)
    private String lastLogin;

    @Size(max = 255)
    @Column(name = "Bio")
    private String bio;

    @Size(max = 255)
    @NotNull
    @Column(name = "Avatar_URL", nullable = false)
    private String avatarUrl;

    @ColumnDefault("1")
    @Column(name = "Community_visibility_state")
    private Integer communityVisibilityState;

    @Column(name = "Last_logoff")
    private Integer lastLogoff;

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

    public String getBio() {
        return bio;
    }

    public void setBio(String bio) {
        this.bio = bio;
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