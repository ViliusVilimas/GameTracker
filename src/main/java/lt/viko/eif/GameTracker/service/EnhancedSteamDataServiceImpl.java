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
 * Adheres to SRP by offloading object translation details to a dedicated mapper mapping dependency.
 *
 * @author GameTracker Team
 * @version 2.2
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