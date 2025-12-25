package com.stefas.kr_infochanel.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

/**
 * Конфигурация для кодирования паролей.
 * Предоставляет бин PasswordEncoder для хеширования паролей пользователей.
 *
 * @author stefas
 */
@Configuration
public class PasswordConfig {

    /**
     * Создает бин PasswordEncoder для хеширования паролей.
     * Использует алгоритм BCrypt.
     *
     * @return кодировщик паролей
     */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}


