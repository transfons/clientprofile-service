package gigabank.management.client.config.properties;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Класс с зависимостями для работы с Kafka
 */
@ConfigurationProperties("myapp.kafka.topics")
public record KafkaProducerProperties(
    String clients,
    String errors,
    Integer outboxLimit
) {}