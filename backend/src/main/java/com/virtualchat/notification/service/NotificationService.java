package com.virtualchat.notification.service;

import com.virtualchat.notification.dto.PushNotificationPayload;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
public class NotificationService {

    private static final Logger log = LoggerFactory.getLogger(NotificationService.class);
    private final StringRedisTemplate redisTemplate;

    public NotificationService(StringRedisTemplate redisTemplate) {
        this.redisTemplate = redisTemplate;
    }

    public PushNotificationPayload chatAlert(String targetUser, String sender, Long roomId) {
        var payload = new PushNotificationPayload(
                targetUser,
                "New message",
                "Message from " + sender,
                "CHAT_NEW_MESSAGE",
                Map.of("roomId", roomId.toString(), "sender", sender)
        );
        publish(payload);
        return payload;
    }

    public PushNotificationPayload sosAlert(String targetUser, String incidentKey, String callRoomKey) {
        var payload = new PushNotificationPayload(
                targetUser,
                "SOS Alert",
                "Emergency contact initiated SOS",
                "SOS_TRIGGERED",
                Map.of("incidentKey", incidentKey, "callRoomKey", callRoomKey)
        );
        publish(payload);
        return payload;
    }

    public void publish(PushNotificationPayload payload) {
        // Redis pub/sub channel can be consumed by a push worker that sends to FCM/APNS.
        String channel = "notifications:" + payload.targetUser();
        redisTemplate.convertAndSend(channel, payload.type() + "|" + payload.body());
        log.info("Notification queued for user={} type={}", payload.targetUser(), payload.type());
    }
}
