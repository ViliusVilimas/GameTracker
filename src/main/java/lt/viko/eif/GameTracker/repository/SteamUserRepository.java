package lt.viko.eif.GameTracker.repository;

import lt.viko.eif.GameTracker.entity.SteamUser;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface SteamUserRepository extends JpaRepository<SteamUser, Integer> {
}
