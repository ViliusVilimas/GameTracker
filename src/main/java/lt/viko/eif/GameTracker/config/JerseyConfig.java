package lt.viko.eif.GameTracker.config;

import jakarta.ws.rs.ext.ExceptionMapper;
import lt.viko.eif.GameTracker.controller.SteamSpyApiController;
import org.glassfish.jersey.server.ResourceConfig;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.stereotype.Component;
import lt.viko.eif.GameTracker.controller.SteamApiController;

@Component
@EnableCaching
public class JerseyConfig extends ResourceConfig {
    public JerseyConfig() {
        register(SteamApiController.class);
        register(CorsFilter.class);
        register(SteamSpyApiController.class);
    }
}