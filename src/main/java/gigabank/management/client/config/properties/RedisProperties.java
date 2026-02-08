package gigabank.management.client.config.properties;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * Класс с зависимостями для работы с Redis
 */
@Component
public record RedisProperties(
        @Value("${spring.data.redis.host}")
        String host,
        @Value("${spring.data.redis.port}")
        Integer port,
        @Value("${myapp.redis.client_cache_name}")
        String cacheName,
        @Value("${myapp.redis.ClientTTLInMinutes}")
        Integer clientCacheDurationInMinutes
) {}