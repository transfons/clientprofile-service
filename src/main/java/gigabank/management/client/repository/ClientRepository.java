package gigabank.management.client.repository;

import gigabank.management.client.model.Client;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Репозиторий для записи в базу данных объектов Outbox сущности
 */
public interface ClientRepository extends JpaRepository<Client, Long> {}