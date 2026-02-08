package gigabank.management.client.dto;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties("myapp.validation.client")
public record ClientValidationProperties(
    Integer firstnameMin,
    Integer firstnameMax,
    Integer lastnameMin,
    Integer lastnameMax,
    Integer phoneMin,
    Integer phoneMax,
    Integer emailMin,
    Integer emailMax
) {}
