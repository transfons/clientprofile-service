package gigabank.management.client.service;

import gigabank.management.client.config.properties.KafkaProducerProperties;
import gigabank.management.client.mapper.ClientOutboxMessageMapper;
import gigabank.management.client.model.ClientOutboxMessage;
import gigabank.management.client.model.enums.ClientOutboxMessageStatus;
import gigabank.management.client.model.enums.OutboxMessageType;
import gigabank.management.client.repository.ClientOutboxRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.ZonedDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Сервис для обработки outbox сообщений и их отправки в Kafka
 */
@Slf4j
@Service
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class OutboxProcessor {

    private final KafkaProducerProperties kafkaProducerProperties;
    private final ClientOutboxRepository clientOutboxRepository;
    private final KafkaTemplate<String, String> kafkaOutboxMessageTemplate;
    private final ClientOutboxMessageMapper clientOutboxMessageMapper;

    /**
     * Метод обрабатывающий N-ое число самых старых нетронутых сообщений
     */
    @Transactional
    @Scheduled(fixedRateString = "${myapp.kafka.topics.processing_interval_in_ms}")
    public void processMessages() {
        Pageable pageable = PageRequest.of(0, kafkaProducerProperties.outboxLimit());
        List<ClientOutboxMessage> messages = clientOutboxRepository
                .findClientOutboxMessagesByStatusOrderByCreatedAtAsc(ClientOutboxMessageStatus.NEW, pageable);
        List<Long> ids = new ArrayList<>();
        for (ClientOutboxMessage message : messages) {
            try {
                String jsonMessage = clientOutboxMessageMapper.outboxMessageToJson(message);
                if (message.getType().equals(OutboxMessageType.CLIENT.name()))
                    kafkaOutboxMessageTemplate.send(kafkaProducerProperties.clients(), jsonMessage);
                else if (message.getType().equals(OutboxMessageType.ERROR.name()))
                    kafkaOutboxMessageTemplate.send(kafkaProducerProperties.errors(), jsonMessage);
                ids.add(message.getId());
            } catch (Exception e) {
                log.error(String.format("Ошибка обработки outbox сообщения с id: %d",
                        message.getId()));
                message.setStatus(ClientOutboxMessageStatus.ERROR);
                clientOutboxRepository.save(message);
            }
        }
        clientOutboxRepository.updateAllMessagesAfterProcessing(
                ids,
                ZonedDateTime.now(),
                ClientOutboxMessageStatus.SENT.name());
        log.trace(String.format("Обработано %d сообщений в рамках Transactional outbox обработки",
                kafkaProducerProperties.outboxLimit()));
    }
}