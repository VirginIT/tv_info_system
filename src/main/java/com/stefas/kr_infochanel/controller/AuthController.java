package com.stefas.kr_infochanel.controller;

import com.stefas.kr_infochanel.dto.AuthRequest;
import com.stefas.kr_infochanel.dto.AuthResponse;
import com.stefas.kr_infochanel.dto.RegisterRequest;
import com.stefas.kr_infochanel.model.User;
import com.stefas.kr_infochanel.security.JwtService;
import com.stefas.kr_infochanel.service.UserService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * Контроллер для аутентификации и регистрации пользователей.
 * Обрабатывает запросы на вход в систему и регистрацию новых пользователей.
 *
 * @author stefas
 */
@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "*")
public class AuthController {

    private final AuthenticationManager authenticationManager;
    private final UserService userService;
    private final JwtService jwtService;

    /**
     * Конструктор контроллера аутентификации.
     *
     * @param authenticationManager менеджер аутентификации Spring Security
     * @param userService сервис для работы с пользователями
     * @param jwtService сервис для работы с JWT токенами
     */
    public AuthController(AuthenticationManager authenticationManager, UserService userService, JwtService jwtService) {
        this.authenticationManager = authenticationManager;
        this.userService = userService;
        this.jwtService = jwtService;
    }

    /**
     * Регистрирует нового пользователя в системе.
     * После успешной регистрации возвращает JWT токен для аутентификации.
     *
     * @param request данные для регистрации (username, password, fullName, email)
     * @return ответ с JWT токеном и информацией о пользователе
     */
    @PostMapping("/register")
    public ResponseEntity<AuthResponse> register(@Valid @RequestBody RegisterRequest request) {
        User user = userService.register(request);
        String token = jwtService.generateToken(user.getUsername(), Map.of("role", user.getRole()));
        return ResponseEntity.ok(new AuthResponse(token, user.getUsername(), user.getRole()));
    }

    /**
     * Аутентифицирует пользователя в системе.
     * Проверяет учетные данные и возвращает JWT токен при успешной аутентификации.
     *
     * @param request данные для входа (username, password)
     * @return ответ с JWT токеном и информацией о пользователе
     */
    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@Valid @RequestBody AuthRequest request) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.username(), request.password()));
        org.springframework.security.core.userdetails.User principal =
                (org.springframework.security.core.userdetails.User) authentication.getPrincipal();

        User user = userService.findByUsername(principal.getUsername());
        String token = jwtService.generateToken(user.getUsername(), Map.of("role", user.getRole()));
        return ResponseEntity.ok(new AuthResponse(token, user.getUsername(), user.getRole()));
    }
}

