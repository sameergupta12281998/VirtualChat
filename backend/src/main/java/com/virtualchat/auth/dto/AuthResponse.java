package com.virtualchat.auth.dto;

import com.virtualchat.common.Role;

public record AuthResponse(
        String accessToken,
        String refreshToken,
        String username,
        Role role
) {
}
