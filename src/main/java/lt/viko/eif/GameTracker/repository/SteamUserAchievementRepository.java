package lt.viko.eif.GameTracker.repository;

import lt.viko.eif.GameTracker.entity.Game;
import lt.viko.eif.GameTracker.entity.SteamUser;
import lt.viko.eif.GameTracker.entity.SteamUserAchievement;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SteamUserAchievementRepository extends JpaRepository<SteamUserAchievement, Integer> {
    List<SteamUserAchievement> findBySteamUserAndGame(SteamUser steamUser, Game game);
}