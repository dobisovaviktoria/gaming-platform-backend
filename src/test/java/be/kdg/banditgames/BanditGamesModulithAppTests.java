package be.kdg.banditgames;

import be.kdg.banditgames.config.TestConfig;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

@SpringBootTest(classes = {BanditGamesModulithApp.class, TestConfig.class})
@ActiveProfiles("test")
class BanditGamesModulithAppTests {

    @Test
    void contextLoads() {
    }

}
