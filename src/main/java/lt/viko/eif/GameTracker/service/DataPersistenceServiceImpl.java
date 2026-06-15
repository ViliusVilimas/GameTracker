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

            // ---> THE MISSING MAPPING LINE <---
            steamUser.setAvatarUrl(playerData.avatarfull());

            return steamUserRepository.save(steamUser);
        } catch (Exception e) {
            log.error("Error saving steam user profile context", e);
            throw new RuntimeException("Failed to save steam user record.", e);
        }
    }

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

    @Override
    @Transactional
    public void saveOwnedGames(SteamUser steamUser, List<SteamDtos.OwnedGame> ownedGamesData) {
        if (ownedGamesData == null || steamUser == null) {
            return;
        }

        try {
            // 1. Fetch all currently saved games for this specific user to minimize DB roundtrips
            List<OwnedGame> existingOwnedList = ownedGameRepository.findBySteamUser(steamUser);

            for (SteamDtos.OwnedGame dto : ownedGamesData) {
                if (dto.appid() == null) continue;

                // 2. CRITICAL FIX: Handle games outside the Top 100 list.
                // If the game doesn't exist locally, create a basic stub entry so the foreign key passes.
                Game game = gameRepository.findById(dto.appid())
                        .orElseGet(() -> {
                            Game stubGame = new Game();
                            stubGame.setId(dto.appid());
                            stubGame.setTitle(truncate(dto.name(), 100));
                            log.info("Discovered new game context via user library. Creating stub record for ID: {}", dto.appid());
                            return gameRepository.save(stubGame);
                        });

                // 3. Prevent duplicate rows by checking if this user already owns the game
                Optional<OwnedGame> existingOwnedOpt = existingOwnedList.stream()
                        .filter(og -> og.getGame() != null && game.getId().equals(og.getGame().getId()))
                        .findFirst();

                OwnedGame ownedGame;
                if (existingOwnedOpt.isPresent()) {
                    // Entry exists; reuse it to update playtime metrics
                    ownedGame = existingOwnedOpt.get();
                } else {
                    // New entry needed
                    ownedGame = new OwnedGame();
                    ownedGame.setSteamUser(steamUser);
                    ownedGame.setGame(game);
                }

                // 4. Safely apply updated playtime logs (handling primitive defaults defensively)
                ownedGame.setPlaytimeForever(dto.playtimeForever() != null ? dto.playtimeForever() : 0);
                ownedGame.setPlaytime2weeks(dto.playtime2Weeks());

                ownedGameRepository.save(ownedGame);
            }
            log.info("Successfully synchronized {} owned games for user: {}", ownedGamesData.size(), steamUser.getId());
        } catch (Exception e) {
            log.error("Failed to persist owned games library data for user: {}", steamUser.getId(), e);
        }
    }
    @Override
    @Transactional
    public void saveGlobalAchievements(Integer appId, List<SteamDtos.AchievementPercentage> achievements) {
        try {
            // 1. Resolve the parent game context
            Game game = gameRepository.findById(appId)
                    .orElseThrow(() -> new IllegalArgumentException("Target game context not found for ID: " + appId));

            // 2. Fetch all current mapped achievements for this game from the junction layer
            // This prevents duplicate entries and avoids unnecessary database query round-trips
            List<GlobalUserAch> existingGuaList = globalUserAchRepository.findByGame(game);

            for (SteamDtos.AchievementPercentage ap : achievements) {

                // 3. Look through the game's existing achievements to see if this token title matches
                Optional<GlobalUserAch> existingGuaOpt = existingGuaList.stream()
                        .filter(g -> g.getAchievement() != null && ap.name().equals(g.getAchievement().getTitle()))
                        .findFirst();

                GlobalUserAch gua;
                if (existingGuaOpt.isPresent()) {
                    // Mapping exists; reuse it
                    gua = existingGuaOpt.get();
                } else {
                    // 4. Create a new standalone Achievement entity since it doesn't exist yet
                    Achievement achievement = new Achievement();

                    // Defensively truncate the developer token title to fit within the max 100 character size limit
                    achievement.setTitle(truncate(ap.name(), 100));

                    // CRITICAL FIX: Explicitly set a placeholder text to avoid the @NotNull / nullable = false crash
                    achievement.setDescription("No description available.");

                    // Persist the base achievement metadata using built-in JpaRepository save
                    achievement = achievementRepository.save(achievement);

                    // 5. Build the missing junction relation mapping the game and achievement together
                    gua = new GlobalUserAch();
                    gua.setGame(game);
                    gua.setAchievement(achievement);
                }

                // 6. Update or apply the recent unlock frequency rate percentage
                gua.setPercent((float) ap.percent());
                globalUserAchRepository.save(gua);
            }
        } catch (Exception e) {
            log.error("Error persisting global achievement updates for game: {}", appId, e);
        }
    }

    @Transactional
    public void saveGameCategories(Game game, List<String> categoryNames) {
        if (game == null || categoryNames == null || categoryNames.isEmpty()) {
            return;
        }

        // 1. Fetch all existing links for this game to avoid duplicate keys
        List<GameCategory> existingLinks = gameCategoryRepository.findByGame(game);

        for (String name : categoryNames) {
            String sanitizedName = truncate(name, 100);

            // 2. Resolve Category (find existing or create new)
            Category category = categoryRepository.findByNameIgnoreCase(sanitizedName)
                    .orElseGet(() -> {
                        Category newCat = new Category();
                        newCat.setName(sanitizedName);
                        return categoryRepository.save(newCat);
                    });

            // 3. Check if link already exists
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

    private String truncate(String value, int maxLength) {
        if (value == null) return null;
        return value.length() > maxLength ? value.substring(0, maxLength) : value;
    }
}