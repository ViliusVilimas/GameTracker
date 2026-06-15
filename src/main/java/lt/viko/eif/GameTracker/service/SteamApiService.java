package lt.viko.eif.GameTracker.service;

import lt.viko.eif.GameTracker.dto.GameAchievementsDto;
import lt.viko.eif.GameTracker.dto.SteamDtos;
import java.util.Optional;

/**
 * High-level contract detailing communication gateways to remote outbound Steam Web API endpoints.
 * <p>
 * Abides by the Dependency Inversion Principle (DIP), allowing consuming services to interact
 * with abstractions rather than concrete HTTP client transport layers.
 * </p>
 *
 * @author GameTracker Team
 * @version 2.1
 */
public interface SteamApiService {

    /**
     * Fetches public profile metadata updates for a unique 64-bit Steam user identity string.
     *
     * @param steamId unique string identifying the target individual profile
     * @return an {@link Optional} containing user payload mappings matching profile states
     */
    Optional<SteamDtos.SteamUserDto> getPlayerSummaries(String steamId);

    /**
     * Pulls collections containing metrics regarding application records owned by target users.
     *
     * @param steamId          unique string identifying an individual account
     * @param includeAppInfo   flag signaling whether extended visual game data should populate fields
     * @param includeFreeGames flag declaring whether free application entries appear within returned arrays
     * @return an {@link Optional} envelope containing games owned by the queried user
     */
    Optional<SteamDtos.OwnedGamesRoot> getOwnedGames(String steamId, boolean includeAppInfo, boolean includeFreeGames);

    /**
     * Requests collections identifying recent application usage listings matching targeted users.
     *
     * @param steamId unique identification string targeting an account profile state
     * @param count   optional capping parameter enforcing numeric constraints over collection slice depths
     * @return an {@link Optional} containing historic metadata tracking recent game execution runs
     */
    Optional<SteamDtos.RecentlyPlayedRoot> getRecentlyPlayedGames(String steamId, Integer count);

    /**
     * Pulls globally recorded achievement system ratio stats tracking game milestones across user populations.
     *
     * @param appId unique identifier tracking target system games
     * @return an {@link Optional} containing percent distribution analytics tracking system global metrics
     */
    Optional<SteamDtos.GlobalAchievementsRoot> getGlobalAchievementPercentagesForApp(String appId);

    /**
     * Queries and resolves comprehensive relational mappings of targeted user completion states
     * against game tracking milestones.
     *
     * @param appId    unique game entity application ID
     * @param steamId  target system profile identification index
     * @param language contextual regional locale key tag utilized during translation lookup strategies
     * @return an {@link Optional} mapping representation detailing overall structural game tracking progress values
     */
    Optional<GameAchievementsDto> getUserAchievements(String appId, String steamId, String language);

    /**
     * Downloads structural technical specification manifests detailing full naming schemas and static localization mappings.
     *
     * @param appId    the unique game identifier string targeting lookup structures
     * @param language the localization code targeting regional language conversions
     * @return an {@link Optional} JSON text string content representation capturing application configurations
     */
    Optional<String> getGameSchema(String appId, String language);
}