package be.kdg.banditgames;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;

@SpringBootTest
@Import(TestContainersConfig.class)
class BanditGamesModulithAppTests {

    @Test
    void contextLoads() {
    }

}
