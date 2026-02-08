package gigabank.management.client.service.jwt;

import gigabank.management.client.exception.AuthorizationException;
import gigabank.management.client.exception.description.ExceptionDescriptionType;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Date;
import java.util.List;
import java.util.Set;

/**
 * Сервис с настроенной работой над JWT токенами
 */
@Service
public class JwtService {

    private final SecretKey key;
    private final long accessTtlMinutes;

    public JwtService(
            @Value("${myapp.jwt.secret}") String secret,
            @Value("${myapp.jwt.access-ttl-minutes}") long accessTtlMinutes
    ) {
        this.key = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
        this.accessTtlMinutes = accessTtlMinutes;
    }

    /**
     * Метод для генерации JWT токена ради тестирования работы сервиса
     * @param role роль для генерации токена
     * @return JWT токен
     */
    //Закомментить Profile для тестов сервиса ручками
    @Profile("test")
    public String generateAccessToken(Role role) {
        Instant now = Instant.now();
        Instant exp = now.plusSeconds(accessTtlMinutes * 60);

        return Jwts.builder()
                .claim("roles", Set.of(role.name()))
                .issuedAt(Date.from(now))
                .expiration(Date.from(exp))
                .signWith(key)
                .compact();
    }

    /**
     * Метод для получения ролей из JWT токена, переданного извне
     * @param token JWT токен
     * @return роли, переданные в токене
     */
    public JwtPrincipal parse(String token) {
        try {
            var claims = Jwts.parser().verifyWith(key).build()
                    .parseSignedClaims(token).getPayload();

            @SuppressWarnings("unchecked")
            Set<String> roles = Set.copyOf((List<String>) claims.get("roles"));

            return new JwtPrincipal(roles);

        } catch (Exception e) {
            throw new AuthorizationException(
                    ExceptionDescriptionType.UNAUTHORIZED_INVALID_JWT_TOKEN.getRussianDescription());
        }
    }
}
