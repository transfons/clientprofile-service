package gigabank.management.client.integration;

import gigabank.management.client.controller.ClientController;
import gigabank.management.client.dto.ClientGetRequestDto;
import gigabank.management.client.dto.ClientPatchRequestDto;
import gigabank.management.client.repository.ClientOutboxRepository;
import gigabank.management.client.repository.ClientRepository;
import gigabank.management.client.service.ClientService;
import gigabank.management.client.dto.ClientPostRequestDto;
import gigabank.management.client.dto.ClientResponseDto;
import gigabank.management.client.service.jwt.JwtService;
import gigabank.management.client.service.jwt.Role;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.GenericContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;


import java.util.List;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

@Testcontainers
@ActiveProfiles("test")
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
public class ClientIntegrationTest {

    @Autowired
    private JwtService jwtService;

    @Autowired
    private TestRestTemplate restTemplate;

    @Autowired
    private ClientController clientController;

    @Autowired
    private ClientService clientService;

    @Autowired
    private ClientRepository clientRepository;

    @Autowired
    private ClientOutboxRepository clientOutboxRepository;

    @Container
    static GenericContainer<?> redisContainer = new GenericContainer<>("redis:7-alpine")
            .withExposedPorts(6379);

    @DynamicPropertySource
    static void configureProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.data.redis.host", redisContainer::getHost);
        registry.add("spring.data.redis.port", redisContainer::getFirstMappedPort);
    }

    private final HttpHeaders headerUser = new HttpHeaders();
    private final HttpHeaders headerAdmin = new HttpHeaders();

    @BeforeEach
    void generateJwtAndDropTables() {
        clientRepository.deleteAll();
        clientOutboxRepository.deleteAll();
        String jwtTokenUser = jwtService.generateAccessToken(Role.USER);
        String jwtTokenAdmin = jwtService.generateAccessToken(Role.ADMIN);
        headerUser.setBearerAuth(jwtTokenUser);
        headerAdmin.setBearerAuth(jwtTokenAdmin);
    }

    @Test
    @DisplayName("Проверка создания клиента. " +
            "Случай, когда JWT токен отсутсвует. " +
            "Провал при создании клиента")
    void testCreateClientWhenNoJwt() {
        ClientPostRequestDto clientPostRequestDto = new ClientPostRequestDto(
                999L,
                "VLADIK",
                "PETROV",
                "89657324812",
                "BOBER@mail.ru"
        );
        ResponseEntity<String> response = restTemplate.postForEntity(
                "/clients",
                new HttpEntity<>(clientPostRequestDto),
                String.class
        );

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.UNAUTHORIZED);
        //Не должны создаться ни клиент, ни сообщение о создании клиента
        assertEquals(0, clientRepository.findAll().size());
        assertEquals(0, clientOutboxRepository.findAll().size());
    }

    @Test
    @DisplayName("Проверка создания клиента. " +
            "Случай, когда переданный JWT токен не рабочий. " +
            "Провал при создании клиента")
    void testCreateClientWhenJwtInvalid() {
        HttpHeaders headerInvalid = new HttpHeaders();
        String jwtTokenInvalid = jwtService.generateAccessToken(Role.USER).substring(0, 70);
        headerInvalid.setBearerAuth(jwtTokenInvalid);
        ClientPostRequestDto clientPostRequestDto = new ClientPostRequestDto(
                999L,
                "VLADIK",
                "PETROV",
                "89657324812",
                "BOBER@mail.ru"
        );
        ResponseEntity<String> response = restTemplate.postForEntity(
                "/clients",
                new HttpEntity<>(clientPostRequestDto, headerInvalid),
                String.class
        );

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.UNAUTHORIZED);
        //Не должны создаться ни клиент, ни сообщение о создании клиента
        assertEquals(0, clientRepository.findAll().size());
        assertEquals(0, clientOutboxRepository.findAll().size());
    }

    @Test
    @DisplayName("Проверка создания клиента. " +
            "Случай, когда переданный JWT токен соответствует пользователю с ролью USER. " +
            "Успешное создание клиента, все поля валидны")
    void testCreateClientWhenJwtUser() {
        ClientPostRequestDto clientPostRequestDto = new ClientPostRequestDto(
                999L,
                "VLADIK",
                "PETROV",
                "89657324812",
                "BOBER@mail.ru"
        );
        ResponseEntity<ClientResponseDto> response = restTemplate.postForEntity(
                "/clients",
                new HttpEntity<>(clientPostRequestDto, headerUser),
                ClientResponseDto.class
        );

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        //Должны создаться и клиент, и сообщение о его создании
        assertEquals(1, clientRepository.findAll().size());
        assertEquals(1, clientOutboxRepository.findAll().size());
    }

    @Test
    @DisplayName("Проверка создания клиента. " +
            "Случай, когда переданный JWT токен соответствует пользователю с ролью ADMIN. " +
            "Успешное создание клиента, все поля валидны")
    void testCreateClientWhenJwtAdmin() {
        ClientPostRequestDto clientPostRequestDto = new ClientPostRequestDto(
                999L,
                "VLADIK",
                "PETROV",
                "89657324812",
                "BOBER@mail.ru"
        );
        ResponseEntity<ClientResponseDto> response = restTemplate.postForEntity(
                "/clients",
                new HttpEntity<>(clientPostRequestDto, headerAdmin),
                ClientResponseDto.class
        );

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        //Должны создаться и клиент, и сообщение о его создании
        assertEquals(1, clientRepository.findAll().size());
        assertEquals(1, clientOutboxRepository.findAll().size());
    }

    @Test
    @DisplayName("Проверка создания клиента. " +
            "Случай, когда переданный JWT токен соответствует пользователю с ролью USER. " +
            "Провал при создании клиента, невалидное имя (маленькое)")
    void testCreateClientWhenDtoInvalidTooSmallFirstName() {
        ClientPostRequestDto clientPostRequestDto = new ClientPostRequestDto(
                999L,
                "V",
                "PETROV",
                "89657324812",
                "BOBER@mail.ru"
        );
        ResponseEntity<String> response = restTemplate.postForEntity(
                "/clients",
                new HttpEntity<>(clientPostRequestDto, headerUser),
                String.class
        );

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        //Не должны создаться ни клиент, ни сообщение о создании клиента
        assertEquals(0, clientRepository.findAll().size());
        assertEquals(0, clientOutboxRepository.findAll().size());
    }

    @Test
    @DisplayName("Проверка создания клиента. " +
            "Случай, когда переданный JWT токен соответствует пользователю с ролью USER. " +
            "Провал при создании клиента, невалидное имя (большое)")
    void testCreateClientWhenDtoInvalidTooBigFirstName() {
        ClientPostRequestDto clientPostRequestDto = new ClientPostRequestDto(
                999L,
                "VFOPIFDJGODIFNJOGNDIFOBVUJNDIOFUBNODFUNBOUDUNFBFDSOUDNFBOUDFNOBUDNOFUBNDOFNUFBOFDUFDSFSD",
                "PETROV",
                "89657324812",
                "BOBER@mail.ru"
        );
        ResponseEntity<String> response = restTemplate.postForEntity(
                "/clients",
                new HttpEntity<>(clientPostRequestDto, headerUser),
                String.class
        );

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        //Не должны создаться ни клиент, ни сообщение о создании клиента
        assertEquals(0, clientRepository.findAll().size());
        assertEquals(0, clientOutboxRepository.findAll().size());
    }

    @Test
    @DisplayName("Проверка создания клиента. " +
            "Случай, когда переданный JWT токен соответствует пользователю с ролью USER. " +
            "Провал при создании клиента, невалидная фамилия (маленькая)")
    void testCreateClientWhenDtoInvalidTooSmallLastName() {
        ClientPostRequestDto clientPostRequestDto = new ClientPostRequestDto(
                999L,
                "VLADIK",
                "P ",
                "89657324812",
                "BOBER@mail.ru"
        );
        ResponseEntity<String> response = restTemplate.postForEntity(
                "/clients",
                new HttpEntity<>(clientPostRequestDto, headerUser),
                String.class
        );

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        //Не должны создаться ни клиент, ни сообщение о создании клиента
        assertEquals(0, clientRepository.findAll().size());
        assertEquals(0, clientOutboxRepository.findAll().size());
    }

    @Test
    @DisplayName("Проверка создания клиента. " +
            "Случай, когда переданный JWT токен соответствует пользователю с ролью USER. " +
            "Провал при создании клиента, невалидная фамилия (большая)")
    void testCreateClientWhenDtoInvalidTooBigLastName() {
        ClientPostRequestDto clientPostRequestDto = new ClientPostRequestDto(
                999L,
                "VLADIK",
                "PHGOFSDIDFUGHOISDUHOIGUSHDOFIUGHOIDSFUHGOIUDSHOFIGUHSDOFIUHGOISDUHFOGUSHIOFDSHIDSFHIUHUUFD",
                "89657324812",
                "BOBER@mail.ru"
        );
        ResponseEntity<String> response = restTemplate.postForEntity(
                "/clients",
                new HttpEntity<>(clientPostRequestDto, headerUser),
                String.class
        );

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        //Не должны создаться ни клиент, ни сообщение о создании клиента
        assertEquals(0, clientRepository.findAll().size());
        assertEquals(0, clientOutboxRepository.findAll().size());
    }

    @Test
    @DisplayName("Проверка создания клиента. " +
            "Случай, когда переданный JWT токен соответствует пользователю с ролью USER. " +
            "Провал при создании клиента, невалидный телефон (маленький)")
    void testCreateClientWhenDtoInvalidTooSmallPhone() {
        ClientPostRequestDto clientPostRequestDto = new ClientPostRequestDto(
                999L,
                "VLADIK",
                "PETROV",
                "8965  ",
                "BOBER@mail.ru"
        );
        ResponseEntity<String> response = restTemplate.postForEntity(
                "/clients",
                new HttpEntity<>(clientPostRequestDto, headerUser),
                String.class
        );

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        //Не должны создаться ни клиент, ни сообщение о создании клиента
        assertEquals(0, clientRepository.findAll().size());
        assertEquals(0, clientOutboxRepository.findAll().size());
    }

    @Test
    @DisplayName("Проверка создания клиента. " +
            "Случай, когда переданный JWT токен соответствует пользователю с ролью USER. " +
            "Провал при создании клиента, невалидный телефон (большой)")
    void testCreateClientWhenDtoInvalidTooBigPhone() {
        ClientPostRequestDto clientPostRequestDto = new ClientPostRequestDto(
                999L,
                "VFOPIF",
                "PETROV",
                "896573248123497570938470598370489753089470578394059783045784",
                "BOBER@mail.ru"
        );
        ResponseEntity<String> response = restTemplate.postForEntity(
                "/clients",
                new HttpEntity<>(clientPostRequestDto, headerUser),
                String.class
        );

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        //Не должны создаться ни клиент, ни сообщение о создании клиента
        assertEquals(0, clientRepository.findAll().size());
        assertEquals(0, clientOutboxRepository.findAll().size());
    }

    @Test
    @DisplayName("Проверка создания клиента. " +
            "Случай, когда переданный JWT токен соответствует пользователю с ролью USER. " +
            "Провал при создании клиента, невалидная почта (нерабочий почтовый адрес)")
    void testCreateClientWhenDtoInvalidEmail() {
        ClientPostRequestDto clientPostRequestDto = new ClientPostRequestDto(
                999L,
                "VLADIK",
                "PETROV",
                "89654327982",
                "BOBBERmail"
        );
        ResponseEntity<String> response = restTemplate.postForEntity(
                "/clients",
                new HttpEntity<>(clientPostRequestDto, headerUser),
                String.class
        );

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        //Не должны создаться ни клиент, ни сообщение о создании клиента
        assertEquals(0, clientRepository.findAll().size());
        assertEquals(0, clientOutboxRepository.findAll().size());
    }

    @Test
    @DisplayName("Проверка создания клиента. " +
            "Случай, когда переданный JWT токен соответствует пользователю с ролью USER. " +
            "Провал при создании клиента, невалидная почта (маленькая)")
    void testCreateClientWhenDtoInvalidTooSmallEmail() {
        ClientPostRequestDto clientPostRequestDto = new ClientPostRequestDto(
                999L,
                "VFOPIF",
                "PETROV",
                "89657324812",
                "H@mail.ru"
        );
        ResponseEntity<String> response = restTemplate.postForEntity(
                "/clients",
                new HttpEntity<>(clientPostRequestDto, headerUser),
                String.class
        );

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        //Не должны создаться ни клиент, ни сообщение о создании клиента
        assertEquals(0, clientRepository.findAll().size());
        assertEquals(0, clientOutboxRepository.findAll().size());
    }

    @Test
    @DisplayName("Проверка создания клиента. " +
            "Случай, когда переданный JWT токен соответствует пользователю с ролью USER. " +
            "Провал при создании клиента, невалидная почта (большая)")
    void testCreateClientWhenDtoInvalidTooBigEmail() {
        ClientPostRequestDto clientPostRequestDto = new ClientPostRequestDto(
                999L,
                "VFOPIF",
                "PETROV",
                "89657324812",
                "BOBERIFOIHBOBERIFOIHBOBERIFOIHBOBERIFOIHBOBERIFOIHBOBERIFOIHBOBERIFOIHBOBERIFOIH@mail.ru"
        );
        ResponseEntity<String> response = restTemplate.postForEntity(
                "/clients",
                new HttpEntity<>(clientPostRequestDto, headerUser),
                String.class
        );

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        //Не должны создаться ни клиент, ни сообщение о создании клиента
        assertEquals(0, clientRepository.findAll().size());
        assertEquals(0, clientOutboxRepository.findAll().size());
    }

    @Test
    @DisplayName("Проверка обновления клиента. " +
            "Случай, когда JWT токен отсутсвует. " +
            "Провал при обновлении клиента")
    void testUpdateClientWhenNoJwt() {
        ClientResponseDto client = clientService.create(
                new ClientPostRequestDto(999L,"OLEG" ,
                        "BOBROV", null, null)
        );
        ClientPatchRequestDto clientPatchRequestDto = new ClientPatchRequestDto(
                "VLADIK",
                "PETROV",
                "89657324812",
                "BOBER@mail.ru"
        );
        ResponseEntity<String> response = restTemplate.exchange(
                "/clients/{clientId}",
                HttpMethod.PATCH,
                new HttpEntity<>(clientPatchRequestDto),
                String.class,
                client.id()
        );

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.UNAUTHORIZED);
        //Должны создаться и клиент, и сообщение о создании клиента,
        //но клиент не должен обновиться и сообщение об обновлении не должно появиться
        assertEquals(1, clientRepository.findAll().size());
        assertEquals(1, clientOutboxRepository.findAll().size());
    }

    @Test
    @DisplayName("Проверка обновления клиента. " +
            "Случай, когда переданный JWT токен не рабочий. " +
            "Провал при обновлении клиента")
    void testUpdateClientWhenJwtInvalid() {
        HttpHeaders headerInvalid = new HttpHeaders();
        String jwtTokenInvalid = jwtService.generateAccessToken(Role.USER).substring(0, 70);
        headerInvalid.setBearerAuth(jwtTokenInvalid);
        ClientResponseDto client = clientService.create(
                new ClientPostRequestDto(999L,"OLEG" ,
                        "BOBROV", null, null)
        );
        ClientPatchRequestDto clientPatchRequestDto = new ClientPatchRequestDto(
                "VLADIK",
                "PETROV",
                "89657324812",
                "BOBER@mail.ru"
        );
        ResponseEntity<String> response = restTemplate.exchange(
                "/clients/{clientId}",
                HttpMethod.PATCH,
                new HttpEntity<>(clientPatchRequestDto, headerInvalid),
                String.class,
                client.id()
        );

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.UNAUTHORIZED);
        //Должны создаться и клиент, и сообщение о создании клиента,
        //но клиент не должен обновиться и сообщение об обновлении не должно появиться
        assertEquals(1, clientRepository.findAll().size());
        assertEquals(1, clientOutboxRepository.findAll().size());
    }

    @Test
    @DisplayName("Проверка обновления клиента. " +
            "Случай, когда переданный JWT токен соответствует пользователю с ролью USER. " +
            "Успешное обновление клиента, все поля валидны")
    void testUpdateClientWhenJwtUser() {
        ClientResponseDto client = clientService.create(
                new ClientPostRequestDto(999L,"OLEG" ,
                        "BOBROV", null, null)
        );
        ClientPatchRequestDto clientPatchRequestDto = new ClientPatchRequestDto(
                "VLADIK",
                "PETROV",
                "89657324812",
                "BOBER@mail.ru"
        );
        ResponseEntity<ClientResponseDto> response = restTemplate.exchange(
                "/clients/{clientId}",
                HttpMethod.PATCH,
                new HttpEntity<>(clientPatchRequestDto, headerUser),
                ClientResponseDto.class,
                client.id()
        );

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        //Должны создаться и клиент, и сообщение о создании клиента
        //и клиент должен обновиться и сообщение об обновлении должно появиться
        assertEquals(1, clientRepository.findAll().size());
        assertEquals(2, clientOutboxRepository.findAll().size());
    }

    @Test
    @DisplayName("Проверка обновления клиента. " +
            "Случай, когда переданный JWT токен соответствует пользователю с ролью ADMIN. " +
            "Успешное обновление клиента, все поля валидны")
    void testUpdateClientWhenJwtAdmin() {
        ClientResponseDto client = clientService.create(
                new ClientPostRequestDto(999L,"OLEG" ,
                        "BOBROV", null, null)
        );
        ClientPatchRequestDto clientPatchRequestDto = new ClientPatchRequestDto(
                "VLADIK",
                "PETROV",
                "89657324812",
                "BOBER@mail.ru"
        );
        ResponseEntity<ClientResponseDto> response = restTemplate.exchange(
                "/clients/{clientId}",
                HttpMethod.PATCH,
                new HttpEntity<>(clientPatchRequestDto, headerAdmin),
                ClientResponseDto.class,
                client.id()
        );

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        //Должны создаться и клиент, и сообщение о создании клиента
        //и клиент должен обновиться и сообщение об обновлении должно появиться
        assertEquals(1, clientRepository.findAll().size());
        assertEquals(2, clientOutboxRepository.findAll().size());
    }

    @Test
    @DisplayName("Проверка обновления клиента. " +
            "Случай, когда переданный JWT токен соответствует пользователю с ролью USER. " +
            "Провал при обновлении клиента, невалидное имя (маленькое)")
    void testUpdateClientWhenDtoInvalidTooSmallFirstName() {
        ClientResponseDto client = clientService.create(
                new ClientPostRequestDto(999L,"OLEG" ,
                        "BOBROV", null, null)
        );
        ClientPatchRequestDto clientPatchRequestDto = new ClientPatchRequestDto(
                "V ",
                "PETROV",
                "89657324812",
                "BOBER@mail.ru"
        );
        ResponseEntity<String> response = restTemplate.exchange(
                "/clients/{clientId}",
                HttpMethod.PATCH,
                new HttpEntity<>(clientPatchRequestDto, headerUser),
                String.class,
                client.id()
        );

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        //Должны создаться и клиент, и сообщение о создании клиента,
        //но клиент не должен обновиться и сообщение об обновлении не должно появиться
        assertEquals(1, clientRepository.findAll().size());
        assertEquals(1, clientOutboxRepository.findAll().size());
    }

    @Test
    @DisplayName("Проверка обновления клиента. " +
            "Случай, когда переданный JWT токен соответствует пользователю с ролью USER. " +
            "Провал при обновлении клиента, невалидное имя (большое)")
    void testUpdateClientWhenDtoInvalidTooBigFirstName() {
        ClientResponseDto client = clientService.create(
                new ClientPostRequestDto(999L,"OLEG" ,
                        "BOBROV", null, null)
        );
        ClientPatchRequestDto clientPatchRequestDto = new ClientPatchRequestDto(
                "VHFDGHJFGDJHDFHKJGFDHJKJHKFDGKJHFDGKJHFGDKJHFDGHJKFDGJHKKJHFDGHJKFDGKJHFDGJHKJHKFGDKJHFDGF",
                "PETROV",
                "89657324812",
                "BOBER@mail.ru"
        );
        ResponseEntity<String> response = restTemplate.exchange(
                "/clients/{clientId}",
                HttpMethod.PATCH,
                new HttpEntity<>(clientPatchRequestDto, headerUser),
                String.class,
                client.id()
        );

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        //Должны создаться и клиент, и сообщение о создании клиента,
        //но клиент не должен обновиться и сообщение об обновлении не должно появиться
        assertEquals(1, clientRepository.findAll().size());
        assertEquals(1, clientOutboxRepository.findAll().size());
    }

    @Test
    @DisplayName("Проверка обновления клиента. " +
            "Случай, когда переданный JWT токен соответствует пользователю с ролью USER. " +
            "Провал при обновлении клиента, невалидная фамилия (маленькая)")
    void testUpdateClientWhenDtoInvalidTooSmallLastName() {
        ClientResponseDto client = clientService.create(
                new ClientPostRequestDto(999L,"OLEG" ,
                        "BOBROV", null, null)
        );
        ClientPatchRequestDto clientPatchRequestDto = new ClientPatchRequestDto(
                "VLADIK",
                "P ",
                "89657324812",
                "BOBER@mail.ru"
        );
        ResponseEntity<String> response = restTemplate.exchange(
                "/clients/{clientId}",
                HttpMethod.PATCH,
                new HttpEntity<>(clientPatchRequestDto, headerUser),
                String.class,
                client.id()
        );

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        //Должны создаться и клиент, и сообщение о создании клиента,
        //но клиент не должен обновиться и сообщение об обновлении не должно появиться
        assertEquals(1, clientRepository.findAll().size());
        assertEquals(1, clientOutboxRepository.findAll().size());
    }

    @Test
    @DisplayName("Проверка обновления клиента. " +
            "Случай, когда переданный JWT токен соответствует пользователю с ролью USER. " +
            "Провал при обновлении клиента, невалидная фамилия (большая)")
    void testUpdateClientWhenDtoInvalidTooBigLastName() {
        ClientResponseDto client = clientService.create(
                new ClientPostRequestDto(999L,"OLEG" ,
                        "BOBROV", null, null)
        );
        ClientPatchRequestDto clientPatchRequestDto = new ClientPatchRequestDto(
                "VLADIK",
                "PFGBNIDFBYIGBYDFIGBNDFKJBGKDFHUYKDJVBNDIYFRBVDFJNVIDFHBNVKJDNFNVIDFUHNVIOJDFNVIDYUFNIDVJFN",
                "89657324812",
                "BOBER@mail.ru"
        );
        ResponseEntity<String> response = restTemplate.exchange(
                "/clients/{clientId}",
                HttpMethod.PATCH,
                new HttpEntity<>(clientPatchRequestDto, headerUser),
                String.class,
                client.id()
        );

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        //Должны создаться и клиент, и сообщение о создании клиента,
        //но клиент не должен обновиться и сообщение об обновлении не должно появиться
        assertEquals(1, clientRepository.findAll().size());
        assertEquals(1, clientOutboxRepository.findAll().size());
    }

    @Test
    @DisplayName("Проверка обновления клиента. " +
            "Случай, когда переданный JWT токен соответствует пользователю с ролью USER. " +
            "Провал при обновлении клиента, невалидный телефон (маленький)")
    void testUpdateClientWhenDtoInvalidTooSmallPhone() {
        ClientResponseDto client = clientService.create(
                new ClientPostRequestDto(999L,"OLEG" ,
                        "BOBROV", null, null)
        );
        ClientPatchRequestDto clientPatchRequestDto = new ClientPatchRequestDto(
                "VLADIK",
                "PETROV",
                "89657 ",
                "BOBER@mail.ru"
        );
        ResponseEntity<String> response = restTemplate.exchange(
                "/clients/{clientId}",
                HttpMethod.PATCH,
                new HttpEntity<>(clientPatchRequestDto, headerUser),
                String.class,
                client.id()
        );

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        //Должны создаться и клиент, и сообщение о создании клиента,
        //но клиент не должен обновиться и сообщение об обновлении не должно появиться
        assertEquals(1, clientRepository.findAll().size());
        assertEquals(1, clientOutboxRepository.findAll().size());
    }

    @Test
    @DisplayName("Проверка обновления клиента. " +
            "Случай, когда переданный JWT токен соответствует пользователю с ролью USER. " +
            "Провал при обновлении клиента, невалидный телефон (большой)")
    void testUpdateClientWhenDtoInvalidTooBigPhone() {
        ClientResponseDto client = clientService.create(
                new ClientPostRequestDto(999L,"OLEG" ,
                        "BOBROV", null, null)
        );
        ClientPatchRequestDto clientPatchRequestDto = new ClientPatchRequestDto(
                "VLADIK",
                "PETROV",
                "8965723897482374987239847923874923879472384923874982739",
                "BOBER@mail.ru"
        );
        ResponseEntity<String> response = restTemplate.exchange(
                "/clients/{clientId}",
                HttpMethod.PATCH,
                new HttpEntity<>(clientPatchRequestDto, headerUser),
                String.class,
                client.id()
        );

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        //Должны создаться и клиент, и сообщение о создании клиента,
        //но клиент не должен обновиться и сообщение об обновлении не должно появиться
        assertEquals(1, clientRepository.findAll().size());
        assertEquals(1, clientOutboxRepository.findAll().size());
    }

    @Test
    @DisplayName("Проверка обновления клиента. " +
            "Случай, когда переданный JWT токен соответствует пользователю с ролью USER. " +
            "Провал при обновлении клиента, телефон уже используется другим клиентом")
    void testUpdateClientWhenPhoneAlreadyExists() {
        ClientResponseDto client1 = clientService.create(
                new ClientPostRequestDto(999L,"OLEG" ,
                        "BOBROV", null, null)
        );
        clientService.create(
                new ClientPostRequestDto(999L,"OLEG2" ,
                        "BOBROV2", "89657545436", null)
        );
        ClientPatchRequestDto clientPatchRequestDto = new ClientPatchRequestDto(
                "VLADIK",
                "PETROV",
                "89657545436",
                "BOBER@mail.ru"
        );
        ResponseEntity<String> response = restTemplate.exchange(
                "/clients/{clientId}",
                HttpMethod.PATCH,
                new HttpEntity<>(clientPatchRequestDto, headerUser),
                String.class,
                client1.id()
        );

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.FORBIDDEN);
        //Должны создаться оба клиента, и сообщения о создании клиентов,
        //но клиент не должен обновиться и сообщение об обновлении не должно появиться
        assertEquals(2, clientRepository.findAll().size());
        assertNull(clientRepository.findById(client1.id()).get().getPhone());
        assertEquals(2, clientOutboxRepository.findAll().size());
    }

    @Test
    @DisplayName("Проверка обновления клиента. " +
            "Случай, когда переданный JWT токен соответствует пользователю с ролью USER. " +
            "Провал при обновлении клиента, невалидная почта (нерабочий почтовый адрес)")
    void testUpdateClientWhenDtoInvalidEmail() {
        ClientResponseDto client = clientService.create(
                new ClientPostRequestDto(999L,"OLEG" ,
                        "BOBROV", null, null)
        );
        ClientPatchRequestDto clientPatchRequestDto = new ClientPatchRequestDto(
                "VLADIK",
                "PETROV",
                "89657238974",
                "BOBBERmail"
        );
        ResponseEntity<String> response = restTemplate.exchange(
                "/clients/{clientId}",
                HttpMethod.PATCH,
                new HttpEntity<>(clientPatchRequestDto, headerUser),
                String.class,
                client.id()
        );

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        //Должны создаться и клиент, и сообщение о создании клиента,
        //но клиент не должен обновиться и сообщение об обновлении не должно появиться
        assertEquals(1, clientRepository.findAll().size());
        assertEquals(1, clientOutboxRepository.findAll().size());
    }

    @Test
    @DisplayName("Проверка обновления клиента. " +
            "Случай, когда переданный JWT токен соответствует пользователю с ролью USER. " +
            "Провал при обновлении клиента, невалидная почта (маленькая)")
    void testUpdateClientWhenDtoInvalidTooSmallEmail() {
        ClientResponseDto client = clientService.create(
                new ClientPostRequestDto(999L,"OLEG" ,
                        "BOBROV", null, null)
        );
        ClientPatchRequestDto clientPatchRequestDto = new ClientPatchRequestDto(
                "VLADIK",
                "PETROV",
                "89657238974",
                "a@mail.ru"
        );
        ResponseEntity<String> response = restTemplate.exchange(
                "/clients/{clientId}",
                HttpMethod.PATCH,
                new HttpEntity<>(clientPatchRequestDto, headerUser),
                String.class,
                client.id()
        );

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        //Должны создаться и клиент, и сообщение о создании клиента,
        //но клиент не должен обновиться и сообщение об обновлении не должно появиться
        assertEquals(1, clientRepository.findAll().size());
        assertEquals(1, clientOutboxRepository.findAll().size());
    }

    @Test
    @DisplayName("Проверка обновления клиента. " +
            "Случай, когда переданный JWT токен соответствует пользователю с ролью USER. " +
            "Провал при обновлении клиента, невалидная почта (большая)")
    void testUpdateClientWhenDtoInvalidTooBigEmail() {
        ClientResponseDto client = clientService.create(
                new ClientPostRequestDto(999L,"OLEG" ,
                        "BOBROV", null, null)
        );
        ClientPatchRequestDto clientPatchRequestDto = new ClientPatchRequestDto(
                "VLADIK",
                "PETROV",
                "89657238974",
                "afgdihfdhuigihudhiufgiuhduhigfdiuhfdghiufdgiuhfuidhghuifdgihufdgiuhfgdhiufdgihugfdihu@mail.ru"
        );
        ResponseEntity<String> response = restTemplate.exchange(
                "/clients/{clientId}",
                HttpMethod.PATCH,
                new HttpEntity<>(clientPatchRequestDto, headerUser),
                String.class,
                client.id()
        );

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        //Должны создаться и клиент, и сообщение о создании клиента,
        //но клиент не должен обновиться и сообщение об обновлении не должно появиться
        assertEquals(1, clientRepository.findAll().size());
        assertEquals(1, clientOutboxRepository.findAll().size());
    }

    @Test
    @DisplayName("Проверка обновления клиента. " +
            "Случай, когда переданный JWT токен соответствует пользователю с ролью USER. " +
            "Провал при обновлении клиента, почта уже используется другим клиентом")
    void testUpdateClientWhenEmailAlreadyExists() {
        ClientResponseDto client1 = clientService.create(
                new ClientPostRequestDto(999L,"OLEG" ,
                        "BOBROV", null, null)
        );
        clientService.create(
                new ClientPostRequestDto(999L,"OLEG2" ,
                        "BOBROV2", null, "ghfdj@mail.ru")
        );
        ClientPatchRequestDto clientPatchRequestDto = new ClientPatchRequestDto(
                "VLADIK",
                "PETROV",
                "89657545436",
                "ghfdj@mail.ru"
        );
        ResponseEntity<String> response = restTemplate.exchange(
                "/clients/{clientId}",
                HttpMethod.PATCH,
                new HttpEntity<>(clientPatchRequestDto, headerUser),
                String.class,
                client1.id()
        );

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.FORBIDDEN);
        //Должны создаться оба клиента, и сообщения о создании клиентов,
        //но клиент не должен обновиться и сообщение об обновлении не должно появиться
        assertEquals(2, clientRepository.findAll().size());
        assertNull(clientRepository.findById(client1.id()).get().getEmail());
        assertEquals(2, clientOutboxRepository.findAll().size());
    }

    @Test
    @DisplayName("Проверка обновления клиента. " +
            "Случай, когда переданный JWT токен соответствует пользователю с ролью USER. " +
            "Провал при обновлении клиента, он не найден")
    void testUpdateClientWhenClientNotFound() {
        ClientPatchRequestDto clientPatchRequestDto = new ClientPatchRequestDto(
                "VLADIK",
                "PETROV",
                "89657545436",
                "ghfdj@mail.ru"
        );
        ResponseEntity<String> response = restTemplate.exchange(
                "/clients/{clientId}",
                HttpMethod.PATCH,
                new HttpEntity<>(clientPatchRequestDto, headerUser),
                String.class,
                9999
        );

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
    }

    @Test
    @DisplayName("Проверка получения клиента по ID. " +
            "Случай, когда JWT токен отсутствует. " +
            "Провал при получении клиента")
    void testGetClientByIdWhenNoJwt() {
        ClientResponseDto client = clientService.create(
                new ClientPostRequestDto(999L,"OLEG" ,
                        "BOBROV", null, null)
        );
        ResponseEntity<String> response = restTemplate.exchange(
                "/clients/{clientId}",
                HttpMethod.GET,
                null,
                String.class,
                client.id()
        );

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.UNAUTHORIZED);
    }

    @Test
    @DisplayName("Проверка получения клиента по ID. " +
            "Случай, когда переданный JWT токен не рабочий. " +
            "Провал при получении клиента")
    void testGetClientByIdWhenJwtInvalid() {
        HttpHeaders headerInvalid = new HttpHeaders();
        String jwtTokenInvalid = jwtService.generateAccessToken(Role.USER).substring(0, 70);
        headerInvalid.setBearerAuth(jwtTokenInvalid);
        ClientResponseDto client = clientService.create(
                new ClientPostRequestDto(999L,"OLEG" ,
                        "BOBROV", null, null)
        );
        ResponseEntity<String> response = restTemplate.exchange(
                "/clients/{clientId}",
                HttpMethod.GET,
                new HttpEntity<>(headerInvalid),
                String.class,
                client.id()
        );

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.UNAUTHORIZED);
    }

    @Test
    @DisplayName("Проверка получения клиента по ID. " +
            "Случай, когда переданный JWT токен соответствует пользователю с ролью USER. " +
            "Успешное получение клиента")
    void testGetClientByIdWhenJwtUser() {
        ClientResponseDto client = clientService.create(
                new ClientPostRequestDto(999L,"OLEG" ,
                        "BOBROV", null, null)
        );
        ResponseEntity<ClientResponseDto> response = restTemplate.exchange(
                "/clients/{clientId}",
                HttpMethod.GET,
                new HttpEntity<>(headerUser),
                ClientResponseDto.class,
                client.id()
        );

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
    }

    @Test
    @DisplayName("Проверка получения клиента по ID. " +
            "Случай, когда переданный JWT токен соответствует пользователю с ролью ADMIN. " +
            "Успешное получение клиента")
    void testGetClientByIdWhenJwtAdmin() {
        ClientResponseDto client = clientService.create(
                new ClientPostRequestDto(999L,"OLEG" ,
                        "BOBROV", null, null)
        );
        ResponseEntity<ClientResponseDto> response = restTemplate.exchange(
                "/clients/{clientId}",
                HttpMethod.GET,
                new HttpEntity<>(headerAdmin),
                ClientResponseDto.class,
                client.id()
        );

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
    }

    @Test
    @DisplayName("Проверка получения клиента по ID из Redis. " +
            "Случай, когда переданный JWT токен соответствует пользователю с ролью USER. " +
            "Успешное получение клиента из кеша Redis")
    void testGetClientByIdFromRedis() {
        ClientResponseDto client = clientService.create(
                new ClientPostRequestDto(999L,"OLEG" ,
                        "BOBROV", null, null)
        );
        //Запись в Redis
        clientController.getClientById(client.id());
        //Удаление из бд. Должны получить клиента, так как он был записан в кеш Redis
        clientRepository.deleteById(client.id());

        ResponseEntity<ClientResponseDto> response = restTemplate.exchange(
                "/clients/{clientId}",
                HttpMethod.GET,
                new HttpEntity<>(headerUser),
                ClientResponseDto.class,
                client.id()
        );

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
    }

    @Test
    @DisplayName("Проверка получения клиента по ID. " +
            "Случай, когда переданный JWT токен соответствует пользователю с ролью USER. " +
            "Провальное получение клиента, клиент не найден")
    void testGetClientByIdNotFound() {
        ResponseEntity<String> response = restTemplate.exchange(
                "/clients/{clientId}",
                HttpMethod.GET,
                new HttpEntity<>(headerUser),
                String.class,
                99999
        );

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
    }

    @Test
    @DisplayName("Проверка получения клиента по DTO. " +
            "Случай, когда JWT токен отсутсвует. " +
            "Провал при получении клиента")
    void testGetClientByDtoWhenNoJwt() {
        ClientResponseDto client = clientService.create(
                new ClientPostRequestDto(999L,"OLEG" ,
                        "BOBROV", null, null)
        );
        ClientGetRequestDto clientGetRequestDto = new ClientGetRequestDto(client.id(),
                null, null, null, null);
        ResponseEntity<String> response = restTemplate.exchange(
                "/clients/me",
                HttpMethod.GET,
                new HttpEntity<>(clientGetRequestDto),
                String.class
        );

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.UNAUTHORIZED);
    }

    @Test
    @DisplayName("Проверка получения клиента по DTO. " +
            "Случай, когда переданный JWT токен не рабочий. " +
            "Провал при получении клиента")
    void testGetClientByDtoWhenJwtInvalid() {
        HttpHeaders headerInvalid = new HttpHeaders();
        String jwtTokenInvalid = jwtService.generateAccessToken(Role.USER).substring(0, 70);
        headerInvalid.setBearerAuth(jwtTokenInvalid);
        ClientResponseDto client = clientService.create(
                new ClientPostRequestDto(999L,"OLEG" ,
                        "BOBROV", null, null)
        );
        ClientGetRequestDto clientGetRequestDto = new ClientGetRequestDto(client.id(),
                null, null, null, null);
        ResponseEntity<String> response = restTemplate.exchange(
                "/clients/me",
                HttpMethod.GET,
                new HttpEntity<>(clientGetRequestDto, headerInvalid),
                String.class
        );

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.UNAUTHORIZED);
    }

    @Test
    @DisplayName("Проверка получения клиента по DTO. " +
            "Случай, когда переданный JWT токен соответствует пользователю с ролью USER. " +
            "Успешное получение клиента")
    void testGetClientByDtoWhenJwtUser() {
        ClientResponseDto client = clientService.create(
                new ClientPostRequestDto(999L,"OLEG" ,
                        "BOBROV", null, null)
        );
        ClientGetRequestDto clientGetRequestDto = new ClientGetRequestDto(client.id(),
                null, null, null, null);
        ResponseEntity<ClientResponseDto> response = restTemplate.exchange(
                "/clients/me",
                HttpMethod.GET,
                new HttpEntity<>(clientGetRequestDto, headerUser),
                ClientResponseDto.class
        );

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
    }

    @Test
    @DisplayName("Проверка получения клиента по DTO. " +
            "Случай, когда переданный JWT токен соответствует пользователю с ролью ADMIN. " +
            "Успешное получение клиента")
    void testGetClientByDtoWhenJwtAdmin() {
        ClientResponseDto client = clientService.create(
                new ClientPostRequestDto(999L,"OLEG" ,
                        "BOBROV", null, null)
        );
        ClientGetRequestDto clientGetRequestDto = new ClientGetRequestDto(client.id(),
                null, null, null, null);
        ResponseEntity<ClientResponseDto> response = restTemplate.exchange(
                "/clients/me",
                HttpMethod.GET,
                new HttpEntity<>(clientGetRequestDto, headerAdmin),
                ClientResponseDto.class
        );

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
    }

    @Test
    @DisplayName("Проверка получения клиента по DTO из Redis. " +
            "Случай, когда переданный JWT токен соответствует пользователю с ролью USER. " +
            "Успешное получение клиента из кеша Redis")
    void testGetClientByDtoFromRedis() {
        ClientResponseDto client = clientService.create(
                new ClientPostRequestDto(999L,"OLEG" ,
                        "BOBROV", null, null)
        );
        ClientGetRequestDto clientGetRequestDto = new ClientGetRequestDto(client.id(),
                null, null, null, null);
        //Запись в Redis
        clientController.getClientByDtoData(clientGetRequestDto);
        //Удаление из бд. Должны получить клиента, так как он был записан в кеш Redis
        clientRepository.deleteById(client.id());

        ResponseEntity<ClientResponseDto> response = restTemplate.exchange(
                "/clients/me",
                HttpMethod.GET,
                new HttpEntity<>(clientGetRequestDto, headerUser),
                ClientResponseDto.class
        );

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
    }

    @Test
    @DisplayName("Проверка получения клиента по DTO. " +
            "Случай, когда переданный JWT токен соответствует пользователю с ролью USER. " +
            "Провальное получение клиента, невалидная DTO")
    void testGetClientByInvalidDto() {
        ClientGetRequestDto clientGetRequestDto = new ClientGetRequestDto(null,
                null, null, null, null);
        ResponseEntity<String> response = restTemplate.exchange(
                "/clients/me",
                HttpMethod.GET,
                new HttpEntity<>(clientGetRequestDto, headerUser),
                String.class
        );

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
    }

    @Test
    @DisplayName("Проверка получения клиента по DTO. " +
            "Случай, когда переданный JWT токен соответствует пользователю с ролью USER. " +
            "Провальное получение клиента, клиент не найден")
    void testGetClientByDtoWhenNotFound() {
        ClientGetRequestDto clientGetRequestDto = new ClientGetRequestDto(99999L,
                null, null, null, null);
        ResponseEntity<String> response = restTemplate.exchange(
                "/clients/me",
                HttpMethod.GET,
                new HttpEntity<>(clientGetRequestDto, headerUser),
                String.class
        );

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
    }

    @Test
    @DisplayName("Проверка получения клиентов по пагинации. " +
            "Случай, когда JWT токен отсутсвует. " +
            "Провал при получении клиента")
    void testGetClientsWhenNoJwt() {
        clientService.create(
                new ClientPostRequestDto(999L,"OLEG" ,
                        "BOBROV", null, null)
        );
        ResponseEntity<String> response = restTemplate.exchange(
                "/clients",
                HttpMethod.GET,
                null,
                String.class
        );

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.UNAUTHORIZED);
    }

    @Test
    @DisplayName("Проверка получения клиентов по пагинации. " +
            "Случай, когда переданный JWT токен не рабочий. " +
            "Провал при получении клиента")
    void testGetClientsWhenJwtInvalid() {
        HttpHeaders headerInvalid = new HttpHeaders();
        String jwtTokenInvalid = jwtService.generateAccessToken(Role.USER).substring(0, 70);
        headerInvalid.setBearerAuth(jwtTokenInvalid);
        clientService.create(
                new ClientPostRequestDto(999L,"OLEG" ,
                        "BOBROV", null, null)
        );
        ResponseEntity<String> response = restTemplate.exchange(
                "/clients",
                HttpMethod.GET,
                new HttpEntity<>(headerInvalid),
                String.class
        );

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.UNAUTHORIZED);
    }

    @Test
    @DisplayName("Проверка получения клиентов по пагинации. " +
            "Случай, когда переданный JWT токен соответствует пользователю с ролью USER. " +
            "Успешное получение клиента")
    void testGetClientsDtoWhenJwtUser() {
        clientService.create(
                new ClientPostRequestDto(999L,"OLEG" ,
                        "BOBROV", null, null)
        );
        ResponseEntity<String> response = restTemplate.exchange(
                "/clients",
                HttpMethod.GET,
                new HttpEntity<>(headerUser),
                String.class
        );

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.FORBIDDEN);
    }

    @Test
    @DisplayName("Проверка получения клиентов по пагинации. " +
            "Случай, когда переданный JWT токен соответствует пользователю с ролью ADMIN. " +
            "Успешное получение клиента")
    void testGetClientsWhenJwtAdmin() {
        clientService.create(
                new ClientPostRequestDto(999L,"OLEG" ,
                        "BOBROV", null, null)
        );
        ResponseEntity<List<ClientResponseDto>> response = restTemplate.exchange(
                "/clients",
                HttpMethod.GET,
                new HttpEntity<>(headerAdmin),
                new ParameterizedTypeReference<>() {}
        );

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
    }

    @Test
    @DisplayName("Проверка получения клиентов по пагинации. " +
            "Случай, когда переданный JWT токен соответствует пользователю с ролью ADMIN. " +
            "Успешное получение клиента с кастомными параметрами пагинации")
    void testGetClientsWhenPageTwoWithSizeOne() {
        clientService.create(
                new ClientPostRequestDto(999L,"OLEG" ,
                        "BOBROV", null, null)
        );
        ClientResponseDto client2 = clientService.create(
                new ClientPostRequestDto(999L,"OLEG" ,
                        "BOBROV", null, null)
        );
        int page = 1;
        int size = 1;
        ResponseEntity<List<ClientResponseDto>> response = restTemplate.exchange(
                "/clients?page={page}&size={size}",
                HttpMethod.GET,
                new HttpEntity<>(headerAdmin),
                new ParameterizedTypeReference<>() {},
                page,
                size
        );

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        //Проверка, что при запросе, будет получена вторая страница пагинации размером 1 объекта
        //То есть будет получен второй клиент, а первый нет
        assertEquals(client2.id(), response.getBody().get(0).id());
    }

    @Test
    @DisplayName("Проверка удаления клиента по ID. " +
            "Случай, когда JWT отсутсвует. " +
            "Провальное удаление клиента")
    void testDeleteClientByIdWhenNoJwt() {
        ClientResponseDto client = clientService.create(
                new ClientPostRequestDto(999L,"OLEG" ,
                        "BOBROV", null, null)
        );
        assertEquals(1, clientRepository.findAll().size());
        assertEquals(1, clientOutboxRepository.findAll().size());
        ResponseEntity<String> response = restTemplate.exchange(
                "/clients/{clientId}",
                HttpMethod.DELETE,
                null,
                String.class,
                client.id()
        );

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.UNAUTHORIZED);
        assertEquals(1, clientRepository.findAll().size());
    }

    @Test
    @DisplayName("Проверка удаления клиента по ID. " +
            "Случай, когда переданный JWT токен не рабочий. " +
            "Провальное удаление клиента")
    void testDeleteClientByIdWhenJwtInvalid() {
        HttpHeaders headerInvalid = new HttpHeaders();
        String jwtTokenInvalid = jwtService.generateAccessToken(Role.USER).substring(0, 70);
        headerInvalid.setBearerAuth(jwtTokenInvalid);
        ClientResponseDto client = clientService.create(
                new ClientPostRequestDto(999L,"OLEG" ,
                        "BOBROV", null, null)
        );
        assertEquals(1, clientRepository.findAll().size());
        assertEquals(1, clientOutboxRepository.findAll().size());
        ResponseEntity<String> response = restTemplate.exchange(
                "/clients/{clientId}",
                HttpMethod.DELETE,
                new HttpEntity<>(headerInvalid),
                String.class,
                client.id()
        );

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.UNAUTHORIZED);
        assertEquals(1, clientRepository.findAll().size());
    }

    @Test
    @DisplayName("Проверка удаления клиента по ID. " +
            "Случай, когда переданный JWT токен соответствует пользователю с ролью USER. " +
            "Провальное удаление клиента")
    void testDeleteClientByIdWhenJwtUser() {
        ClientResponseDto client = clientService.create(
                new ClientPostRequestDto(999L,"OLEG" ,
                        "BOBROV", null, null)
        );
        assertEquals(1, clientRepository.findAll().size());
        assertEquals(1, clientOutboxRepository.findAll().size());
        ResponseEntity<String> response = restTemplate.exchange(
                "/clients/{clientId}",
                HttpMethod.DELETE,
                new HttpEntity<>(headerUser),
                String.class,
                client.id()
        );
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.FORBIDDEN);
        assertEquals(1, clientRepository.findAll().size());
    }

    @Test
    @DisplayName("Проверка удаления клиента по ID. " +
            "Случай, когда переданный JWT токен соответствует пользователю с ролью ADMIN. " +
            "Провальное удаление клиента")
    void testDeleteClientByIdWhenJwtAdmin() {
        ClientResponseDto client = clientService.create(
                new ClientPostRequestDto(999L,"OLEG" ,
                        "BOBROV", null, null)
        );
        assertEquals(1, clientRepository.findAll().size());
        assertEquals(1, clientOutboxRepository.findAll().size());
        ResponseEntity<Void> response = restTemplate.exchange(
                "/clients/{clientId}",
                HttpMethod.DELETE,
                new HttpEntity<>(headerAdmin),
                Void.class,
                client.id()
        );

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertEquals(0, clientRepository.findAll().size());
    }
}