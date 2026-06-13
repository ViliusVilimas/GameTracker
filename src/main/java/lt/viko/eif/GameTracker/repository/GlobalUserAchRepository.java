package lt.viko.eif.GameTracker.repository;

import lt.viko.eif.GameTracker.entity.Game;
import lt.viko.eif.GameTracker.entity.GlobalUserAch;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface GlobalUserAchRepository extends JpaRepository<GlobalUserAch, Integer> {
    List<GlobalUserAch> findByGame(Game game);
}
