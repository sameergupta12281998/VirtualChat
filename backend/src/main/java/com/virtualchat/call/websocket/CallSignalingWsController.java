package com.virtualchat.call.websocket;

import com.virtualchat.call.dto.SignalMessage;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Controller;

@Controller
public class CallSignalingWsController {

    private final SimpMessagingTemplate messagingTemplate;

    public CallSignalingWsController(SimpMessagingTemplate messagingTemplate) {
        this.messagingTemplate = messagingTemplate;
    }

    @MessageMapping("/signal")
    public void signal(@Payload SignalMessage message) {
        if (message.toUser() != null && !message.toUser().isBlank()) {
            messagingTemplate.convertAndSend("/queue/signal/" + message.toUser(), message);
            return;
        }
        messagingTemplate.convertAndSend("/topic/signal/" + message.roomKey(), message);
    }
}
