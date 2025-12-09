package com.stefas.kr_infochanel.dto;

import com.stefas.kr_infochanel.model.Role;

public record AuthResponse(String token, String username, Role role) {
}


