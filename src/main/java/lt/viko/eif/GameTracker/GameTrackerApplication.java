package lt.viko.eif.GameTracker;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class GameTrackerApplication {

	public static void main(String[] args) {
		SpringApplication.run(GameTrackerApplication.class, args);
	}

}
