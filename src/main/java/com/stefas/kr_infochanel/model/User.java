package com.stefas.kr_infochanel.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

/**
 * Сущность пользователя системы.
 * Представляет пользователя информационно-справочной системы телеканала.
 *
 * @author stefas
 */
@Entity
@Table(name = "users")
public class User {

    /**
     * Уникальный идентификатор пользователя.
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * Имя пользователя (логин).
     * Должно быть уникальным и не пустым.
     */
    @NotBlank
    @Column(nullable = false, unique = true, length = 64)
    private String username;

    /**
     * Хешированный пароль пользователя.
     * Игнорируется при сериализации в JSON.
     */
    @NotBlank
    @Column(nullable = false)
    @JsonIgnore
    private String password;

    /**
     * Полное имя пользователя.
     */
    @NotBlank
    @Column(nullable = false, length = 128)
    private String fullName;

    /**
     * Email адрес пользователя.
     * Должен быть уникальным и валидным.
     */
    @Email
    @Column(nullable = false, unique = true, length = 128)
    private String email;

    /**
     * Роль пользователя в системе.
     * По умолчанию - VIEWER.
     */
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 32)
    private Role role = Role.VIEWER;

    /**
     * Флаг активности пользователя.
     * Если false, пользователь не может войти в систему.
     */
    @Column(nullable = false)
    private boolean enabled = true;

    /**
     * Возвращает уникальный идентификатор пользователя.
     *
     * @return идентификатор пользователя
     */
    public Long getId() {
        return id;
    }

    /**
     * Устанавливает уникальный идентификатор пользователя.
     *
     * @param id идентификатор пользователя
     */
    public void setId(Long id) {
        this.id = id;
    }

    /**
     * Возвращает имя пользователя (логин).
     *
     * @return имя пользователя
     */
    public String getUsername() {
        return username;
    }

    /**
     * Устанавливает имя пользователя (логин).
     *
     * @param username имя пользователя
     */
    public void setUsername(String username) {
        this.username = username;
    }

    /**
     * Возвращает хешированный пароль пользователя.
     *
     * @return хешированный пароль
     */
    public String getPassword() {
        return password;
    }

    /**
     * Устанавливает хешированный пароль пользователя.
     *
     * @param password хешированный пароль
     */
    public void setPassword(String password) {
        this.password = password;
    }

    /**
     * Возвращает полное имя пользователя.
     *
     * @return полное имя
     */
    public String getFullName() {
        return fullName;
    }

    /**
     * Устанавливает полное имя пользователя.
     *
     * @param fullName полное имя
     */
    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    /**
     * Возвращает email адрес пользователя.
     *
     * @return email адрес
     */
    public String getEmail() {
        return email;
    }

    /**
     * Устанавливает email адрес пользователя.
     *
     * @param email email адрес
     */
    public void setEmail(String email) {
        this.email = email;
    }

    /**
     * Возвращает роль пользователя в системе.
     *
     * @return роль пользователя
     */
    public Role getRole() {
        return role;
    }

    /**
     * Устанавливает роль пользователя в системе.
     *
     * @param role роль пользователя
     */
    public void setRole(Role role) {
        this.role = role;
    }

    /**
     * Проверяет, активен ли пользователь.
     *
     * @return true, если пользователь активен, иначе false
     */
    public boolean isEnabled() {
        return enabled;
    }

    /**
     * Устанавливает флаг активности пользователя.
     *
     * @param enabled true, если пользователь активен, иначе false
     */
    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }
}

