package com.virtualchat.call.dto;

public record SignalMessage(
        String roomKey,
        String toUser,
        String fromUser,
        String signalType,
        String payload
) {
}
