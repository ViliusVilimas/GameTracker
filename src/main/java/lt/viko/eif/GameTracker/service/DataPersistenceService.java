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
 * Service for managing database persistence of Steam data
 */
@Service
public class DataPersistenceService {

    private static final Logger log = LoggerFactory.getLogger(DataPersistenceService.class);

    private final SteamUserRepository steamUserRepository;
    private final GameRepository gameRepository;
    private final OwnedGameRepository ownedGameRepository;
    private final AchievementRepository achievementRepository;
    private final GlobalUserAchRepository globalUserAchRepository;
    private final CategoryRepository categoryRepository;
    private final GameCategoryRepository gameCategoryRepository;

    public DataPersistenceService(SteamUserRepository steamUserRepository,
                                  GameRepository gameRepository,
                                  OwnedGameRepository ownedGameRepository,
                                  AchievementRepository achievementRepository,
                                  GlobalUserAchRepository globalUserAchRepository,
                                  CategoryRepository categoryRepository,
                                  GameCategoryRepository gameCategoryRepository) {
        this.steamUserRepository = steamUserRepository;
        this.gameRepository = gameRepository;
        this.ownedGameRepository = ownedGameRepository;
        this.achievementRepository = achievementRepository;
        this.globalUserAchRepository = globalUserAchRepository;
        this.categoryRepository = categoryRepository;
        this.gameCategoryRepository = gameCategoryRepository;
    }

    /**
     * Save or update Steam user from API data
     */
    @Transactional
    public SteamUser saveSteamUser(SteamDtos.SteamUserDto playerData) { // Fixed: Changed type declaration here
        try {
            Long steamId = Long.parseLong(playerData.steamid());

            SteamUser steamUser = steamUserRepository.findById(steamId)
                    .orElse(new SteamUser());
            steamUser.setId(steamId);
            steamUser.setUsername(playerData.personaname());

            // Populating extra data fields that are now present on the combined record DTO
            steamUser.setCountry(playerData.country());
            steamUser.setDateJoined(playerData.dateJoined());
            steamUser.setLastLogin(playerData.lastLogin());
            steamUser.setLastLogoff(playerData.lastLogoff());

            steamUser.setAvatarUrl(playerData.avatarfull());
            steamUser.setCommunityVisibilityState(playerData.communityvisibilitystate());

            return steamUserRepository.save(steamUser);
        } catch (Exception e) {
            log.error("Error saving steam user", e);
            throw new RuntimeException("Failed to save steam user", e);
        }
    }

    /**
     * Save or update Game from SteamSpy data
     */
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

            // Convert tags map to comma-separated string
            if (gameDetails.tags() != null && !gameDetails.tags().isEmpty()) {
                game.setTags(String.join(",", gameDetails.tags().keySet()));
            }

            return gameRepository.save(game);
        } catch (Exception e) {
            log.error("Error saving game with appId: {}", appId, e);
            throw new RuntimeException("Failed to save game", e);
        }
    }

    /**
     * Save or update Game from Steam API data (basic info)
     */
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
            throw new RuntimeException("Failed to save game", e);
        }
    }

    /**
     * Save owned games for a steam user
     */
    @Transactional
    public void saveOwnedGames(SteamUser steamUser, List<SteamDtos.OwnedGame> ownedGamesData) {
        try {
            for (SteamDtos.OwnedGame ownedGameData : ownedGamesData) {
                Integer appId = ownedGameData.appid();

                // Save or update game basic info
                Game game = saveGameBasic(
                        appId,
                        ownedGameData.name(),
                        ownedGameData.imgIconUrl(),
                        null // OwnedGame record doesn't have logo URL
                );

                // Check if owned game record already exists
                Optional<OwnedGame> existingOwned = ownedGameRepository.findBySteamUser(steamUser)
                        .stream()
                        .filter(og -> og.getGame().getId().equals(appId))
                        .findFirst();

                OwnedGame ownedGame = existingOwned.orElse(new OwnedGame());
                ownedGame.setSteamUser(steamUser);
                ownedGame.setGame(game);
                ownedGame.setPlaytime2weeks(0); // Not in OwnedGame record
                ownedGame.setPlaytimeForever(ownedGameData.playtimeForever());

                ownedGameRepository.save(ownedGame);
            }
        } catch (Exception e) {
            log.error("Error saving owned games for steam user: {}", steamUser.getId(), e);
            throw new RuntimeException("Failed to save owned games", e);
        }
    }

    /**
     * Save global achievements for a game
     */
    @Transactional
    public void saveGlobalAchievements(Integer appId, List<SteamDtos.AchievementPercentage> achievements) {
        try {
            Game game = gameRepository.findById(appId)
                    .orElseThrow(() -> new RuntimeException("Game not found: " + appId));

            for (SteamDtos.AchievementPercentage achData : achievements) {
                // Create or find achievement
                Achievement achievement = new Achievement();
                achievement.setTitle(achData.name());
                achievement.setDescription(achData.name()); // Steam API doesn't provide description in this endpoint
                achievement = achievementRepository.save(achievement);

                // Check if global achievement record exists
                List<GlobalUserAch> existing = globalUserAchRepository.findByGame(game);
                Optional<GlobalUserAch> existingGlobalAch = existing.stream()
                        .filter(ga -> ga.getAchievement().getTitle().equals(achData.name()))
                        .findFirst();

                GlobalUserAch globalAch = existingGlobalAch.orElse(new GlobalUserAch());
                globalAch.setGame(game);
                globalAch.setAchievement(achievement);
                globalAch.setPercent((float) achData.percent());

                globalUserAchRepository.save(globalAch);
            }
        } catch (Exception e) {
            log.error("Error saving global achievements for game: {}", appId, e);
            throw new RuntimeException("Failed to save global achievements", e);
        }
    }

    /**
     * Check if steam user exists in database
     */
    public boolean steamUserExists(Long steamId) {
        return steamUserRepository.existsById(steamId);
    }

    /**
     * Get steam user from database
     */
    public Optional<SteamUser> getSteamUser(Long steamId) {
        return steamUserRepository.findById(steamId);
    }

    /**
     * Get game from database
     */
    public Optional<Game> getGame(Integer appId) {
        return gameRepository.findById(appId);
    }

    /**
     * Save categories for a game from tags
     */
    @Transactional
    public void saveGameCategories(Game game, List<String> categoryNames) {
        try {
            if (categoryNames == null || categoryNames.isEmpty()) {
                return;
            }
            // Fetch existing game categories with their category entities loaded
            List<GameCategory> existingGameCategories = gameCategoryRepository.findByGame(game);

            for (String categoryName : categoryNames) {
                if (categoryName == null || categoryName.trim().isEmpty()) {
                    continue;
                }

                String truncatedName = truncate(categoryName.trim(), 50);

                // Find or create category
                Category category = categoryRepository.findByNameIgnoreCase(truncatedName)
                        .orElseGet(() -> {
                            Category newCategory = new Category();
                            // Don't set ID manually - let database auto-increment handle it
                            newCategory.setName(truncatedName);
                            return categoryRepository.save(newCategory);
                        });

                // Check if GameCategory already exists by comparing category IDs
                boolean alreadyExists = existingGameCategories.stream()
                        .anyMatch(gc -> {
                            // Access the category ID directly from the loaded entity
                            Category existingCategory = gc.getCategory();
                            return existingCategory != null && existingCategory.getName().equals(category.getName());
                        });

                if (!alreadyExists) {
                    GameCategory gameCategory = new GameCategory();
                    gameCategory.setGame(game);
                    gameCategory.setCategory(category);
                    gameCategoryRepository.save(gameCategory);
                    log.debug("Created new GameCategory for game {} and category {}", game.getId(), category.getName());
                }
            }
        } catch (Exception e) {
            log.error("Error saving game categories for game: {}", game.getId(), e);
            throw new RuntimeException("Failed to save game categories", e);
        }
    }

    /**
     * Helper method to truncate strings to specified length
     */
    private String truncate(String value, int maxLength) {
        if (value == null) {
            return null;
        }
        return value.length() > maxLength ? value.substring(0, maxLength) : value;
    }
}