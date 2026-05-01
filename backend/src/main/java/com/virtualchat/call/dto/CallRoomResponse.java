package com.virtualchat.call.dto;

import com.virtualchat.call.entity.CallRoomType;

public record CallRoomResponse(String roomKey, CallRoomType type, boolean audioEnabled) {
}
