package lt.viko.eif.GameTracker.repository;

import lt.viko.eif.GameTracker.entity.OwnedGame;
import lt.viko.eif.GameTracker.entity.SteamUser;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface OwnedGameRepository extends JpaRepository<OwnedGame, Integer> {
    List<OwnedGame> findBySteamUser(SteamUser steamUser);
}
