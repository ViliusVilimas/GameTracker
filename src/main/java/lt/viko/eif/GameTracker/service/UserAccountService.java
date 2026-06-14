package lt.viko.eif.GameTracker.service;

import lt.viko.eif.GameTracker.dto.SteamDtos;
import lt.viko.eif.GameTracker.entity.SteamLogin;
import lt.viko.eif.GameTracker.entity.SteamUser;
import lt.viko.eif.GameTracker.repository.SteamLoginRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
public class UserAccountService {

    private static final Logger log = LoggerFactory.getLogger(UserAccountService.class);

    private final SteamLoginRepository steamLoginRepository;
    private final SteamApiService steamApiService;
    private final DataPersistenceService dataPersistenceService;
    private final HashingService hashingService; // 1. Inject the new service

    public UserAccountService(SteamLoginRepository steamLoginRepository,
                              SteamApiService steamApiService,
                              DataPersistenceService dataPersistenceService,
                              HashingService hashingService) { // 2. Add to constructor
        this.steamLoginRepository = steamLoginRepository;
        this.steamApiService = steamApiService;
        this.dataPersistenceService = dataPersistenceService;
        this.hashingService = hashingService;
    }

    /**
     * Create a new user account and link steam profile
     */
    @Transactional
    public SteamLogin createAccountWithSteamProfile(String username, String rawPassword, String steamId64) {
        try {
            // Check if username already exists
            Optional<SteamLogin> existingLogin = steamLoginRepository.findByName(username);
            if (existingLogin.isPresent()) {
                throw new RuntimeException("Username already exists");
            }

            // Fetch player summaries from Steam API
            Optional<SteamDtos.PlayerSummariesRoot> playerSummariesData =
                    steamApiService.getPlayerSummaries(steamId64);

            if (playerSummariesData.isEmpty() ||
                    playerSummariesData.get().response() == null ||
                    playerSummariesData.get().response().players() == null ||
                    playerSummariesData.get().response().players().isEmpty()) {
                throw new RuntimeException("Could not fetch Steam profile data");
            }

            // Get player data
            SteamDtos.PlayerSummary playerData = playerSummariesData.get().response().players().get(0);

            // Save steam user to database
            SteamUser steamUser = dataPersistenceService.saveSteamUser(playerData);
            log.info("Saved Steam user: {} (ID: {})", steamUser.getUsername(), steamUser.getId());

            // Fetch and save owned games
            Optional<SteamDtos.OwnedGamesRoot> ownedGamesData =
                    steamApiService.getOwnedGames(steamId64, true, false);

            if (ownedGamesData.isPresent() &&
                    ownedGamesData.get().response() != null &&
                    ownedGamesData.get().response().games() != null &&
                    !ownedGamesData.get().response().games().isEmpty()) {

                dataPersistenceService.saveOwnedGames(
                        steamUser,
                        ownedGamesData.get().response().games()
                );
                log.info("Saved {} owned games for user: {}",
                        ownedGamesData.get().response().games().size(),
                        steamUser.getUsername());
            }

            // Hash the raw password right before saving to DB
            String hashedPassword = hashingService.hashPassword(rawPassword);

            // Create login account and link to steam user
            SteamLogin steamLogin = new SteamLogin();
            steamLogin.setName(username);

            // Note: If you fix the typo in SteamLogin.java to 'setHashedPassword', update this line too!
            steamLogin.setHashedPassword(hashedPassword);
            steamLogin.setSteamUser(steamUser);

            steamLogin = steamLoginRepository.save(steamLogin);
            log.info("Created user account: {} linked to Steam ID: {}", username, steamUser.getId());

            return steamLogin;

        } catch (Exception e) {
            log.error("Error creating account with steam profile for user: {}", username, e);
            throw new RuntimeException("Failed to create account: " + e.getMessage(), e);
        }
    }

    /**
     * Link an existing account to a steam profile
     */
    @Transactional
    public void linkSteamProfile(String username, String steamId) {
        try {
            log.info("Starting Steam linking process for user: {} with Steam ID: {}", username, steamId);

            // Check if user already exists
            Optional<SteamLogin> existingLogin = steamLoginRepository.findByName(username);
            if (existingLogin.isEmpty()) {
                throw new RuntimeException("User account not found: " + username);
            }

            SteamLogin steamLogin = existingLogin.get();

            // 1. Pass steamId directly as a String to the API service
            Optional<SteamDtos.PlayerSummariesRoot> playerSummaryData = steamApiService.getPlayerSummaries(steamId);

            if (playerSummaryData.isEmpty() ||
                    playerSummaryData.get().response() == null ||
                    playerSummaryData.get().response().players().isEmpty()) {
                throw new RuntimeException("Steam profile not found for ID: " + steamId);
            }

            SteamDtos.PlayerSummary playerData = playerSummaryData.get().response().players().get(0);

            // Save steam user to database
            SteamUser steamUser = dataPersistenceService.saveSteamUser(playerData);
            log.info("Saved Steam user: {} (ID: {})", steamUser.getUsername(), steamUser.getId());

            // 2. Pass steamId as a String here as well
            Optional<SteamDtos.OwnedGamesRoot> ownedGamesData =
                    steamApiService.getOwnedGames(steamId, true, false);

            if (ownedGamesData.isPresent() &&
                    ownedGamesData.get().response() != null &&
                    ownedGamesData.get().response().games() != null &&
                    !ownedGamesData.get().response().games().isEmpty()) {

                dataPersistenceService.saveOwnedGames(
                        steamUser,
                        ownedGamesData.get().response().games()
                );
                log.info("Saved {} owned games for user: {}",
                        ownedGamesData.get().response().games().size(),
                        steamUser.getUsername());
            }

            // Link steam user to login
            steamLogin.setSteamUser(steamUser);
            steamLoginRepository.save(steamLogin);
            log.info("Linked Steam profile to user account: {}", username);

        } catch (Exception e) {
            log.error("Error linking steam profile for user: {}", username, e);
            throw new RuntimeException("Failed to link Steam profile: " + e.getMessage(), e);
        }
    }
}
