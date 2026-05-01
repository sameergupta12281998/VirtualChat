package com.virtualchat.user.dto;

import jakarta.validation.constraints.NotEmpty;

import java.util.List;

public record EmergencyContactRequest(@NotEmpty List<Long> contactUserIds) {
}
