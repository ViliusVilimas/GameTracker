package lt.viko.eif.GameTracker.service;

import lt.viko.eif.GameTracker.dto.*;
import lt.viko.eif.GameTracker.entity.*;
import lt.viko.eif.GameTracker.repository.GlobalUserAchRepository;
import org.springframework.stereotype.Component;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Component responsible exclusively for transforming internal domain models into data transfer objects (DTOs).
 * This class isolates conversion semantics from transactional orchestration routines, fulfilling SRP.
 *
 * @author GameTracker Team
 * @version 2.2
 */
@Component
public class SteamModelMapper {

    public SteamDtos.SteamUserDto convertToSteamUserDto(SteamUser user) {
        return new SteamDtos.SteamUserDto(
                String.valueOf(user.getId()),
                user.getUsername(),
                user.getAvatarUrl(),
                user.getCommunityVisibilityState(),
                user.getLastLogoff()
        );
    }

    public FriendDto convertToFriendDto(Friend friend) {
        FriendDto dto = new FriendDto();
        dto.setFriendSteamUserId(String.valueOf(friend.getSteamUserB().getId()));
        dto.setRelationship(friend.getRelationship());
        dto.setFriendSince(friend.getFriendSince());
        return dto;
    }

    public GameDto convertToGameDto(Game game, GlobalUserAchRepository globalUserAchRepository) {
        GameDto dto = new GameDto();
        dto.setId(game.getId());
        dto.setTitle(game.getTitle());
        dto.setDescription(game.getDescription());
        dto.setDeveloper(game.getDeveloper());
        dto.setPublisher(game.getPublisher());
        dto.setImgIconUrl(game.getImgIconUrl());
        dto.setImgLogoUrl(game.getImgLogoUrl());
        dto.setPrice(game.getPrice());
        dto.setInitialPrice(game.getInitialPrice());
        dto.setDiscount(game.getDiscount());
        dto.setOwners(game.getOwners());
        dto.setPositiveReviews(game.getPositiveReviews());
        dto.setNegativeReviews(game.getNegativeReviews());
        dto.setTags(game.getTags());

        List<GlobalUserAch> globalAchs = globalUserAchRepository.findByGame(game);
        List<GlobalAchievementDto> globalAchDtos = globalAchs.stream()
                .map(ga -> new GlobalAchievementDto(
                        ga.getAchievement().getTitle(),
                        ga.getAchievement().getDescription(),
                        ga.getPercent()
                ))
                .collect(Collectors.toList());
        dto.setGlobalAchievements(globalAchDtos);
        dto.setCategories(new ArrayList<>());
        return dto;
    }

    public OwnedGameDto convertToOwnedGameDto(OwnedGame ownedGame) {
        OwnedGameDto dto = new OwnedGameDto();
        Game game = ownedGame.getGame();
        dto.setGameName(game.getTitle());
        dto.setGameDescription(game.getDescription());
        dto.setImgIconUrl(game.getImgIconUrl());
        dto.setImgLogoUrl(game.getImgLogoUrl());
        dto.setPlaytime2weeks(ownedGame.getPlaytime2weeks());
        dto.setPlaytimeForever(ownedGame.getPlaytimeForever());
        return dto;
    }
}