package hooks;

import io.cucumber.spring.CucumberContextConfiguration;
import org.springframework.boot.test.context.SpringBootTest;
import lt.viko.eif.GameTracker.GameTrackerApplication;

@CucumberContextConfiguration
@SpringBootTest(classes = GameTrackerApplication.class)
public class CucumberSpringConfiguration {
}