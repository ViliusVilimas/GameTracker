package lt.viko.eif.GameTracker.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;

import java.time.LocalDate;

@Entity
@Table(name = "friends")
public class Friend {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "Friend_list_ID", nullable = false)
    private Integer id;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @OnDelete(action = OnDeleteAction.CASCADE)
    @JoinColumn(name = "Steam_user_A_ID", nullable = false)
    private SteamUser steamUserA;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @OnDelete(action = OnDeleteAction.CASCADE)
    @JoinColumn(name = "Steam_user_B_ID", nullable = false)
    private SteamUser steamUserB;

    @Size(max = 50)
    @NotNull
    @Column(name = "Relationship", nullable = false, length = 50)
    private String relationship;

    @NotNull
    @Column(name = "Friend_since", nullable = false)
    private LocalDate friendSince;

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public SteamUser getSteamUserA() {
        return steamUserA;
    }

    public void setSteamUserA(SteamUser steamUserA) {
        this.steamUserA = steamUserA;
    }

    public SteamUser getSteamUserB() {
        return steamUserB;
    }

    public void setSteamUserB(SteamUser steamUserB) {
        this.steamUserB = steamUserB;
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