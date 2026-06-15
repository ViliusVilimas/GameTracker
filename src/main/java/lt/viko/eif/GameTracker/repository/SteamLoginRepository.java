package lt.viko.eif.GameTracker.repository;

import jakarta.transaction.Transactional;
import lt.viko.eif.GameTracker.entity.SteamLogin;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface SteamLoginRepository extends JpaRepository<SteamLogin, Integer> {

    Optional<SteamLogin> findByName(String name);

    @Modifying
    @Transactional
    @Query("DELETE FROM SteamLogin s WHERE s.name LIKE CONCAT(:prefix, '%')")
    void deleteByNameStartingWith(@Param("prefix") String prefix);
}