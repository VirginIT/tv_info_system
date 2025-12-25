package com.stefas.kr_infochanel;

import com.stefas.kr_infochanel.model.Role;
import com.stefas.kr_infochanel.model.User;
import com.stefas.kr_infochanel.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.security.crypto.password.PasswordEncoder;

/**
 * Главный класс Spring Boot приложения.
 * Информационно-справочная система телеканала для управления сеткой вещания,
 * пользователями и аналитикой.
 *
 * @author stefas
 */
@SpringBootApplication
public class KrInfoChanelApplication {

    /**
     * Точка входа в приложение.
     *
     * @param args аргументы командной строки
     */
    public static void main(String[] args) {
        SpringApplication.run(KrInfoChanelApplication.class, args);
    }

    /**
     * Инициализирует администратора по умолчанию при запуске приложения.
     * Создает пользователя с именем "admin", email "admin@channel.local" и паролем "admin123",
     * если такой пользователь еще не существует.
     *
     * @param userRepository репозиторий для работы с пользователями
     * @param passwordEncoder кодировщик паролей
     * @return CommandLineRunner для выполнения при старте приложения
     */
    @Bean
    CommandLineRunner initDefaultAdmin(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        return args -> userRepository.findByUsernameIgnoreCase("admin")
                .or(() -> userRepository.findByEmailIgnoreCase("admin@channel.local"))
                .ifPresentOrElse(user -> {}, () -> {
                    User admin = new User();
                    admin.setUsername("admin");
                    admin.setEmail("admin@channel.local");
                    admin.setFullName("Главный администратор");
                    admin.setRole(Role.ADMIN);
                    admin.setPassword(passwordEncoder.encode("admin123"));
                    userRepository.save(admin);
                });
    }
}
