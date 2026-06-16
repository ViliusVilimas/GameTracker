package lt.viko.eif.GameTracker.service;

import lt.viko.eif.GameTracker.dto.SteamDtos;
import lt.viko.eif.GameTracker.entity.*;
import lt.viko.eif.GameTracker.repository.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

/**
 * Concrete implementation managing database persistence for incoming Steam telemetry data.
 *
 * @author GameTracker Team
 * @version 2.2
 */
@Service
public class DataPersistenceServiceImpl implements DataPersistenceService {

    private static final Logger log = LoggerFactory.getLogger(DataPersistenceServiceImpl.class);

    private final SteamUserRepository steamUserRepository;
    private final GameRepository gameRepository;
    private final OwnedGameRepository ownedGameRepository;
    private final AchievementRepository achievementRepository;
    private final GlobalUserAchRepository globalUserAchRepository;
    private final GameCategoryRepository gameCategoryRepository;
    private final CategoryRepository categoryRepository;

    /**
     * Constructs the database persistence orchestrator using constructor injection.
     *
     * @param steamUserRepository     repository managing persistent third-party steam user characteristics
     * @param gameRepository          repository managing system catalog software titles
     * @param ownedGameRepository     repository handling relational owned inventory mappings and playtimes
     * @param achievementRepository   repository dealing with localized concrete achievement items
     * @param globalUserAchRepository repository tracking global rarity score percentage records
     * @param gameCategoryRepository  relational repository joining category models with games
     * @param categoryRepository      repository handling structural identity tag contexts
     */
    public DataPersistenceServiceImpl(SteamUserRepository steamUserRepository,
                                      GameRepository gameRepository,
                                      OwnedGameRepository ownedGameRepository,
                                      AchievementRepository achievementRepository,
                                      GlobalUserAchRepository globalUserAchRepository,
                                      GameCategoryRepository gameCategoryRepository,
                                      CategoryRepository categoryRepository) {

        this.steamUserRepository = steamUserRepository;
        this.gameRepository = gameRepository;
        this.ownedGameRepository = ownedGameRepository;
        this.achievementRepository = achievementRepository;
        this.globalUserAchRepository = globalUserAchRepository;
        this.gameCategoryRepository = gameCategoryRepository;
        this.categoryRepository = categoryRepository;
    }

    /**
     * {@inheritDoc}
     * <p>
     * Parses numeric identifier nodes from data transport properties and securely binds
     * visibility status traits, logoff details, and profile images inside an active writing transaction.
     *
     * @throws RuntimeException if data binding constraints or identity mappings fail to resolve
     */
    @Override
    @Transactional
    public SteamUser saveSteamUser(SteamDtos.SteamUserDto playerData) {
        try {
            Long steamId = Long.parseLong(playerData.steamid());
            SteamUser steamUser = steamUserRepository.findById(steamId).orElse(new SteamUser());

            steamUser.setId(steamId);
            steamUser.setUsername(playerData.personaname());
            steamUser.setLastLogoff(playerData.lastLogoff());
            steamUser.setCommunityVisibilityState(playerData.communityvisibilitystate());

            steamUser.setAvatarUrl(playerData.avatarfull());

            return steamUserRepository.save(steamUser);
        } catch (Exception e) {
            log.error("Error saving steam user profile context", e);
            throw new RuntimeException("Failed to save steam user record.", e);
        }
    }

    /**
     * {@inheritDoc}
     * <p>
     * Merges rich commercial analytics derived from external analytical platforms.
     * Aggregates key maps into flattened comma-separated metadata streams while applying protective length truncations.
     *
     * @throws RuntimeException if internal transactional database persistence checks fail
     */
    @Override
    @Transactional
    public Game saveGame(Integer appId, SteamDtos.SteamSpyGameDetailsDto gameDetails) {
        try {
            Game game = gameRepository.findById(appId).orElse(new Game());
            game.setId(appId);
            game.setTitle(truncate(gameDetails.name(), 255));
            game.setDeveloper(truncate(gameDetails.developer(), 100));
            game.setPublisher(truncate(gameDetails.publisher(), 100));
            game.setOwners(truncate(gameDetails.owners(), 50));
            game.setPrice(gameDetails.price());
            game.setInitialPrice(gameDetails.initialprice());
            game.setDiscount(gameDetails.discount());

            if (gameDetails.tags() != null && !gameDetails.tags().isEmpty()) {
                game.setTags(String.join(",", gameDetails.tags().keySet()));
            }

            return gameRepository.save(game);
        } catch (Exception e) {
            log.error("Error saving game details matching appId: {}", appId, e);
            throw new RuntimeException("Failed to save full game metadata.", e);
        }
    }

    /**
     * {@inheritDoc}
     * <p>
     * Direct bypass pathway creating basic tracking instances containing image landmarks
     * and naming definitions prior to heavy telemetry analytical syncs.
     *
     * @throws RuntimeException if entity state changes violate transaction isolation
     */
    @Override
    @Transactional
    public Game saveGameBasic(Integer appId, String name, String imgIconUrl, String imgLogoUrl) {
        try {
            Game game = gameRepository.findById(appId).orElse(new Game());
            game.setId(appId);
            game.setTitle(name);
            game.setImgIconUrl(imgIconUrl);
            game.setImgLogoUrl(imgLogoUrl);
            return gameRepository.save(game);
        } catch (Exception e) {
            log.error("Error saving basic game info with appId: {}", appId, e);
            throw new RuntimeException("Failed to save basic game metadata.", e);
        }
    }

    /**
     * {@inheritDoc}
     * <p>
     * Iterates over library lists, updating playtime indices seamlessly.
     * Intelligently provisions safe, minimal placeholder stub entities whenever an uncatalogued title
     * is discovered within a user's library context.
     */
    @Override
    @Transactional
    public void saveOwnedGames(SteamUser steamUser, List<SteamDtos.OwnedGame> ownedGamesData) {
        if (ownedGamesData == null || steamUser == null) {
            return;
        }

        try {
            List<OwnedGame> existingOwnedList = ownedGameRepository.findBySteamUser(steamUser);

            for (SteamDtos.OwnedGame dto : ownedGamesData) {
                if (dto.appid() == null) continue;

                Game game = gameRepository.findById(dto.appid())
                        .orElseGet(() -> {
                            Game stubGame = new Game();
                            stubGame.setId(dto.appid());
                            stubGame.setTitle(truncate(dto.name(), 100));
                            log.info("Discovered new game context via user library. Creating stub record for ID: {}", dto.appid());
                            return gameRepository.save(stubGame);
                        });

                Optional<OwnedGame> existingOwnedOpt = existingOwnedList.stream()
                        .filter(og -> og.getGame() != null && game.getId().equals(og.getGame().getId()))
                        .findFirst();

                OwnedGame ownedGame;
                if (existingOwnedOpt.isPresent()) {
                    ownedGame = existingOwnedOpt.get();
                } else {
                    ownedGame = new OwnedGame();
                    ownedGame.setSteamUser(steamUser);
                    ownedGame.setGame(game);
                }
                ownedGame.setPlaytimeForever(dto.playtimeForever() != null ? dto.playtimeForever() : 0);
                ownedGame.setPlaytime2weeks(dto.playtime2Weeks());

                ownedGameRepository.save(ownedGame);
            }
            log.info("Successfully synchronized {} owned games for user: {}", ownedGamesData.size(), steamUser.getId());
        } catch (Exception e) {
            log.error("Failed to persist owned games library data for user: {}", steamUser.getId(), e);
        }
    }

    /**
     * {@inheritDoc}
     * <p>
     * Processes global community tracking trends by establishing missing operational achievement profiles
     * and writing floating-point rarity percent indicators directly to systemic matrices.
     *
     * @throws IllegalArgumentException if the target application identifier cannot map onto an active recorded game node
     */
    @Override
    @Transactional
    public void saveGlobalAchievements(Integer appId, List<SteamDtos.AchievementPercentage> achievements) {
        try {
            Game game = gameRepository.findById(appId)
                    .orElseThrow(() -> new IllegalArgumentException("Target game context not found for ID: " + appId));

            List<GlobalUserAch> existingGuaList = globalUserAchRepository.findByGame(game);

            for (SteamDtos.AchievementPercentage ap : achievements) {
                Optional<GlobalUserAch> existingGuaOpt = existingGuaList.stream()
                        .filter(g -> g.getAchievement() != null && ap.name().equals(g.getAchievement().getTitle()))
                        .findFirst();

                GlobalUserAch gua;
                if (existingGuaOpt.isPresent()) {
                    gua = existingGuaOpt.get();
                } else {
                    Achievement achievement = new Achievement();
                    achievement.setTitle(truncate(ap.name(), 100));
                    achievement.setDescription("No description available.");
                    achievement = achievementRepository.save(achievement);

                    gua = new GlobalUserAch();
                    gua.setGame(game);
                    gua.setAchievement(achievement);
                }

                gua.setPercent((float) ap.percent());
                globalUserAchRepository.save(gua);
            }
        } catch (Exception e) {
            log.error("Error persisting global achievement updates for game: {}", appId, e);
        }
    }

    /**
     * {@inheritDoc}
     * <p>
     * Sanitizes incoming descriptive classification terms, handles unique entity allocations, and
     * generates missing associative intersection records inside structured write blocks.
     */
    @Override
    @Transactional
    public void saveGameCategories(Game game, List<String> categoryNames) {
        if (game == null || categoryNames == null || categoryNames.isEmpty()) {
            return;
        }

        List<GameCategory> existingLinks = gameCategoryRepository.findByGame(game);

        for (String name : categoryNames) {
            String sanitizedName = truncate(name, 100);

            Category category = categoryRepository.findByNameIgnoreCase(sanitizedName)
                    .orElseGet(() -> {
                        Category newCat = new Category();
                        newCat.setName(sanitizedName);
                        return categoryRepository.save(newCat);
                    });

            boolean isLinked = existingLinks.stream()
                    .anyMatch(link -> link.getCategory().getId().equals(category.getId()));

            if (!isLinked) {
                GameCategory newLink = new GameCategory();
                newLink.setGame(game);
                newLink.setCategory(category);
                gameCategoryRepository.save(newLink);
            }
        }
    }

    /**
     * Internal utility providing protective character truncation to maintain state alignment
     * with standard column width definition caps.
     *
     * @param value     the raw string data subject to checks
     * @param maxLength the maximum capacity bound permitted by backing storages
     * @return a sanitized string sequence safely matching storage width boundaries
     */
    private String truncate(String value, int maxLength) {
        if (value == null) return null;
        return value.length() > maxLength ? value.substring(0, maxLength) : value;
    }
}