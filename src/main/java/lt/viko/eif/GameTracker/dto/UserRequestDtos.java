package lt.viko.eif.GameTracker.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public class UserRequestDtos {

    public record RegistrationRequest(
            @NotBlank(message = "Username cannot be empty")
            @Size(max = 30, message = "Username must be a maximum of 30 characters")
            String username,

            @NotBlank(message = "Password cannot be empty")
            @Size(min = 8, max = 30, message = "Password must be between 8 and 30 characters")
            String password,

            @Pattern(regexp = "^$|^\\d{17}$", message = "Steam ID must be exactly 17 digits long and contain only numbers")
            String steamId
    ) {}

    public record LoginRequest(
            @NotBlank(message = "Username cannot be empty")
            String username,

            @NotBlank(message = "Password cannot be empty")
            String password
    ) {}
    public record LinkSteamRequest(
            @NotBlank(message = "Steam ID cannot be empty")
            @Pattern(regexp = "^\\d{17}$", message = "Steam ID must be exactly 17 digits long and contain only numbers")
            String steamId
    ) {}
}