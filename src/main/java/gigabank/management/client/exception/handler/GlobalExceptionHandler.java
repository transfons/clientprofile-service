package gigabank.management.client.exception.handler;

import gigabank.management.client.exception.AuthorizationException;
import gigabank.management.client.exception.BadRequestException;
import gigabank.management.client.exception.ForbiddenException;
import gigabank.management.client.exception.NotFoundException;
import gigabank.management.client.exception.description.ExceptionDescriptionType;
import gigabank.management.client.service.ClientOutboxService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.HashMap;
import java.util.Map;

/**
 * Класс, который отлавливает возникшие исключения в рамках работы приложения
 * и обрабатывает их с определенным кодом http ответа
 */
@Slf4j
@RestControllerAdvice
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class GlobalExceptionHandler {

    private final ClientOutboxService clientOutboxService;

    /**
     * Метод, который обрабатывает MethodArgumentNotValidException
     * и возвращает сообщение ошибки и код 400
     */
    @ResponseStatus(value = HttpStatus.BAD_REQUEST)
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public Map<String, String> handleValidationExceptions(
            MethodArgumentNotValidException ex) {

        Map<String, String> errors = new HashMap<>();

        ex.getBindingResult().getAllErrors().forEach(error -> {
            if (error instanceof FieldError fieldError) {
                errors.put(fieldError.getField(), error.getDefaultMessage());
            }
        });

        return errors;
    }

    /**
     * Метод, который обрабатывает BadRequestException
     * и возвращает сообщение ошибки и код 400
     */
    @ResponseStatus(value = HttpStatus.BAD_REQUEST)
    @ExceptionHandler(BadRequestException.class)
    public String handleNotValidData(Exception e) {
        log.warn(e.getMessage());
        return e.getMessage();
    }

    /**
     * Метод, который обрабатывает AuthorizationException
     * и возвращает сообщение ошибки и код 401
     */
    @ExceptionHandler(AuthorizationException.class)
    @ResponseStatus(value = HttpStatus.UNAUTHORIZED)
    public String handleUnauthorized(Exception e) {
        log.warn(e.getMessage());
        return e.getMessage();
    }

    /**
     * Метод, который обрабатывает ForbiddenException
     * и возвращает сообщение ошибки и код 403
     */
    @ExceptionHandler(AccessDeniedException.class)
    @ResponseStatus(value = HttpStatus.FORBIDDEN)
    public String handleAccessDenied() {
        log.warn(ExceptionDescriptionType.FORBIDDEN_NOT_ENOUGH_RIGHTS.getRussianDescription());
        return ExceptionDescriptionType.FORBIDDEN_NOT_ENOUGH_RIGHTS.getRussianDescription();
    }

    /**
     * Метод, который обрабатывает ForbiddenException
     * и возвращает сообщение ошибки и код 403
     */
    @ExceptionHandler(ForbiddenException.class)
    @ResponseStatus(value = HttpStatus.FORBIDDEN)
    public String handleForbidden(ForbiddenException e) {
        log.warn(e.getMessage());
        return e.getMessage();
    }

    /**
     * Метод, который обрабатывает DataIntegrityViolationException
     * и возвращает сообщение ошибки и код 403
     */
    @ResponseStatus(value = HttpStatus.FORBIDDEN)
    @ExceptionHandler(DataIntegrityViolationException.class)
    public String handleDataIntegrity() {
        log.warn(ExceptionDescriptionType.DATA_INTEGRITY_VIOLATION_DESCRIPTION.getRussianDescription());
        return ExceptionDescriptionType.DATA_INTEGRITY_VIOLATION_DESCRIPTION.getRussianDescription();
    }

    /**
     * Метод, который обрабатывает NotFoundException исключение
     * и возвращает сообщение ошибки и код 404
     */
    @ExceptionHandler(NotFoundException.class)
    @ResponseStatus(value = HttpStatus.NOT_FOUND)
    public String handleAlreadyExists(NotFoundException e) {
        log.warn(e.getMessage());
        return e.getMessage();
    }

    /**
     * Метод, который обрабатывает исключения, неописанные выше
     * и возвращает сообщение ошибки и код 500
     */
    @ExceptionHandler(Exception.class)
    @ResponseStatus(value = HttpStatus.INTERNAL_SERVER_ERROR)
    public String handleOtherExceptions(Exception e) {
        log.error(e.getMessage());
        clientOutboxService.createMessageWithError(e);
        return e.getMessage();
    }
}
