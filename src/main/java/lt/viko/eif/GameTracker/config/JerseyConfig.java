package lt.viko.eif.GameTracker.config;

import jakarta.ws.rs.ext.ExceptionMapper;
import lt.viko.eif.GameTracker.controller.GameController;
import lt.viko.eif.GameTracker.controller.SteamSpyApiController;
import lt.viko.eif.GameTracker.controller.UserController;
import lt.viko.eif.GameTracker.service.DataPersistenceService;
import lt.viko.eif.GameTracker.service.EnhancedSteamDataService;
import lt.viko.eif.GameTracker.service.HashingService;
import lt.viko.eif.GameTracker.service.UserAccountService;
import org.glassfish.jersey.server.ResourceConfig;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.stereotype.Component;
import lt.viko.eif.GameTracker.controller.SteamApiController;

@Component
@EnableCaching
public class JerseyConfig extends ResourceConfig {
    public JerseyConfig() {
        // Filter
        register(CorsFilter.class);

        // Registers
        register(SteamApiController.class);
        register(SteamSpyApiController.class);
        register(GameController.class);
        register(UserController.class);

        //Services
        register(DataPersistenceService.class);
        register(EnhancedSteamDataService.class);
        register(HashingService.class);
        register(UserAccountService.class);
    }
}