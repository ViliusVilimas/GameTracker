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

/**
 * Concrete implementation orchestrating application account provisioning routines and data persistence flows.
 * <p>
 * Adheres to SRP by abstracting cross-cutting Steam profile parsing pipelines out of core
 * transaction endpoints into an isolated, protected ingestion pipeline helper.
 * </p>
 *
 * @author GameTracker Team
 * @version 2.1
 */
@Service
public class UserAccountServiceImpl implements UserAccountService {

    private static final Logger log = LoggerFactory.getLogger(UserAccountServiceImpl.class);

    private final SteamLoginRepository steamLoginRepository;
    private final SteamApiService steamApiService;
    private final DataPersistenceService dataPersistenceService;
    private final HashingService hashingService;
    private final EnhancedSteamDataService enhancedSteamDataService;

    /**
     * Constructs the unified account manager using decoupled dependency parameters.
     */
    public UserAccountServiceImpl(SteamLoginRepository steamLoginRepository,
                                  SteamApiService steamApiService,
                                  DataPersistenceService dataPersistenceService,
                                  HashingService hashingService,
                                  EnhancedSteamDataService enhancedSteamDataService) {
        this.steamLoginRepository = steamLoginRepository;
        this.steamApiService = steamApiService;
        this.dataPersistenceService = dataPersistenceService;
        this.hashingService = hashingService;
        this.enhancedSteamDataService = enhancedSteamDataService;
    }

    @Override
    @Transactional
    public void register(String username, String password, String steamId) {
        log.info("Processing registration request for application account: {}", username);

        if (steamLoginRepository.findByName(username).isPresent()) {
            throw new IllegalArgumentException("Username '" + username + "' is already taken.");
        }

        SteamLogin steamLogin = new SteamLogin();
        steamLogin.setName(username);
        steamLogin.setHashedPassword(hashingService.hashPassword(password));

        if (steamId == null || steamId.isBlank()) {
            steamLogin.setSteamUser(null);
            steamLoginRepository.save(steamLogin);
            log.info("Successfully registered app user '{}' without a linked Steam profile.", username);
            return;
        }

        try {
            SteamUser steamUser = ingestSteamProfileData(steamId);
            steamLogin.setSteamUser(steamUser);
            steamLoginRepository.save(steamLogin);
            log.info("Linked populated Steam profile explicitly to user account: {}", username);
        } catch (Exception e) {
            log.error("Error evaluating Steam properties initialization context: {}", username, e);
            throw new RuntimeException("Failed processing profile constraints: " + e.getMessage(), e);
        }
    }

    @Override
    @Transactional
    public void linkSteamProfile(String username, String steamId) {
        log.info("Starting Steam linking process for user: {} with Steam ID: {}", username, steamId);

        SteamLogin steamLogin = steamLoginRepository.findByName(username)
                .orElseThrow(() -> new RuntimeException("User account not found: " + username));

        try {
            SteamUser steamUser = ingestSteamProfileData(steamId);
            steamLogin.setSteamUser(steamUser);
            steamLoginRepository.save(steamLogin);
            log.info("Linked Steam profile to user account: {}", username);
        } catch (Exception e) {
            log.error("Error linking steam profile for user: {}", username, e);
            throw new RuntimeException("Failed to link Steam profile: " + e.getMessage(), e);
        }
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<UserInfoDto> login(String username, String password) {
        log.info("Attempting login authentication for user: {}", username);

        Optional<SteamLogin> loginOpt = steamLoginRepository.findByName(username);
        if (loginOpt.isEmpty()) {
            log.warn("Login failed: Username '{}' not found", username);
            return Optional.empty();
        }

        SteamLogin steamLogin = loginOpt.get();

        log.info("Database Hash: {} (Length: {})", steamLogin.getHashedPassword(), steamLogin.getHashedPassword().length());
        if (!hashingService.matches(password, steamLogin.getHashedPassword())) {
            log.warn("Login failed: Incorrect password for user '{}'", username);
            return Optional.empty();
        }

        log.info("User '{}' authenticated successfully", username);
        return enhancedSteamDataService.getUserInfo(username);
    }

    /**
     * Isolated ingestion pipeline utility that fetches, validates, transforms,
     * and executes persistence routines for external Steam platform entities.
     * Satisfies SRP by separating remote synchronization mechanics from account mapping rules.
     *
     * @param steamId the unique external third-party identifier to process
     * @return the completely mapped, managed, and database-persisted {@link SteamUser} instance
     */
    private SteamUser ingestSteamProfileData(String steamId) {
        log.info("Fetching Steam API profile summary details for profile sequence: {}", steamId);

        SteamDtos.SteamUserDto playerData = steamApiService.getPlayerSummaries(steamId)
                .orElseThrow(() -> new IllegalArgumentException("Failed validation check: Steam account ID could not be resolved."));

        SteamUser steamUser = dataPersistenceService.saveSteamUser(playerData);
        log.info("Saved Steam user properties: {} (ID: {})", steamUser.getUsername(), steamUser.getId());

        Optional<SteamDtos.OwnedGamesRoot> ownedGamesData = steamApiService.getOwnedGames(steamId, true, false);

        if (ownedGamesData.isPresent() &&
                ownedGamesData.get().response() != null &&
                ownedGamesData.get().response().games() != null &&
                !ownedGamesData.get().response().games().isEmpty()) {

            dataPersistenceService.saveOwnedGames(steamUser, ownedGamesData.get().response().games());
            log.info("Saved {} owned games mapping data streams.", ownedGamesData.get().response().games().size());
        }

        return steamUser;
    }
}