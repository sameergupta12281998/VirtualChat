package com.virtualchat.user.dto;

import com.virtualchat.common.Role;

public record UserProfileResponse(
        Long id,
        String username,
        String email,
        Role role
) {
}
