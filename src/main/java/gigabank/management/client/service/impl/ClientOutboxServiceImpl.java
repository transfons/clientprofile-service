package gigabank.management.client.service.impl;

import com.fasterxml.jackson.core.JsonProcessingException;
import gigabank.management.client.exception.BadRequestException;
import gigabank.management.client.exception.description.ExceptionDescriptionType;
import gigabank.management.client.mapper.ClientOutboxMessageMapper;
import gigabank.management.client.model.Client;
import gigabank.management.client.repository.ClientOutboxRepository;
import gigabank.management.client.service.ClientOutboxService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * Реализация интерфейса ClientOutboxService для работы с outbox сообщениями
 */
@Slf4j
@Service
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class ClientOutboxServiceImpl implements ClientOutboxService {

    private final ClientOutboxMessageMapper clientOutboxMessageMapper;
    private final ClientOutboxRepository clientOutboxRepository;

    /**
     * {@InheritDoc}
     */
    @Override
    public void createMessageWithClient(Client client, String operationType) {
        try {
            clientOutboxRepository.save(clientOutboxMessageMapper
                    .createOutboxMessageWithClient(client, operationType));
            log.trace(String.format("Успешное создание outbox %s сообщения по пользователю с id: %d",
                    operationType, client.getClientId()));
        } catch (JsonProcessingException e) {
            log.trace(String.format("Ошибка при создании outbox %s сообщения по пользователю с id: %d",
                    operationType, client.getClientId()));
            throw new BadRequestException(
                    ExceptionDescriptionType.BAD_REQUEST_JSON_PROCESSING_ERROR.getRussianDescription());
        }
    }

    /**
     * {@InheritDoc}
     */
    @Override
    public void createMessageWithError(Exception e) {
        try {
            clientOutboxRepository.save(clientOutboxMessageMapper
                    .createOutboxMessageWithError(e));
            log.trace(String.format("Успешное создание outbox сообщения по ошибке %s",
                    e.getClass()));
        } catch (JsonProcessingException je) {
            log.trace(String.format("Ошибка при создании outbox сообщения по ошибке %s",
                    e.getClass()));
            throw new BadRequestException(
                    ExceptionDescriptionType.BAD_REQUEST_JSON_PROCESSING_ERROR.getRussianDescription());
        }
    }
}
