package lt.viko.eif.GameTracker.repository;

import lt.viko.eif.GameTracker.entity.Game;
import lt.viko.eif.GameTracker.entity.GameCategory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface GameCategoryRepository extends JpaRepository<GameCategory, Integer> {
    List<GameCategory> findByGame(Game game);
}
