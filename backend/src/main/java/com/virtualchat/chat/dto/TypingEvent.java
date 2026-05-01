package com.virtualchat.chat.dto;

public record TypingEvent(Long roomId, String username, boolean typing) {
}
