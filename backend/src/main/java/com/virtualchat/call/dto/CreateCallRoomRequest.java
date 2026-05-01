package com.virtualchat.call.dto;

import com.virtualchat.call.entity.CallRoomType;
import jakarta.validation.constraints.NotNull;

public record CreateCallRoomRequest(
        @NotNull CallRoomType type,
        boolean audioEnabled
) {
}
