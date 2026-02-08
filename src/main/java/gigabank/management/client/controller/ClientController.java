package gigabank.management.client.controller;

import gigabank.management.client.dto.ClientGetRequestDto;
import gigabank.management.client.dto.ClientPatchRequestDto;
import gigabank.management.client.dto.ClientPostRequestDto;
import gigabank.management.client.dto.ClientResponseDto;
import gigabank.management.client.service.ClientService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.DeleteMapping;

import java.util.List;

/**
 * REST Контроллер для работы с клиентами
 */
@Slf4j
@Validated
@RestController
@RequestMapping("/clients")
@RequiredArgsConstructor(onConstructor_ = @Autowired)
@Tag(name = "Client Controller", description = "Операции для работы с клиентами")
public class ClientController {

    private final ClientService clientService;

    @PostMapping
    @Operation(summary = "Создание нового клиента")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Клиент создан"),
            @ApiResponse(responseCode = "400", description = "Недопустимо маленькие параметры для создания клиента"),
            @ApiResponse(responseCode = "401", description = "Ошибка авторизации"),
            @ApiResponse(responseCode = "403", description = "Недопустимые данные для создания клиента в базе данных")
    })
    public ResponseEntity<ClientResponseDto> createClient(
            @Valid @RequestBody ClientPostRequestDto clientPostRequestDto) {
        log.trace("Получен запрос на создание пользователя");
        return ResponseEntity.status(HttpStatus.CREATED).body(clientService.create(clientPostRequestDto));
    }

    @PatchMapping("/{clientId}")
    @Operation(summary = "Обновление клиента")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Клиент обновлен"),
            @ApiResponse(responseCode = "400", description = "Недопустимо маленькие параметры для обновления клиента"),
            @ApiResponse(responseCode = "401", description = "Ошибка авторизации"),
            @ApiResponse(responseCode = "403", description = "Недопустимые данные для обновления клиента в базе данных"),
            @ApiResponse(responseCode = "404", description = "Клиент не найден")
    })
    public ResponseEntity<ClientResponseDto> updateClient(
            @PathVariable Long clientId,
            @Valid @RequestBody ClientPatchRequestDto clientPatchRequestDto) {
        log.trace(String.format("Получен запрос на обновление пользователя с id: %d", clientId));
        return ResponseEntity.status(HttpStatus.OK).body(clientService.update(clientPatchRequestDto, clientId));
    }

    @GetMapping("/{clientId}")
    @Operation(summary = "Получение клиента по ID")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Клиент получен"),
            @ApiResponse(responseCode = "401", description = "Ошибка авторизации"),
            @ApiResponse(responseCode = "404", description = "Клиент не найден")
    })
    public ResponseEntity<ClientResponseDto> getClientById(
            @PathVariable Long clientId) {
        log.trace(String.format("Получен запрос на получение пользователя с id: %d", clientId));
        return ResponseEntity.status(HttpStatus.OK).body(clientService.findById(clientId));
    }

    @GetMapping("/me")
    @Operation(summary = "Получение клиента по информации пользователя из тела запроса")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Клиент получен"),
            @ApiResponse(responseCode = "401", description = "Ошибка авторизации"),
            @ApiResponse(responseCode = "404", description = "Клиент не найден")
    })
    public ResponseEntity<ClientResponseDto> getClientByDtoData(
            @Valid @RequestBody ClientGetRequestDto clientGetRequestDto) {
        log.trace("Получен запрос на получение пользователя по переданным в DTO-объекте данным");
        ClientResponseDto responseDto = clientService.findById(clientGetRequestDto.id());
        //Здесь ниже будет логика проверки полей на равенство если нужно,
        // в сервисе это сделать будет нельзя ибо тогда кеширование не будет работать
        // (cacheable не работает если вызывать в сервисе некешируемым методом кешируемый)
        return ResponseEntity.status(HttpStatus.OK).body(responseDto);
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Получение списка клиентов")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Клиенты получены"),
            @ApiResponse(responseCode = "401", description = "Ошибка авторизации")
    })
    public ResponseEntity<List<ClientResponseDto>> getClientByPagind(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        log.trace("Получен запрос на получение списка пользователей");
        Pageable pageable = PageRequest.of(page, size);
        return ResponseEntity.status(HttpStatus.OK).body(clientService.findAll(pageable));
    }

    @DeleteMapping("{clientId}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Удаление клиента по ID")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Клиент удален"),
            @ApiResponse(responseCode = "401", description = "Ошибка авторизации")
    })
    public ResponseEntity<Void> deleteClientById(
            @PathVariable Long clientId) {
        log.trace(String.format("Получен запрос на удаление пользователя с id: %d", clientId));
        clientService.deleteById(clientId);
        return ResponseEntity.status(HttpStatus.OK).build();
    }
}
