package gigabank.management.client.service;

import gigabank.management.client.model.Client;

/**
 * Интерфейс для работы с outbox-сообщениями с собственной бизнес-логикой
 */
public interface ClientOutboxService {

    /**
     * Метод для создания outbox сообщения с информацией по клиенту
     * @param client клиент, который будет передаваться в рамках сообщения
     * @param operationType тип операции, который проводился над клиентом
     */
    void createMessageWithClient(Client client, String operationType);

    /**
     * Метод для создания outbox сообщения с информацией по внештатной ситуации
     * @param exception внештатная ситуация, о которой требуется сообщить
     */
    void createMessageWithError(Exception exception);
}
