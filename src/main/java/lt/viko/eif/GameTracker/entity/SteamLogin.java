package lt.viko.eif.GameTracker.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;

@Entity
@Table(name = "steam_login")
public class SteamLogin {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "Login_ID", nullable = false)
    private Integer id;

    @Size(max = 50)
    @NotNull
    @Column(name = "Name", nullable = false, length = 50)
    private String name;

    @Size(max = 255)
    @NotNull
    @Column(name = "Hasked_password", nullable = false)
    private String haskedPassword;

    @ManyToOne(fetch = FetchType.LAZY)
    @OnDelete(action = OnDeleteAction.SET_NULL)
    @JoinColumn(name = "Steam_user_ID")
    private SteamUser steamUser;

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getHaskedPassword() {
        return haskedPassword;
    }

    public void setHaskedPassword(String haskedPassword) {
        this.haskedPassword = haskedPassword;
    }

    public SteamUser getSteamUser() {
        return steamUser;
    }

    public void setSteamUser(SteamUser steamUser) {
        this.steamUser = steamUser;
    }

}