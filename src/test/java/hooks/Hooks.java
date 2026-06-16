
package hooks;

import io.cucumber.java.Before;
import io.restassured.RestAssured;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.annotation.Rollback;
import org.springframework.transaction.annotation.Transactional;
import lt.viko.eif.GameTracker.repository.SteamLoginRepository;

    @SpringBootTest
    public class Hooks {

        @Autowired
        private SteamLoginRepository steamLoginRepository;

        @Before
        public void setup() {
            RestAssured.baseURI = "http://localhost:8080";
            steamLoginRepository.deleteByNameStartingWith( "test");
        }
    }