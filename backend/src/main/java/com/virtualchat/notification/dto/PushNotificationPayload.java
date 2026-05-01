package com.virtualchat.notification.dto;

import java.util.Map;

public record PushNotificationPayload(
        String targetUser,
        String title,
        String body,
        String type,
        Map<String, String> data
) {
}
