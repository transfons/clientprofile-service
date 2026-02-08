package gigabank.management.client.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import gigabank.management.client.config.properties.RedisProperties;
import gigabank.management.client.dto.ClientResponseDto;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.CacheManager;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.cache.RedisCacheConfiguration;
import org.springframework.data.redis.cache.RedisCacheManager;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.connection.RedisStandaloneConfiguration;
import org.springframework.data.redis.connection.lettuce.LettuceConnectionFactory;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.serializer.Jackson2JsonRedisSerializer;
import org.springframework.data.redis.serializer.RedisSerializationContext;
import org.springframework.data.redis.serializer.StringRedisSerializer;

import java.time.Duration;
import java.util.HashMap;
import java.util.Map;

/**
 * Конфигурационный класс для работы с Redis
 */
@Configuration
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class RedisConfig {

    private final RedisProperties redisProperties;
    private final ObjectMapper objectMapper;

    /**
     * Создание бина redisConnectionFactory, в который передаются настройки для работы с redis
     * @return возвращает бин
     */
    @Bean
    public RedisConnectionFactory redisConnectionFactory() {
        RedisStandaloneConfiguration config = new RedisStandaloneConfiguration();
        config.setHostName(redisProperties.host());
        config.setPort(redisProperties.port());
        return new LettuceConnectionFactory(config);
    }

    /**
     * Создание бина redisTemplate, который будет взаимодействовать с redis базой данных
     * @return возвращает бин
     */
    @Bean
    public RedisTemplate<String, Object> redisTemplate() {
        RedisTemplate<String, Object> template = new RedisTemplate<>();
        template.setConnectionFactory(redisConnectionFactory());
        template.setKeySerializer(new StringRedisSerializer());

        Jackson2JsonRedisSerializer<ClientResponseDto> serializer =
                new Jackson2JsonRedisSerializer<>(objectMapper, ClientResponseDto.class);
        template.setValueSerializer(serializer);

        template.afterPropertiesSet();
        return template;
    }

    /**
     * Создание бина cacheManager, в котором настраивается сам кэш redis и его длительность
     * @param connectionFactory бин с настройками подключения
     * @return возвращает бин
     */
    @Bean
    public CacheManager cacheManager(RedisConnectionFactory connectionFactory) {
        Jackson2JsonRedisSerializer<ClientResponseDto> serializer =
                new Jackson2JsonRedisSerializer<>(objectMapper, ClientResponseDto.class);

        RedisCacheConfiguration defaultConfig = RedisCacheConfiguration.defaultCacheConfig()
                .entryTtl(Duration.ofMinutes(5))
                .serializeValuesWith(RedisSerializationContext.SerializationPair.fromSerializer(serializer));

        Map<String, RedisCacheConfiguration> cacheConfigs = new HashMap<>();
        cacheConfigs.put(redisProperties.cacheName(), defaultConfig.entryTtl(
                Duration.ofMinutes(redisProperties.clientCacheDurationInMinutes())));

        return RedisCacheManager.builder(connectionFactory)
                .cacheDefaults(defaultConfig)
                .withInitialCacheConfigurations(cacheConfigs)
                .build();
    }
}
