package com.stefas.kr_infochanel.controller;

import com.stefas.kr_infochanel.model.Role;
import com.stefas.kr_infochanel.model.User;
import com.stefas.kr_infochanel.service.UserService;
import jakarta.validation.constraints.NotNull;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * Контроллер для управления пользователями.
 * Предоставляет API для просмотра списка пользователей и изменения их ролей.
 * Доступен только для администраторов.
 *
 * @author stefas
 */
@RestController
@RequestMapping("/api/users")
@CrossOrigin(origins = "*")
public class UserController {

    private final UserService userService;

    /**
     * Конструктор контроллера пользователей.
     *
     * @param userService сервис для работы с пользователями
     */
    public UserController(UserService userService) {
        this.userService = userService;
    }

    /**
     * Возвращает список всех пользователей системы.
     * Доступен только для администраторов.
     *
     * @return список всех пользователей
     */
    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<User>> listUsers() {
        return ResponseEntity.ok(userService.findAll());
    }

    /**
     * Изменяет роль пользователя.
     * Доступен только для администраторов.
     *
     * @param id идентификатор пользователя
     * @param payload объект с полем "role", содержащим новую роль (VIEWER, EDITOR, ADMIN)
     * @return обновленный пользователь
     * @throws IllegalArgumentException если поле role отсутствует в запросе
     */
    @PatchMapping("/{id}/role")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<User> changeRole(@PathVariable Long id, @RequestBody Map<String, @NotNull String> payload) {
        String roleValue = payload.get("role");
        if (roleValue == null) {
            throw new IllegalArgumentException("Поле role обязательно");
        }
        Role role = Role.valueOf(roleValue);
        return ResponseEntity.ok(userService.updateRole(id, role));
    }
}

