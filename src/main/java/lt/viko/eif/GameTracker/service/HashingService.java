package lt.viko.eif.GameTracker.service;

/**
 * Service contract outlining secure cryptographic operations for sensitive user credentials.
 * <p>
 * Satisfies the Dependency Inversion Principle (DIP) by allowing consuming security layers
 * to depend on hashing abstractions rather than fixed, concrete encryption algorithms.
 * </p>
 *
 * @author GameTracker Team
 * @version 2.1
 */
public interface HashingService {

    /**
     * Transforms a plain-text password sequence into a secure, irreversible cryptographic hash.
     *
     * @param plainTextPassword the raw unencrypted password string context
     * @return the safely encoded cryptographic password string
     * @throws IllegalArgumentException if the provided plain-text password string is null or blank
     */
    String hashPassword(String plainTextPassword);

    /**
     * Evaluates a raw plain-text password challenge against an active stored cryptographic hash.
     *
     * @param plainTextPassword the raw string challenge input to evaluate
     * @param hashedPassword    the trusted stored cryptographic hash to check against
     * @return true if the credentials challenge matches successfully, false otherwise
     */
    boolean matches(String plainTextPassword, String hashedPassword);
}