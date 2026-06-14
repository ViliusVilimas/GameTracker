package lt.viko.eif.GameTracker.service;

import lt.viko.eif.GameTracker.dto.*;
import lt.viko.eif.GameTracker.entity.*;
import lt.viko.eif.GameTracker.repository.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class EnhancedSteamDataService {

    private static final Logger log = LoggerFactory.getLogger(EnhancedSteamDataService.class);

    private final SteamApiService steamApiService;
    private final SteamSpyApiService steamSpyApiService;
    private final DataPersistenceService dataPersistenceService;
    private final SteamUserRepository steamUserRepository;
    private final GameRepository gameRepository;
    private final OwnedGameRepository ownedGameRepository;
    private final FriendRepository friendRepository;
    private final GlobalUserAchRepository globalUserAchRepository;
    private final SteamLoginRepository steamLoginRepository;

    public EnhancedSteamDataService(SteamApiService steamApiService,
                                    SteamSpyApiService steamSpyApiService,
                                    DataPersistenceService dataPersistenceService,
                                    SteamUserRepository steamUserRepository,
                                    GameRepository gameRepository,
                                    OwnedGameRepository ownedGameRepository,
                                    FriendRepository friendRepository,
                                    GlobalUserAchRepository globalUserAchRepository,
                                    SteamLoginRepository steamLoginRepository) {
        this.steamApiService = steamApiService;
        this.steamSpyApiService = steamSpyApiService;
        this.dataPersistenceService = dataPersistenceService;
        this.steamUserRepository = steamUserRepository;
        this.gameRepository = gameRepository;
        this.ownedGameRepository = ownedGameRepository;
        this.friendRepository = friendRepository;
        this.globalUserAchRepository = globalUserAchRepository;
        this.steamLoginRepository = steamLoginRepository;
    }

    /**
     * Get user information - checks database first, then fetches from API if not found
     */
    @Transactional
    public Optional<UserInfoDto> getUserInfo(String username) {
        try {
            Optional<SteamLogin> loginOpt = steamLoginRepository.findByName(username);
            if (loginOpt.isEmpty() || loginOpt.get().getSteamUser() == null) {
                log.warn("User not found or steam profile not linked: {}", username);
                return Optional.empty();
            }

            SteamUser steamUser = loginOpt.get().getSteamUser();

            // Convert using our record mapper
            SteamDtos.SteamUserDto steamUserDto = convertToSteamUserDto(steamUser);

            List<Friend> friends = friendRepository.findBySteamUserA(steamUser);
            List<FriendDto> friendDtos = friends.stream()
                    .map(this::convertToFriendDto)
                    .collect(Collectors.toList());

            // UserInfoDto must accept SteamDtos.SteamUserDto in its constructor
            UserInfoDto userInfo = new UserInfoDto(username, steamUserDto, friendDtos);
            return Optional.of(userInfo);

        } catch (Exception e) {
            log.error("Error getting user info for: {}", username, e);
            return Optional.empty();
        }
    }

    /**
     * Get steam user data - checks database first, then fetches from API if not found
     */
    @Transactional
    public Optional<SteamDtos.SteamUserDto> getSteamUser(String steamId64) {
        try {
            Long steamId = Long.parseLong(steamId64);

            Optional<SteamUser> steamUserOpt = steamUserRepository.findById(steamId);

            if (steamUserOpt.isPresent()) {
                log.info("Steam user found in database: {}", steamId);
                return Optional.of(convertToSteamUserDto(steamUserOpt.get()));
            }

            log.info("Steam user not in database, fetching from API: {}", steamId64);

            // 1. Correctly expect Optional<SteamUserDto> from the service
            Optional<SteamDtos.SteamUserDto> apiDataOpt = steamApiService.getPlayerSummaries(steamId64);

            if (apiDataOpt.isPresent()) {
                // 2. Extract the SteamUserDto directly
                SteamDtos.SteamUserDto playerData = apiDataOpt.get();

                // 3. Persist into DB entity
                SteamUser savedUser = dataPersistenceService.saveSteamUser(playerData);

                return Optional.of(convertToSteamUserDto(savedUser));
            }

            return Optional.empty();

        } catch (Exception e) {
            log.error("Error getting steam user: {}", steamId64, e);
            return Optional.empty();
        }
    }

    /**
     * Get game data - checks database first, then fetches from API if not found
     */
    @Transactional
    public Optional<GameDto> getGame(Integer appId) {
        try {
            Optional<Game> gameOpt = gameRepository.findById(appId);
            if (gameOpt.isPresent()) {
                log.info("Game found in database: {}", appId);
                return Optional.of(convertToGameDto(gameOpt.get()));
            }

            log.info("Game not in database, fetching from SteamSpy API: {}", appId);
            Optional<SteamDtos.SteamSpyGameDetailsDto> apiData = steamSpyApiService.getGameDetails(appId);

            if (apiData.isPresent()) {
                Game savedGame = dataPersistenceService.saveGame(appId, apiData.get());

                Optional<SteamDtos.GlobalAchievementsRoot> achData =
                        steamApiService.getGlobalAchievementPercentagesForApp(String.valueOf(appId));

                if (achData.isPresent() &&
                        achData.get().achievementpercentages() != null &&
                        achData.get().achievementpercentages().achievements() != null) {
                    dataPersistenceService.saveGlobalAchievements(
                            appId,
                            achData.get().achievementpercentages().achievements()
                    );
                }

                return Optional.of(convertToGameDto(savedGame));
            }

            return Optional.empty();

        } catch (Exception e) {
            log.error("Error getting game: {}", appId, e);
            return Optional.empty();
        }
    }

    /**
     * Get owned games for a steam user
     */
    @Transactional
    public List<OwnedGameDto> getOwnedGames(String steamId64) {
        try {
            Long steamId = Long.parseLong(steamId64);

            if (!dataPersistenceService.steamUserExists(steamId)) {
                getSteamUser(steamId64);
            }

            Optional<SteamUser> steamUserOpt = steamUserRepository.findById(steamId);
            if (steamUserOpt.isEmpty()) {
                return new ArrayList<>();
            }

            SteamUser steamUser = steamUserOpt.get();
            List<OwnedGame> ownedGames = ownedGameRepository.findBySteamUser(steamUser);

            if (ownedGames.isEmpty()) {
                log.info("No owned games in database, fetching from API for steam user: {}", steamId64);
                Optional<SteamDtos.OwnedGamesRoot> apiData =
                        steamApiService.getOwnedGames(steamId64, true, false);

                if (apiData.isPresent() &&
                        apiData.get().response() != null &&
                        apiData.get().response().games() != null) {
                    dataPersistenceService.saveOwnedGames(
                            steamUser,
                            apiData.get().response().games()
                    );
                    ownedGames = ownedGameRepository.findBySteamUser(steamUser);
                }
            }

            return ownedGames.stream()
                    .map(this::convertToOwnedGameDto)
                    .collect(Collectors.toList());

        } catch (Exception e) {
            log.error("Error getting owned games for: {}", steamId64, e);
            return new ArrayList<>();
        }
    }

    // ===== DTO Conversion Methods =====

    private SteamDtos.SteamUserDto convertToSteamUserDto(SteamUser user) {
        // String steamid
        String steamIdStr = String.valueOf(user.getId());

        return new SteamDtos.SteamUserDto(
                steamIdStr,                            // steamid
                user.getUsername(),                    // personaname
                null,                                  // profileurl
                user.getAvatarUrl(),                   // avatar
                null,                                  // avatarmedium
                user.getAvatarUrl(),                   // avatarfull
                0,                                     // personastate (int)
                user.getCommunityVisibilityState() != null ? user.getCommunityVisibilityState() : 1, // communityvisibilitystate (int)
                user.getCountry(),                     // country
                user.getDateJoined(),                  // dateJoined (LocalDate)
                user.getLastLogin(),                   // lastLogin
                user.getLastLogoff()                   // lastLogoff (Integer)
        );
    }

    private FriendDto convertToFriendDto(Friend friend) {
        SteamUser friendUser = friend.getSteamUserB();
        return new FriendDto(
                friendUser.getId(),
                friendUser.getUsername(),
                friendUser.getAvatarUrl(),
                friend.getRelationship(),
                friend.getFriendSince()
        );
    }

    private GameDto convertToGameDto(Game game) {
        GameDto dto = new GameDto();
        dto.setId(game.getId());
        dto.setTitle(game.getTitle());
        dto.setDeveloper(game.getDeveloper());
        dto.setPublisher(game.getPublisher());
        dto.setReleaseDate(game.getReleaseDate());
        dto.setGenre(game.getGenre());
        dto.setDescription(game.getDescription());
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

    private OwnedGameDto convertToOwnedGameDto(OwnedGame ownedGame) {
        OwnedGameDto dto = new OwnedGameDto();
        Game game = ownedGame.getGame();
        dto.setGameName(game.getTitle());
        dto.setGameDescription(game.getDescription());
        dto.setImgIconUrl(game.getImgIconUrl());
        dto.setImgLogoUrl(game.getImgLogoUrl());
        dto.setPlaytime2weeks(ownedGame.getPlaytime2weeks());
        dto.setPlaytimeForever(ownedGame.getPlaytimeForever());
        dto.setUserAchievements(new ArrayList<>());
        return dto;
    }
}