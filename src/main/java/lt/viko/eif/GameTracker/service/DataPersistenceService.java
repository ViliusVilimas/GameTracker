package lt.viko.eif.GameTracker.service;

import lt.viko.eif.GameTracker.dto.SteamDtos;
import lt.viko.eif.GameTracker.entity.Game;
import lt.viko.eif.GameTracker.entity.SteamUser;
import java.util.List;

/**
 * Service contract outlining write-centric transactional database persistence rules for downstream entities.
 *
 * @author GameTracker Team
 * @version 2.2
 */
public interface DataPersistenceService {

    /**
     * Persists or updates basic personal data profile characteristics from a remote Steam profile response record.
     *
     * @param playerData the structural telemetry data transfer object sourced directly from Steam Web API components
     * @return the managed database-persisted {@link SteamUser} instance record
     */
    SteamUser saveSteamUser(SteamDtos.SteamUserDto playerData);

    /**
     * Persists or updates comprehensive analytical marketplace parameters derived from external SteamSpy metadata.
     *
     * @param appId       the unique game identifier context sequence tracking lookups
     * @param gameDetails the structured statistical properties DTO sourced from SteamSpy engines
     * @return the managed database-persisted {@link Game} instance record
     */
    Game saveGame(Integer appId, SteamDtos.SteamSpyGameDetailsDto gameDetails);

    /**
     * Persist basic identity information fields tracking title nomenclature and underlying asset icons.
     *
     * @param appId       the core software catalog entry lookup identification sequence key
     * @param name        the string representation of the target game title
     * @param imgIconUrl  the absolute URL referencing individual small thumbnail icons
     * @param imgLogoUrl  the absolute URL pointing to wide landscape splash imagery
     * @return the localized managed database-persisted {@link Game} record
     */
    Game saveGameBasic(Integer appId, String name, String imgIconUrl, String imgLogoUrl);

    /**
     * Parses and binds item list records detailing gaming catalog matrices currently owned by an individual profile.
     *
     * @param steamUser      the validated local user account parent record context
     * @param ownedGamesData the catalog items collection list tracking playtime data logs
     */
    void saveOwnedGames(SteamUser steamUser, List<SteamDtos.OwnedGame> ownedGamesData);

    /**
     * Processes global achievement rarity indexes by cross-referencing parent titles and calculating relative percentages.
     *
     * @param appId        the physical software target identification parameters index
     * @param achievements list data items detailing verified operational achievement percentages mappings
     */
    void saveGlobalAchievements(Integer appId, List<SteamDtos.AchievementPercentage> achievements);

    /**
     * Maps, sanitizes, and links descriptive external category classifications to a specified game context.
     * If a given category structure does not exist locally, it will be transparently created.
     *
     * @param game          the target managed {@link Game} entity instance context
     * @param categoryNames a listing of plaintext category descriptive names to sync
     */
    void saveGameCategories(Game game, List<String> categoryNames);
}