package gigabank.management.client.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Size;
import org.springframework.validation.annotation.Validated;

/**
 * DTO-класс для PATCH-запросов
 */
@Validated
public record ClientPatchRequestDto(
        @Size(min = 2, max = 50, message = "Данное имя слишком мало или слишком велико")
        String firstName,
        @Size(min = 2, max = 50, message = "Данная фамилия слишком мала или слишком велика")
        String lastName,
        @Size(min = 6, max = 30, message = "Данный номер телефона слишком мал или слишком велик")
        String phone,
        @Email
        @Size(min = 10, max = 80, message = "Данный email слишком мал или слишком велик")
        String email
) {}
