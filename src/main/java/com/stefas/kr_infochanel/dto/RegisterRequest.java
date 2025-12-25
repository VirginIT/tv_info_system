package com.stefas.kr_infochanel.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * DTO для запроса регистрации нового пользователя.
 * Используется при создании нового аккаунта.
 *
 * @param username имя пользователя (логин), от 3 до 64 символов
 * @param password пароль пользователя, от 6 до 128 символов
 * @param fullName полное имя пользователя
 * @param email email адрес пользователя (должен быть валидным)
 * @author stefas
 */
public record RegisterRequest(
        @NotBlank @Size(min = 3, max = 64) String username,
        @NotBlank @Size(min = 6, max = 128) String password,
        @NotBlank String fullName,
        @Email String email
) {
}


