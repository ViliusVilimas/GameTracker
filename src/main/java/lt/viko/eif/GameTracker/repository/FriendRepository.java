package lt.viko.eif.GameTracker.repository;

import lt.viko.eif.GameTracker.entity.Friend;
import lt.viko.eif.GameTracker.entity.SteamUser;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface FriendRepository extends JpaRepository<Friend, Integer> {
    List<Friend> findBySteamUserA(SteamUser steamUser);
}
