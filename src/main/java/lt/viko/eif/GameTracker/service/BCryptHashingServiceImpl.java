package lt.viko.eif.GameTracker.service;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Component;

/**
 * Concrete implementation of the hashing framework using the adaptive BCrypt key-derivation function.
 * Implements a configurable workload factor ensuring resilience against brute-force attacks.
 *
 * @author GameTracker Team
 * @version 2.1
 */
@Component
public class BCryptHashingServiceImpl implements HashingService {

    private final BCryptPasswordEncoder passwordEncoder;

    /**
     * Initializes the encoder using default computational complexity rounds (strength 10).
     */
    public BCryptHashingServiceImpl() {
        this.passwordEncoder = new BCryptPasswordEncoder();
    }

    @Override
    public String hashPassword(String plainTextPassword) {
        if (plainTextPassword == null || plainTextPassword.isBlank()) {
            throw new IllegalArgumentException("Password validation failure: Input value cannot be null or empty.");
        }
        return passwordEncoder.encode(plainTextPassword);
    }

    @Override
    public boolean matches(String plainTextPassword, String hashedPassword) {
        return passwordEncoder.matches(plainTextPassword, hashedPassword);
    }
}