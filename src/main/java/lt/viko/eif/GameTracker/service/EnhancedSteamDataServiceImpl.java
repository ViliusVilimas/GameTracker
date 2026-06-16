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

/**
 * Concrete implementation orchestrating cache evaluation and multi-source API data synchronization pipelines.
 */
@Service
public class EnhancedSteamDataServiceImpl implements EnhancedSteamDataService {

    private static final Logger log = LoggerFactory.getLogger(EnhancedSteamDataServiceImpl.class);

    private final SteamApiService steamApiService;
    private final SteamSpyApiService steamSpyApiService;
    private final DataPersistenceService dataPersistenceService;
    private final SteamUserRepository steamUserRepository;
    private final GameRepository gameRepository;
    private final OwnedGameRepository ownedGameRepository;
    private final FriendRepository friendRepository;
    private final GlobalUserAchRepository globalUserAchRepository;
    private final SteamLoginRepository steamLoginRepository;
    private final SteamModelMapper steamModelMapper;

    /**
     * Constructs the aggregated coordination service with required resource abstractions.
     *
     * @param steamApiService         the external service for live Steam API telemetry
     * @param steamSpyApiService      the external service for niche SteamSpy API metadata profiles
     * @param dataPersistenceService  the orchestration layer handling multi-entity database persistence
     * @param steamUserRepository     the repository abstraction for managing SteamUser entities
     * @param gameRepository          the repository abstraction for managing Game entities
     * @param ownedGameRepository     the repository abstraction for managing OwnedGame entities
     * @param friendRepository        the repository abstraction for managing user relationships
     * @param globalUserAchRepository the repository abstraction for managing global achievement metrics
     * @param steamLoginRepository    the repository abstraction for local security and credential lookups
     * @param steamModelMapper        the structural translation component linking entities and DTO definitions
     */
    public EnhancedSteamDataServiceImpl(SteamApiService steamApiService,
                                        SteamSpyApiService steamSpyApiService,
                                        DataPersistenceService dataPersistenceService,
                                        SteamUserRepository steamUserRepository,
                                        GameRepository gameRepository,
                                        OwnedGameRepository ownedGameRepository,
                                        FriendRepository friendRepository,
                                        GlobalUserAchRepository globalUserAchRepository,
                                        SteamLoginRepository steamLoginRepository,
                                        SteamModelMapper steamModelMapper) {
        this.steamApiService = steamApiService;
        this.steamSpyApiService = steamSpyApiService;
        this.dataPersistenceService = dataPersistenceService;
        this.steamUserRepository = steamUserRepository;
        this.gameRepository = gameRepository;
        this.ownedGameRepository = ownedGameRepository;
        this.friendRepository = friendRepository;
        this.globalUserAchRepository = globalUserAchRepository;
        this.steamLoginRepository = steamLoginRepository;
        this.steamModelMapper = steamModelMapper;
    }

    /**
     * {@inheritDoc}
     * <p>
     * This implementation executes a read-only transaction targeting local persistence storage.
     * It maps local identity tables to optional active Steam relational networks and compiles
     * connected friend records if a synchronized link exists.
     * </p>
     *
     * @param username the local tracking application security name reference look-up key
     * @return an {@link Optional} containing the aggregated user metrics model, or empty if the account does not exist
     */
    @Override
    @Transactional(readOnly = true)
    public Optional<UserInfoDto> getUserInfo(String username) {
        try {
            Optional<SteamLogin> loginOpt = steamLoginRepository.findByName(username);
            if (loginOpt.isEmpty()) {
                log.warn("User account not found: {}", username);
                return Optional.empty();
            }

            SteamLogin steamLogin = loginOpt.get();
            SteamUser steamUser = steamLogin.getSteamUser();

            SteamDtos.SteamUserDto steamUserDto = null;
            List<FriendDto> friendDtos = new ArrayList<>();

            if (steamUser != null) {
                steamUserDto = steamModelMapper.convertToSteamUserDto(steamUser);
                List<Friend> friends = friendRepository.findBySteamUserA(steamUser);
                friendDtos = friends.stream()
                        .map(steamModelMapper::convertToFriendDto)
                        .collect(Collectors.toList());
            } else {
                log.info("User '{}' found with no Steam profile linked yet.", username);
            }

            return Optional.of(new UserInfoDto(username, steamUserDto, friendDtos));
        } catch (Exception e) {
            log.error("Error getting user info for: {}", username, e);
            return Optional.empty();
        }
    }

    /**
     * {@inheritDoc}
     * <p>
     * Evaluates local database snapshots before initializing remote synchronization cascades.
     * If the requested identity is absent from the local cache, a network fallback query is dispatched
     * to the third-party Steam API, which is then safely persisted locally before execution completion.
     * </p>
     *
     * @param steamId64 the unmapped external alphanumeric tracking configuration identifier parameter
     * @return an {@link Optional} containing verified third-party account snapshots on success, or empty on failure
     */
    @Override
    @Transactional
    public Optional<SteamDtos.SteamUserDto> getSteamUser(String steamId64) {
        try {
            Long steamId = Long.parseLong(steamId64);
            Optional<SteamUser> steamUserOpt = steamUserRepository.findById(steamId);

            if (steamUserOpt.isPresent()) {
                log.info("Steam user found in database: {}", steamId);
                return Optional.of(steamModelMapper.convertToSteamUserDto(steamUserOpt.get()));
            }

            log.info("Steam user not in database, fetching from API: {}", steamId64);
            Optional<SteamDtos.SteamUserDto> apiDataOpt = steamApiService.getPlayerSummaries(steamId64);

            if (apiDataOpt.isPresent()) {
                SteamDtos.SteamUserDto playerData = apiDataOpt.get();
                SteamUser savedUser = dataPersistenceService.saveSteamUser(playerData);
                return Optional.of(steamModelMapper.convertToSteamUserDto(savedUser));
            }
            return Optional.empty();
        } catch (Exception e) {
            log.error("Error getting steam user: {}", steamId64, e);
            return Optional.empty();
        }
    }

    /**
     * {@inheritDoc}
     * <p>
     * Inspects the local index cache for the requested title profile. If missing, it executes dual
     * downstream pipeline dependencies: fetching baseline market information from SteamSpy, followed
     * by pulling global achievement matrices directly from the official Steam platform engine.
     * Both responses are integrated, structuralized, and cached locally.
     * </p>
     *
     * @param appId the physical index registration number tracking lookup metrics
     * @return an {@link Optional} containing fully hydrated data visualization snapshots on success, or empty on failure
     */
    @Override
    @Transactional
    public Optional<GameDto> getGame(Integer appId) {
        try {
            Optional<Game> gameOpt = gameRepository.findById(appId);
            if (gameOpt.isPresent()) {
                log.info("Game found in database: {}", appId);
                return Optional.of(steamModelMapper.convertToGameDto(gameOpt.get(), globalUserAchRepository));
            }

            log.info("Game not in database, fetching from SteamSpy API: {}", appId);
            Optional<SteamDtos.SteamSpyGameDetailsDto> apiData = steamSpyApiService.getGameDetails(appId);
            if (apiData.isPresent()) {
                Game savedGame = dataPersistenceService.saveGame(appId, apiData.get());
                Optional<SteamDtos.GlobalAchievementsRoot> achData = steamApiService.getGlobalAchievementPercentagesForApp(String.valueOf(appId));

                if (achData.isPresent() && achData.get().achievementpercentages() != null && achData.get().achievementpercentages().achievements() != null) {
                    dataPersistenceService.saveGlobalAchievements(appId, achData.get().achievementpercentages().achievements());
                }
                return Optional.of(steamModelMapper.convertToGameDto(savedGame, globalUserAchRepository));
            }
            return Optional.empty();
        } catch (Exception e) {
            log.error("Error getting game data for appId: {}", appId, e);
            return Optional.empty();
        }
    }

    /**
     * {@inheritDoc}
     * <p>
     * This implementation relies strictly on a read-only local relational lookup transaction.
     * It maps out specific individual software nodes cataloged under an external player profile reference code.
     * </p>
     *
     * @param steamId64 external unique tracking index sequence parameter matching look-ups
     * @return list structures compiling owned game metadata details, or an empty list if no tracking records exist
     */
    @Override
    @Transactional(readOnly = true)
    public List<OwnedGameDto> getOwnedGames(String steamId64) {
        try {
            Long steamId = Long.parseLong(steamId64);
            Optional<SteamUser> steamUserOpt = steamUserRepository.findById(steamId);
            if (steamUserOpt.isEmpty()) {
                return new ArrayList<>();
            }
            List<OwnedGame> ownedGames = ownedGameRepository.findBySteamUser(steamUserOpt.get());
            return ownedGames.stream()
                    .map(steamModelMapper::convertToOwnedGameDto)
                    .collect(Collectors.toList());
        } catch (Exception e) {
            log.error("Error retrieving owned games for identifier: {}", steamId64, e);
            return new ArrayList<>();
        }
    }
}