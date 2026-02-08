package gigabank.management.client.service.jwt;


import java.util.Set;

/**
 * record-класс для работы с ролями безопасности, передаваемыми в JWT токене
 */
public record JwtPrincipal(Set<String> roles) {}
