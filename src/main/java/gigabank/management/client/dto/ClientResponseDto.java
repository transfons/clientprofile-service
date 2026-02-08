package gigabank.management.client.dto;

import lombok.Builder;

/**
 * DTO-класс для отправки ответа на REST-запросы
 */
@Builder
public record ClientResponseDto(
        Long id,
        String firstName,
        String lastName,
        String phone,
        String email
) {}