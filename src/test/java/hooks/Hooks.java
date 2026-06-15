
package hooks;

import io.cucumber.java.Before;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.annotation.Rollback;
import org.springframework.transaction.annotation.Transactional;
import lt.viko.eif.GameTracker.repository.SteamLoginRepository;

    @SpringBootTest
    @Transactional
    @Rollback
    public class Hooks {

        @Autowired
        private SteamLoginRepository steamLoginRepository;

        @Before
        public void setup() {
            steamLoginRepository.deleteByNameStartingWith( "test");}
    }