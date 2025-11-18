package be.kdg.banditgames.testControllerDelete;

import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class TestController {

    @GetMapping("/public")
    public String publicEndpoint() {
        return "This is public – no login needed";
    }

    @GetMapping("/private")
    public String privateEndpoint(Authentication auth) {
        return "Hello " + auth.getName() + "! You are authenticated!";
    }
}
