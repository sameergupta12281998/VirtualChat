package com.virtualchat.chat.dto;

import com.virtualchat.chat.entity.MessageType;
import jakarta.validation.constraints.NotNull;

public record SendMessageRequest(
        @NotNull Long roomId,
        @NotNull MessageType type,
        String content,
        String mediaMetadata
) {
}
