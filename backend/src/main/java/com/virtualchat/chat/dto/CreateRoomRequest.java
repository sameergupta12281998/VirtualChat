package com.virtualchat.chat.dto;

import jakarta.validation.constraints.NotBlank;

import java.util.List;

public record CreateRoomRequest(
        @NotBlank String name,
        boolean groupRoom,
        List<Long> memberIds
) {
}
