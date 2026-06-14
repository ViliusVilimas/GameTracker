package lt.viko.eif.GameTracker.service;

import lt.viko.eif.GameTracker.dto.SteamDtos;
import lt.viko.eif.GameTracker.dto.UserInfoDto;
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
    private final HashingService hashingService;
    private final EnhancedSteamDataService enhancedSteamDataService;// 1. Inject the new service

    public UserAccountService(SteamLoginRepository steamLoginRepository,
                              SteamApiService steamApiService,
                              DataPersistenceService dataPersistenceService,
                              HashingService hashingService, EnhancedSteamDataService enhancedSteamDataService) { // 2. Add to constructor
        this.steamLoginRepository = steamLoginRepository;
        this.steamApiService = steamApiService;
        this.dataPersistenceService = dataPersistenceService;
        this.hashingService = hashingService;
        this.enhancedSteamDataService = enhancedSteamDataService;
    }

    /**
     * Create a new user account and link steam profile
     */
    @Transactional
    public void register(String username, String password, String steamId) {
        log.info("Processing registration request for application account: {}", username);

        if (steamLoginRepository.findByName(username).isPresent()) {
            throw new IllegalArgumentException("Username '" + username + "' is already taken.");
        }

        // Initialize credentials container
        SteamLogin steamLogin = new SteamLogin();
        steamLogin.setName(username);
        steamLogin.setHashedPassword(hashingService.hashPassword(password));

        // MODIFIED: If steamId is absent, save account immediately and exit
        if (steamId == null || steamId.isBlank()) {
            steamLogin.setSteamUser(null); // Explicitly unlinked
            steamLoginRepository.save(steamLogin);
            log.info("Successfully registered app user '{}' without a linked Steam profile.", username);
            return;
        }

        // Otherwise proceed with the regular Steam API ingestion pipeline
        try {
            log.info("Fetching Steam API profile summary details for profile sequence: {}", steamId);
            Optional<SteamDtos.PlayerSummariesRoot> playerSummaries = steamApiService.getPlayerSummaries(steamId);

            if (playerSummaries.isEmpty() ||
                    playerSummaries.get().response() == null ||
                    playerSummaries.get().response().players().isEmpty()) {
                throw new IllegalArgumentException("Failed validation check: Steam account ID could not be resolved.");
            }

            SteamDtos.PlayerSummary playerData = playerSummaries.get().response().players().get(0);

            // Save steam profile tracking node
            SteamUser steamUser = dataPersistenceService.saveSteamUser(playerData);
            log.info("Saved Steam user properties: {} (ID: {})", steamUser.getUsername(), steamUser.getId());

            // Process game lists parsing assignments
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
                log.info("Saved {} owned games mapping data streams.", ownedGamesData.get().response().games().size());
            }

            // Link profile connection
            steamLogin.setSteamUser(steamUser);
            steamLoginRepository.save(steamLogin);
            log.info("Linked populated Steam profile explicitly to user account: {}", username);

        } catch (Exception e) {
            log.error("Error evaluating Steam properties initialization context: {}", username, e);
            throw new RuntimeException("Failed processing profile constraints: " + e.getMessage(), e);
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
    @Transactional(readOnly = true)
    public Optional<UserInfoDto> login(String username, String password) {
        log.info("Attempting login authentication for user: {}", username);

        // Find account credentials by unique name
        Optional<SteamLogin> loginOpt = steamLoginRepository.findByName(username);
        if (loginOpt.isEmpty()) {
            log.warn("Login failed: Username '{}' not found", username);
            return Optional.empty();
        }

        SteamLogin steamLogin = loginOpt.get();

        // Verify password match using BCrypt
        if (!hashingService.matches(password, steamLogin.getHashedPassword())) {
            log.warn("Login failed: Incorrect password for user '{}'", username);
            return Optional.empty();
        }

        log.info("User '{}' authenticated successfully", username);

        // Re-use your existing service flow to assemble the comprehensive front-end DTO context
        // (This automatically builds the Steam profile data structures and friend collections)
        return enhancedSteamDataService.getUserInfo(username);
    }
}
