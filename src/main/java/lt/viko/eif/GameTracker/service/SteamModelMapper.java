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
 * This class isolates conversion semantics from transactional orchestration routines.
 */
@Component
public class SteamModelMapper {

    /**
     * Transforms a persistent user domain entity into a lightweight user representation structure.
     * Maps essential identity tracking attributes including avatar configurations and logoff timestamps.
     *
     * @param user the source database domain entity containing persistent user profile information
     * @return a mapped {@link lt.viko.eif.GameTracker.dto.SteamDtos.SteamUserDto} snapshot projection
     */
    public SteamDtos.SteamUserDto convertToSteamUserDto(SteamUser user) {
        return new SteamDtos.SteamUserDto(
                String.valueOf(user.getId()),
                user.getUsername(),
                user.getAvatarUrl(),
                user.getCommunityVisibilityState(),
                user.getLastLogoff()
        );
    }

    /**
     * Transforms a directional relational account link entity into a decoupled representation.
     * Extracts target profile identity values along with relationship duration states.
     *
     * @param friend the raw user relationship link entity record
     * @return a flattened {@link FriendDto} detailing relationship states
     */
    public FriendDto convertToFriendDto(Friend friend) {
        FriendDto dto = new FriendDto();
        dto.setFriendSteamUserId(String.valueOf(friend.getSteamUserB().getId()));
        dto.setRelationship(friend.getRelationship());
        dto.setFriendSince(friend.getFriendSince());
        return dto;
    }

    /**
     * Converts a baseline game item configuration record into a hydrated visualization DTO.
     * This operation dynamically reads and compiles related global achievement percentages using the provided repository abstraction.
     *
     * @param game                    the root cataloged system entity profile containing primary technical variables
     * @param globalUserAchRepository the repository dependency utilized to execute historical metrics calculations
     * @return a heavily populated {@link GameDto} tracking baseline profiles and global completion ratios
     */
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

    /**
     * Transforms an explicit intersection record linking users to software records into an unmanaged DTO.
     * Extracts underlying catalog details while preserving active session runtime trackers.
     *
     * @param ownedGame the localized ownership bridging domain link entity
     * @return a flattened {@link OwnedGameDto} displaying runtime behaviors and application context details
     */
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