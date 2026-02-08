package gigabank.management.client.exception.description;

/**
 * enum класс с описаниями под кастомные исключения
 */
public enum ExceptionDescriptionType {

    BAD_REQUEST_JSON_PROCESSING_ERROR,

    BAD_REQUEST_INVALID_DTO_ERROR,

    UNAUTHORIZED_INVALID_JWT_TOKEN,

    FORBIDDEN_NOT_ENOUGH_RIGHTS,
    
    DATA_INTEGRITY_VIOLATION_DESCRIPTION,

    NOT_FOUND_CLIENT;

    public String getRussianDescription() {
        return switch(this) {
            case BAD_REQUEST_JSON_PROCESSING_ERROR -> "Ошибка при обработке данных";
            case BAD_REQUEST_INVALID_DTO_ERROR -> "Невалидные данные клиента";
            case UNAUTHORIZED_INVALID_JWT_TOKEN -> "Невалидные данные авторизации";
            case FORBIDDEN_NOT_ENOUGH_RIGHTS -> "Недостаточно прав для выполнения запроса";
            case DATA_INTEGRITY_VIOLATION_DESCRIPTION -> "Введенный номер телефона или email уже используются";
            case NOT_FOUND_CLIENT -> "Пользователь с id = %d не найден";
        };
    }
}
