package lt.viko.eif.GameTracker.config;

import org.glassfish.jersey.server.ResourceConfig;
import org.springframework.stereotype.Component;
import lt.viko.eif.GameTracker.controller.SteamApiController;

@Component
public class JerseyConfig extends ResourceConfig {
    public JerseyConfig() {
        register(SteamApiController.class);
        register(CorsFilter.class);
    }
}