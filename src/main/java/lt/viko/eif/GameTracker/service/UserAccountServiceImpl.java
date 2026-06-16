package lt.viko.eif.GameTracker.service;

import lt.viko.eif.GameTracker.dto.SteamDtos;
import lt.viko.eif.GameTracker.dto.UserInfoDto;
import lt.viko.eif.GameTracker.dto.UserRequestDtos.RegistrationRequest;
import lt.viko.eif.GameTracker.dto.UserRequestDtos.LoginRequest;
import lt.viko.eif.GameTracker.dto.UserRequestDtos.LinkSteamRequest;
import lt.viko.eif.GameTracker.entity.SteamLogin;
import lt.viko.eif.GameTracker.entity.SteamUser;
import lt.viko.eif.GameTracker.repository.SteamLoginRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

/**
 * Production implementation of the {@link UserAccountService} business boundary.
 * <p>
 * Orchestrates local identity registration, state-verified login processing, and
 * data integration pipelines with remote Steam platform nodes. Security processes
 * leverage standard one-way hashing mechanisms while state persistence guarantees
 * transaction integrity.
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
     * Constructs the implementation service with all required upstream service dependencies
     * and persistence repositories.
     *
     * @param steamLoginRepository     data broker for local application login profile management
     * @param steamApiService          outbound client abstraction interacting with the official Steam Web API
     * @param dataPersistenceService  orchestrator managing granular mapping and persistence of game profiles
     * @param hashingService           cryptographic utility handling safe password comparison and verification
     * @param enhancedSteamDataService aggregator compiling structural data variants for frontend presentation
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

    /**
     * {@inheritDoc}
     * <p>
     * Verifies username exclusivity, salts and hashes the incoming security passphrase, and
     * dynamically determines whether to invoke external data ingestion loops depending on
     * the presence of a Steam platform identifier.
     *
     * @param request registration data payload containing the unique identity handle, security pass
     * phrase, and an optional external platform tracking identifier
     * @throws IllegalArgumentException if the matching username handle is already claimed by another user
     * @throws RuntimeException if remote processing or constraint synchronization fails mid-stream
     */
    @Override
    @Transactional
    public void register(RegistrationRequest request) {
        log.info("Processing registration request for application account: {}", request.username());

        if (steamLoginRepository.findByName(request.username()).isPresent()) {
            throw new IllegalArgumentException("Username '" + request.username() + "' is already taken.");
        }

        SteamLogin steamLogin = new SteamLogin();
        steamLogin.setName(request.username());
        steamLogin.setHashedPassword(hashingService.hashPassword(request.password()));

        if (request.steamId() == null || request.steamId().isBlank()) {
            steamLogin.setSteamUser(null);
            steamLoginRepository.save(steamLogin);
            log.info("Successfully registered app user '{}' without a linked Steam profile.", request.username());
            return;
        }

        try {
            SteamUser steamUser = ingestSteamProfileData(request.steamId());
            steamLogin.setSteamUser(steamUser);
            steamLoginRepository.save(steamLogin);
            log.info("Linked populated Steam profile explicitly to user account: {}", request.username());
        } catch (Exception e) {
            log.error("Error evaluating Steam properties initialization context: {}", request.username(), e);
            throw new RuntimeException("Failed processing profile constraints: " + e.getMessage(), e);
        }
    }

    /**
     * {@inheritDoc}
     * <p>
     * Fetches, aggregates, and appends a verified third-party Steam node to an active
     * local profile entity inside an isolated writing transaction block.
     *
     * @param username the targeted local account identity context
     * @param request  context package containing the verified external tracking platform identifier
     * @throws RuntimeException if the user account does not exist or downstream remote API pipes fail
     */
    @Override
    @Transactional
    public void linkSteamProfile(String username, LinkSteamRequest request) {
        log.info("Starting Steam linking process for user: {} with Steam ID: {}", username, request.steamId());

        SteamLogin steamLogin = steamLoginRepository.findByName(username)
                .orElseThrow(() -> new RuntimeException("User account not found: " + username));

        try {
            SteamUser steamUser = ingestSteamProfileData(request.steamId());
            steamLogin.setSteamUser(steamUser);
            steamLoginRepository.save(steamLogin);
            log.info("Linked Steam profile to user account: {}", username);
        } catch (Exception e) {
            log.error("Error linking steam profile for user: {}", username, e);
            throw new RuntimeException("Failed to link Steam profile: " + e.getMessage(), e);
        }
    }

    /**
     * {@inheritDoc}
     * <p>
     * Evaluates security input parameters against persistent cryptographic records.
     * Performs safely optimized read-only operations to assemble presentation-ready view dashboards.
     *
     * @param request security credential challenge payload containing identity keys and raw credentials
     * @return an {@link Optional} container holding the compiled frontend dashboard snapshot matrix on success
     */
    @Override
    @Transactional(readOnly = true)
    public Optional<UserInfoDto> login(LoginRequest request) {
        log.info("Attempting login authentication for user: {}", request.username());

        Optional<SteamLogin> loginOpt = steamLoginRepository.findByName(request.username());
        if (loginOpt.isEmpty()) {
            log.warn("Login failed: Username '{}' not found", request.username());
            return Optional.empty();
        }

        SteamLogin steamLogin = loginOpt.get();

        log.info("Database Hash: {} (Length: {})", steamLogin.getHashedPassword(), steamLogin.getHashedPassword().length());
        if (!hashingService.matches(request.password(), steamLogin.getHashedPassword())) {
            log.warn("Login failed: Incorrect password for user '{}'", request.username());
            return Optional.empty();
        }

        log.info("User '{}' authenticated successfully", request.username());
        return enhancedSteamDataService.getUserInfo(request.username());
    }

    /**
     * Encapsulates low-level data transformation sequences with external components.
     * Pulls public profile metadata summaries alongside targeted digital library items
     * via sequential network boundaries, committing the resultant data stream locally.
     *
     * @param steamId the external system string tracking token mapping the target user profile
     * @return a normalized, fully initialized, and persisted {@link SteamUser} model entity
     * @throws IllegalArgumentException if the outbound validation parameters cannot resolve an existing profile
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