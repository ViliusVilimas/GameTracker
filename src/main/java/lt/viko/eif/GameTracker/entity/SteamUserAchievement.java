package lt.viko.eif.GameTracker.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import org.hibernate.annotations.ColumnDefault;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;

import java.time.Instant;

@Entity
@Table(name = "steam_user_achievements")
public class SteamUserAchievement {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "User_achievement_ID", nullable = false)
    private Integer id;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @OnDelete(action = OnDeleteAction.CASCADE)
    @JoinColumn(name = "Achievement_ID", nullable = false)
    private Achievement achievement;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @OnDelete(action = OnDeleteAction.CASCADE)
    @JoinColumn(name = "Game_ID", nullable = false)
    private Game game;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @OnDelete(action = OnDeleteAction.CASCADE)
    @JoinColumn(name = "Steam_user_ID", nullable = false)
    private SteamUser steamUser;

    @Column(name = "Achieved_day")
    private Instant achievedDay;

    @NotNull
    @ColumnDefault("0")
    @Column(name = "Is_unlocked", nullable = false)
    private Boolean isUnlocked;

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public Achievement getAchievement() {
        return achievement;
    }

    public void setAchievement(Achievement achievement) {
        this.achievement = achievement;
    }

    public Game getGame() {
        return game;
    }

    public void setGame(Game game) {
        this.game = game;
    }

    public SteamUser getSteamUser() {
        return steamUser;
    }

    public void setSteamUser(SteamUser steamUser) {
        this.steamUser = steamUser;
    }

    public Instant getAchievedDay() {
        return achievedDay;
    }

    public void setAchievedDay(Instant achievedDay) {
        this.achievedDay = achievedDay;
    }

    public Boolean getIsUnlocked() {
        return isUnlocked;
    }

    public void setIsUnlocked(Boolean isUnlocked) {
        this.isUnlocked = isUnlocked;
    }

}