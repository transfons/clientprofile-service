package gigabank.management.client.service.impl;

import gigabank.management.client.dto.ClientPatchRequestDto;
import gigabank.management.client.dto.ClientPostRequestDto;
import gigabank.management.client.dto.ClientResponseDto;
import gigabank.management.client.exception.NotFoundException;
import gigabank.management.client.exception.description.ExceptionDescriptionType;
import gigabank.management.client.mapper.ClientMapper;
import gigabank.management.client.model.Client;
import gigabank.management.client.repository.ClientRepository;
import gigabank.management.client.service.ClientOutboxService;
import gigabank.management.client.service.ClientService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import static java.util.stream.Collectors.toList;

/**
 * Реализация интерфейса ClientService для работы с клиентами
 */
@Slf4j
@Service
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class ClientServiceImpl implements ClientService {

    private final ClientRepository clientRepository;
    private final ClientOutboxService clientOutboxService;
    private final ClientMapper clientMapper;

    /**
     * {@InheritDoc}
     */
    @Override
    public ClientResponseDto create(ClientPostRequestDto clientPostRequestDto) {
        Client client = clientMapper.clientFromPostDto(clientPostRequestDto);
        client = clientRepository.save(client);

        clientOutboxService.createMessageWithClient(client, "CREATE");

        log.trace(String.format("Создание пользователя с id: %d",
                client.getClientId()));
        return clientMapper.responseDtoFromClient(client);
    }

    /**
     * {@InheritDoc}
     */
    @Override
    @CacheEvict(value = "clientCache", key = "#clientId")
    public ClientResponseDto update(ClientPatchRequestDto clientPatchRequestDto, Long clientId) {
        Client client = clientRepository.findById(clientId)
                .orElseThrow(() -> new NotFoundException(
                        ExceptionDescriptionType.NOT_FOUND_CLIENT.getRussianDescription()));
        client = clientRepository.save(clientMapper.clientFromPatchDto(clientPatchRequestDto, client));
        log.trace(String.format("Обновление информации по пользователю с id: %d", clientId));
        clientOutboxService.createMessageWithClient(client, "UPDATE");
        log.trace(String.format("Удаление кеша по пользователю с id: %d в связи с обновлением информации о нем",
                clientId));
        return clientMapper.responseDtoFromClient(client);
    }

    /**
     * {@InheritDoc}
     */
    @Override
    @Transactional(readOnly = true)
    @Cacheable(value = "clientCache", key = "#clientId")
    public ClientResponseDto findById(Long clientId) {

        log.trace(String.format("Получение пользователя с id: %d не из кеша",
                clientId));
        return clientMapper.responseDtoFromClient(clientRepository.findById(clientId)
                .orElseThrow(() -> new NotFoundException(
                        ExceptionDescriptionType.NOT_FOUND_CLIENT.getRussianDescription()
                )));
    }

    /**
     * {@InheritDoc}
     */
    @Override
    @Transactional(readOnly = true)
    public List<ClientResponseDto> findAll(Pageable pageable) {
        log.trace("Получение списка пользователей");
        return clientRepository.findAll(pageable)
                .stream()
                .map(clientMapper::responseDtoFromClient)
                .collect(toList());
    }

    /**
     * {@InheritDoc}
     */
    @Override
    @CacheEvict(value = "clientCache", key = "#clientId")
    public void deleteById(Long clientId) {
        log.trace(String.format("Удаление пользователя с id: %d", clientId));
        clientRepository.deleteById(clientId);
    }
}