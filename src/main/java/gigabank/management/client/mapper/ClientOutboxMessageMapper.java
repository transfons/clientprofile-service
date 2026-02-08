package gigabank.management.client.mapper;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import gigabank.management.client.model.Client;
import gigabank.management.client.model.ClientOutboxMessage;
import gigabank.management.client.model.enums.ClientOutboxMessageStatus;
import gigabank.management.client.model.enums.OutboxMessageType;
import gigabank.management.client.service.jwt.Role;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class ClientOutboxMessageMapper {

    private final ObjectMapper objectMapper;

    public String outboxMessageToJson
            (ClientOutboxMessage clientOutboxMessage) throws JsonProcessingException {
        return objectMapper.writeValueAsString(clientOutboxMessage);
    }

    public ClientOutboxMessage createOutboxMessageWithClient
            (Client client, String operationType) throws JsonProcessingException {
        List<String> messageInfo = new ArrayList<>();
        messageInfo.add(operationType);
        messageInfo.add(Role.USER.name());
        messageInfo.add(objectMapper.writeValueAsString(client));
        return ClientOutboxMessage.builder()
                .type(OutboxMessageType.CLIENT.name())
                .aggregateId(client.getClientId())
                .status(ClientOutboxMessageStatus.NEW)
                .payloadJson(objectMapper.writeValueAsString(messageInfo))
                .build();
    }

    public ClientOutboxMessage createOutboxMessageWithError
            (Exception e) throws JsonProcessingException {
        List<String> messageInfo = new ArrayList<>();
        messageInfo.add(Role.ADMIN.name());
        messageInfo.add(objectMapper.writeValueAsString(e.getMessage()));
        return ClientOutboxMessage.builder()
                .type(OutboxMessageType.ERROR.name())
                .aggregateId(-1L)
                .status(ClientOutboxMessageStatus.NEW)
                .payloadJson(objectMapper.writeValueAsString(messageInfo))
                .build();
    }
}
