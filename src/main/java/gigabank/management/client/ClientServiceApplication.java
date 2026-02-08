package gigabank.management.client;

import gigabank.management.client.config.properties.KafkaProducerProperties;
import gigabank.management.client.dto.ClientValidationProperties;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.kafka.annotation.EnableKafka;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;


@EnableKafka
@EnableCaching
@EnableScheduling
@EnableWebSecurity
@EnableMethodSecurity
@SpringBootApplication
@EnableConfigurationProperties({KafkaProducerProperties.class, ClientValidationProperties.class})
public class ClientServiceApplication {

	public static void main(String[] args) {
		SpringApplication.run(ClientServiceApplication.class, args);
	}
}