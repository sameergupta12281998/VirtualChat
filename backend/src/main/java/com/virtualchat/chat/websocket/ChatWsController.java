package com.virtualchat.chat.websocket;

import com.virtualchat.chat.dto.ChatMessageResponse;
import com.virtualchat.chat.dto.SendMessageRequest;
import com.virtualchat.chat.dto.TypingEvent;
import com.virtualchat.chat.service.ChatService;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Controller;

@Controller
public class ChatWsController {

    private final ChatService chatService;
    private final SimpMessagingTemplate messagingTemplate;

    public ChatWsController(ChatService chatService, SimpMessagingTemplate messagingTemplate) {
        this.chatService = chatService;
        this.messagingTemplate = messagingTemplate;
    }

    @MessageMapping("/chat/send")
    public void send(@Payload WsSendMessage payload) {
        SendMessageRequest request = new SendMessageRequest(payload.roomId(), payload.type(), payload.content(), payload.mediaMetadata());
        ChatMessageResponse message = chatService.sendMessage(request, payload.senderUsername());
        messagingTemplate.convertAndSend("/topic/chat/" + payload.roomId(), message);
    }

    @MessageMapping("/chat/typing")
    public void typing(@Payload TypingEvent event) {
        messagingTemplate.convertAndSend("/topic/chat/" + event.roomId() + "/typing", event);
    }

    public record WsSendMessage(Long roomId,
                                com.virtualchat.chat.entity.MessageType type,
                                String content,
                                String mediaMetadata,
                                String senderUsername) {
    }
}
