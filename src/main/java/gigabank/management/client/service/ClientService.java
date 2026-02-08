package gigabank.management.client.service;

import gigabank.management.client.dto.ClientPatchRequestDto;
import gigabank.management.client.dto.ClientPostRequestDto;
import gigabank.management.client.dto.ClientResponseDto;
import org.springframework.data.domain.Pageable;

import java.util.List;

/**
 * Интерфейс для работы с клиентами с собственной бизнес-логикой
 */
public interface ClientService {

    /**
     * Метод для создания клиента и последующей записи его в базу данных
     * @param clientPostRequestDto переданная контроллером информация по клиенту
     * @return возвращаемая из базы данных информация по созданному клиенту
     */
    ClientResponseDto create(ClientPostRequestDto clientPostRequestDto);

    /**
     * Метод для изменения информации по клиенту и последующей записи изменений в базу данных
     * @param clientPatchRequestDto переданная контроллером информация по клиенту
     * @param clientId ID клиента, передаваемый в запросе
     * @return возвращаемая из базы данных информация по измененному клиенту
     */
    ClientResponseDto update(ClientPatchRequestDto clientPatchRequestDto, Long clientId);

    /**
     * Метод для получения информации по клиенту из базы данных
     * @param clientId ID запрашиваемого клиента
     * @return запрошенный клиент
     */
    ClientResponseDto findById(Long clientId);

    /**
     * Метод для получения информации по определенному числу клиентов из базы данных
     * @param pageable параметры размера страниц с клиентами и номера страницы
     * @return список клиентов
     */
    List<ClientResponseDto> findAll(Pageable pageable);

    /**
     * Метод для удаления клиента из базы данных
     * @param clientId ID удаляемого клиента
     */
    void deleteById(Long clientId);
}
