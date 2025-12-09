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

@RestController
@RequestMapping("/api/users")
@CrossOrigin(origins = "*")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<User>> listUsers() {
        return ResponseEntity.ok(userService.findAll());
    }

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

