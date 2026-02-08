package gigabank.management.client.model;

import gigabank.management.client.model.enums.ClientOutboxMessageStatus;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import lombok.Getter;
import lombok.Setter;
import lombok.Builder;
import lombok.ToString;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.ZonedDateTime;

/**
 * Сущность outbox сообщения, которая сохраняется в базу данных
 */
@Getter
@Setter
@Entity
@Builder
@ToString
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "client_outbox_messages")
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class ClientOutboxMessage {

    @Id
    @EqualsAndHashCode.Include
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "message_type")
    private String type;

    private Long aggregateId;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(columnDefinition = "jsonb", name = "payload_json")
    private String payloadJson;

    @Enumerated(EnumType.STRING)
    private ClientOutboxMessageStatus status;

    @CreationTimestamp
    private ZonedDateTime createdAt;

    private ZonedDateTime sentAt;
}
