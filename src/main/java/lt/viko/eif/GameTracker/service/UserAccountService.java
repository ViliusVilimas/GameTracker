package lt.viko.eif.GameTracker.service;

import lt.viko.eif.GameTracker.dto.UserInfoDto;
import java.util.Optional;

/**
 * Business boundary managing authorization pipelines, user lifecycle registration,
 * identity verification, and third-party platform sync profile linkage.
 *
 * @author GameTracker Team
 * @version 2.1
 */
public interface UserAccountService {

    /**
     * Registers a new user application profile within the local security system.
     * Dynamically handles optional integration with an external Steam identification index.
     *
     * @param username unique identity handle choosing by the user
     * @param password plain-text security pass phrase to be hashed
     * @param steamId  optional external platform identification parameter sequence
     * @throws IllegalArgumentException if the chosen username is already allocated or if steam sync validation fails
     */
    void register(String username, String password, String steamId);

    /**
     * Binds an unlinked, existing local application account to a validated external Steam profile node.
     *
     * @param username the targeted local account identity context
     * @param steamId  the verified external tracking platform identifier
     * @throws RuntimeException if the local identity cannot be found, or downstream data extraction throws an error
     */
    void linkSteamProfile(String username, String steamId);

    /**
     * Authenticates plain-text credentials against stored verification tokens.
     * On success, builds a localized snapshot for UI presentation rendering.
     *
     * @param username security registration identifier
     * @param password raw credential challenge input
     * @return an {@link Optional} containing the compiled frontend model dashboard data on success
     */
    Optional<UserInfoDto> login(String username, String password);
}