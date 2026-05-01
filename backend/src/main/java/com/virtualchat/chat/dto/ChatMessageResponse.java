package com.virtualchat.chat.dto;

import com.virtualchat.chat.entity.MessageStatus;
import com.virtualchat.chat.entity.MessageType;

import java.time.Instant;

public record ChatMessageResponse(
        Long id,
        Long roomId,
        String sender,
        MessageType type,
        String content,
        String mediaMetadata,
        MessageStatus status,
        Instant createdAt
) {
}
