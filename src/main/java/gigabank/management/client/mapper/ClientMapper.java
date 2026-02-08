package gigabank.management.client.mapper;

import gigabank.management.client.dto.ClientPostRequestDto;
import gigabank.management.client.dto.ClientPatchRequestDto;
import gigabank.management.client.dto.ClientResponseDto;
import gigabank.management.client.dto.ClientValidationProperties;
import gigabank.management.client.exception.BadRequestException;
import gigabank.management.client.exception.description.ExceptionDescriptionType;
import gigabank.management.client.model.Client;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.time.ZonedDateTime;

@Component
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class ClientMapper {

    private final ClientValidationProperties clientValidationProperties;

    /**
     * Метод для получения валидного объекта сущности Client из ClientPostRequestDto для записи в базу данных
     * @param clientPostRequestDto DTO-объект для создания клиента
     * @return объект сущность Client
     */
    public Client clientFromPostDto(ClientPostRequestDto clientPostRequestDto) {
        if (clientPostRequestDto.firstName() != null) {
            String firstNameInMethod = clientPostRequestDto.firstName().trim();
            if (firstNameInMethod.length() < clientValidationProperties.firstnameMin()) {
                throw new BadRequestException(
                        ExceptionDescriptionType.BAD_REQUEST_INVALID_DTO_ERROR.getRussianDescription());
            }
        }
        if (clientPostRequestDto.lastName() != null) {
            String lastNameInMethod = clientPostRequestDto.lastName().trim();
            if (lastNameInMethod.length() < clientValidationProperties.lastnameMin()) {
                throw new BadRequestException(
                        ExceptionDescriptionType.BAD_REQUEST_INVALID_DTO_ERROR.getRussianDescription());
            }
        }
        if (clientPostRequestDto.phone() != null) {
            String phoneInMethod = clientPostRequestDto.phone().trim();
            if (phoneInMethod.isBlank()
                    || phoneInMethod.length() < clientValidationProperties.phoneMin()) {
                throw new BadRequestException(
                        ExceptionDescriptionType.BAD_REQUEST_INVALID_DTO_ERROR.getRussianDescription());

            }
        }
        if (clientPostRequestDto.email() != null) {
            String emailInMethod = clientPostRequestDto.email().trim();
            if (emailInMethod.isBlank()
                    || emailInMethod.length() < clientValidationProperties.emailMin()) {
                throw new BadRequestException(
                        ExceptionDescriptionType.BAD_REQUEST_INVALID_DTO_ERROR.getRussianDescription());
            }
        }
        return Client.builder()
                .firstName(clientPostRequestDto.firstName())
                .lastName(clientPostRequestDto.lastName())
                .phone(clientPostRequestDto.phone())
                .email(clientPostRequestDto.email())
                .build();
    }

    /**
     * Метод для получения валидного объекта сущности Client из ClientPatchRequestDto для записи в базу данных
     * @param clientPatchRequestDto DTO-объект клиента для обновления
     * @return объект сущность Client
     */
    public Client clientFromPatchDto(ClientPatchRequestDto clientPatchRequestDto, Client client) {

        if (clientPatchRequestDto.firstName() != null) {
            String firstNameInMethod = clientPatchRequestDto.firstName().trim();
            if (firstNameInMethod.length() < clientValidationProperties.firstnameMin()) {
                throw new BadRequestException(
                        ExceptionDescriptionType.BAD_REQUEST_INVALID_DTO_ERROR.getRussianDescription());
            }
            client.setFirstName(firstNameInMethod);
        }
        if (clientPatchRequestDto.lastName() != null) {
            String lastNameInMethod = clientPatchRequestDto.lastName().trim();
            if (lastNameInMethod.length() < clientValidationProperties.lastnameMin()) {
                throw new BadRequestException(
                        ExceptionDescriptionType.BAD_REQUEST_INVALID_DTO_ERROR.getRussianDescription());
            }
            client.setLastName(lastNameInMethod);
        }
        if (clientPatchRequestDto.phone() != null) {
            String phoneInMethod = clientPatchRequestDto.phone().trim();
            if (phoneInMethod.isBlank()
                    || phoneInMethod.length() < clientValidationProperties.phoneMin()) {
                throw new BadRequestException(
                        ExceptionDescriptionType.BAD_REQUEST_INVALID_DTO_ERROR.getRussianDescription());
            }
            client.setPhone(phoneInMethod);
        }
        if (clientPatchRequestDto.email() != null) {
            String emailInMethod = clientPatchRequestDto.email().trim();
            if (emailInMethod.isBlank()
                    || emailInMethod.length() < clientValidationProperties.emailMin()) {
                throw new BadRequestException(
                        ExceptionDescriptionType.BAD_REQUEST_INVALID_DTO_ERROR.getRussianDescription());
            }
            client.setEmail(emailInMethod);
        }
        client.setUpdatedAt(ZonedDateTime.now());
        return client;
    }

    /**
     * Метод для получения DTO-объект из объекта сущности Client
     * @param client объект сущности клиента
     * @return DTO-объект ClientResponseDto
     */
    public ClientResponseDto responseDtoFromClient(Client client) {
        return ClientResponseDto.builder()
                .id(client.getClientId())
                .firstName(client.getFirstName())
                .lastName(client.getLastName())
                .phone(client.getPhone())
                .email(client.getEmail())
                .build();
    }
}
