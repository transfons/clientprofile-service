package gigabank.management.client.dto;

import jakarta.validation.constraints.NotNull;
import org.springframework.validation.annotation.Validated;

/**
 * DTO-класс для GET-запросов
 */
@Validated
public record ClientGetRequestDto(
        @NotNull
        Long id,
        String firstName,
        String lastName,
        String phone,
        String email
) {}
