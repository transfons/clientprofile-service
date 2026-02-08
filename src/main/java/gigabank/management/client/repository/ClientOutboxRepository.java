package gigabank.management.client.repository;

import gigabank.management.client.model.ClientOutboxMessage;
import gigabank.management.client.model.enums.ClientOutboxMessageStatus;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.ZonedDateTime;
import java.util.List;

/**
 * Репозиторий для записи в базу данных объектов Outbox сущности
 */
public interface ClientOutboxRepository extends JpaRepository<ClientOutboxMessage, Long> {

    /**
     * Метод для получения необходимого числа outbox сообщений
     * @param status статус запрашиваемых outbox сообщений
     * @param pageable объект для выбора размера батча сообщений
     * @return запрошенное число outbox сообщений определенного статуса, начиная с самых старых необработанных
     */
    List<ClientOutboxMessage> findClientOutboxMessagesByStatusOrderByCreatedAtAsc(
            ClientOutboxMessageStatus status, Pageable pageable);

    /**
     * Метод для изменения кучи сообщений одним запросом к базе данных
     * @param ids ID изменяемых сообщений в случае успешной обработки
     * @param status  новый статус для измененных outbox сообщений
     * @param sentAt время, когда совершено обновление сообщений
     */
    @Modifying
    @Query(value = """
        UPDATE client_outbox_messages
        SET status = :status, 
            sent_at = :sentAt
        WHERE id IN (:ids)
        """, nativeQuery = true)
    void updateAllMessagesAfterProcessing(@Param("ids") List<Long> ids,
                                          @Param("sentAt") ZonedDateTime sentAt,
                                          @Param("status") String status);
}
