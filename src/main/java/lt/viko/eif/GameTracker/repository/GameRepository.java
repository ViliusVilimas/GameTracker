package lt.viko.eif.GameTracker.repository;

import lt.viko.eif.GameTracker.entity.Game;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface GameRepository extends JpaRepository<Game, Integer> {
}
