package lt.viko.eif.GameTracker.service;

import lt.viko.eif.GameTracker.dto.GameDto;
import lt.viko.eif.GameTracker.dto.OwnedGameDto;
import lt.viko.eif.GameTracker.dto.SteamDtos;
import lt.viko.eif.GameTracker.dto.UserInfoDto;

import java.util.List;
import java.util.Optional;

/**
 * Service interface for gathering, aggregating, and augmenting Steam user profiles and game metadata matrices.
 * Links local persistence caches with remote external fallback lookup engines.
 *
 * @author GameTracker Team
 * @version 2.2
 */
public interface EnhancedSteamDataService {

    /**
     * Resolves localized aggregated application profiles containing account nodes and linked friend clusters.
     *
     * @param username the local tracking application security name reference look-up key
     * @return an {@link Optional} describing the composite display metrics model on success
     */
    Optional<UserInfoDto> getUserInfo(String username);

    /**
     * Resolves third-party user platform details, querying local indices before hitting live endpoints.
     *
     * @param steamId64 the unmapped external alphanumeric tracking configuration identifier parameter
     * @return an {@link Optional} containing verified third-party account snapshots on success
     */
    Optional<SteamDtos.SteamUserDto> getSteamUser(String steamId64);

    /**
     * Assembles comprehensive data specifications, global achievements profiles, and market details for a title.
     *
     * @param appId the physical index registration number tracking lookup metrics
     * @return an {@link Optional} containing fully hydrated data visualization snapshots on success
     */
    Optional<GameDto> getGame(Integer appId);

    /**
     * Resolves software ownership logs associated with an external user identity sequence.
     *
     * @param steamId64 external unique tracking index sequence parameter matching look-ups
     * @return list structures compiling owned game metadata details
     */
    List<OwnedGameDto> getOwnedGames(String steamId64);
}