package gigabank.management.client.controller;

//Контроллер для тестов руками

/*
import gigabank.management.client.service.jwt.JwtService;
import gigabank.management.client.service.jwt.Role;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/jwt")
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class JwtController {

    private final JwtService jwtService;

    @GetMapping("/generate")
    public Map<String, String> generateJwtTokens() {
        return Map.of(
                "user", jwtService.generateAccessToken(Role.USER),
                "admin", jwtService.generateAccessToken(Role.ADMIN)
        );
    }
}*/