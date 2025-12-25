package com.stefas.kr_infochanel.repository;

import com.stefas.kr_infochanel.model.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

/**
 * Репозиторий для работы с пользователями.
 * Предоставляет методы для поиска пользователей по имени и email.
 *
 * @author stefas
 */
public interface UserRepository extends JpaRepository<User, Long> {
    /**
     * Находит пользователя по имени пользователя (без учета регистра).
     *
     * @param username имя пользователя
     * @return Optional с пользователем, если найден
     */
    Optional<User> findByUsernameIgnoreCase(String username);
    
    /**
     * Находит пользователя по email адресу (без учета регистра).
     *
     * @param email email адрес
     * @return Optional с пользователем, если найден
     */
    Optional<User> findByEmailIgnoreCase(String email);
    
    /**
     * Проверяет существование пользователя с указанным именем (без учета регистра).
     *
     * @param username имя пользователя
     * @return true, если пользователь существует
     */
    boolean existsByUsernameIgnoreCase(String username);
    
    /**
     * Проверяет существование пользователя с указанным email (без учета регистра).
     *
     * @param email email адрес
     * @return true, если пользователь существует
     */
    boolean existsByEmailIgnoreCase(String email);
}


