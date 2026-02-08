package gigabank.management.client.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.springframework.validation.annotation.Validated;

/**
 * DTO-класс для POST-запросов
 */
@Validated
public record ClientPostRequestDto(
        @NotNull
        Long authUserId,
        @NotBlank
        @Size(min = 2, max = 50, message = "Данное имя слишком мало или слишком велико")
        String firstName,
        @NotBlank
        @Size(min = 2, max = 50, message = "Данная фамилия слишком мала или слишком велика")
        String lastName,
        @Size(min = 6, max = 30, message = "Данный номер телефона слишком мал или слишком велик")
        String phone,
        @Email(message = "Введен невалидный email")
        @Size(min = 10, max = 80, message = "Данный email слишком мал или слишком велик")
        String email
) {}