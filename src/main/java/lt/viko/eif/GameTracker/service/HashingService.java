package lt.viko.eif.GameTracker.service;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class HashingService {

    private final BCryptPasswordEncoder passwordEncoder;

    public HashingService() {
        // Strength defaults to 10, which is a good balance of security and speed
        this.passwordEncoder = new BCryptPasswordEncoder();
    }

    /**
     * Hashes a plain text password using BCrypt.
     */
    public String hashPassword(String plainTextPassword) {
        if (plainTextPassword == null || plainTextPassword.isBlank()) {
            throw new IllegalArgumentException("Password cannot be null or empty");
        }
        return passwordEncoder.encode(plainTextPassword);
    }

    /**
     * Checks if a plain text password matches a previously hashed password.
     * Use this during user authentication.
     */
    public boolean matches(String plainTextPassword, String hashedPassword) {
        return passwordEncoder.matches(plainTextPassword, hashedPassword);
    }
}