package lt.viko.eif.GameTracker.repository;

import lt.viko.eif.GameTracker.entity.SteamLogin;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface SteamLoginRepository extends JpaRepository<SteamLogin, Integer> {
    Optional<SteamLogin> findByName(String name);
}
