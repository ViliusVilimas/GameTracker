package lt.viko.eif.GameTracker.repository;

import lt.viko.eif.GameTracker.entity.PopularGame;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface PopularGameRepository extends JpaRepository<PopularGame, Integer> {
    List<PopularGame> findByFetchDate(LocalDate fetchDate);
    void deleteByFetchDate(LocalDate fetchDate);
}
