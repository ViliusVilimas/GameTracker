package lt.viko.eif.GameTracker.service;

import lt.viko.eif.GameTracker.dto.UserInfoDto;
import lt.viko.eif.GameTracker.dto.UserRequestDtos;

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
     * @param request data payload containing the unique identity handle, security pass
     * phrase, and an optional external platform tracking identifier
     * @throws IllegalArgumentException if the chosen username is already allocated or if steam sync validation fails
     */
    void register(UserRequestDtos.RegistrationRequest request);

    /**
     * Binds an unlinked, existing local application account to a validated external Steam profile node.
     *
     * @param username the targeted local account identity context
     * @param request  context package containing the verified external tracking platform identifier
     * @throws RuntimeException if the local identity cannot be found, or downstream data extraction throws an error
     */
    void linkSteamProfile(String username, UserRequestDtos.LinkSteamRequest request);

    /**
     * Authenticates plain-text credentials against stored verification tokens.
     * On success, builds a localized snapshot for UI presentation rendering.
     *
     * @param request security credential challenge payload containing identity keys and raw credentials
     * @return an {@link Optional} containing the compiled frontend model dashboard data on success
     */
    Optional<UserInfoDto> login(UserRequestDtos.LoginRequest request);
}