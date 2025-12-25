package com.stefas.kr_infochanel.dto;

import jakarta.validation.constraints.NotBlank;

/**
 * DTO для запроса аутентификации пользователя.
 * Используется при входе в систему.
 *
 * @param username имя пользователя (логин)
 * @param password пароль пользователя
 * @author stefas
 */
public record AuthRequest(
        @NotBlank String username,
        @NotBlank String password
) {
}


