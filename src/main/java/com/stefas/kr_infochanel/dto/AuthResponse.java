package com.stefas.kr_infochanel.dto;

import com.stefas.kr_infochanel.model.Role;

/**
 * DTO для ответа аутентификации.
 * Содержит JWT токен и информацию о пользователе после успешной аутентификации.
 *
 * @param token JWT токен для последующих запросов
 * @param username имя пользователя
 * @param role роль пользователя в системе
 * @author stefas
 */
public record AuthResponse(String token, String username, Role role) {
}


