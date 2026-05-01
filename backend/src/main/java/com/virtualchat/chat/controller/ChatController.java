package com.virtualchat.chat.controller;

import com.virtualchat.chat.dto.ChatMessageResponse;
import com.virtualchat.chat.dto.CreateRoomRequest;
import com.virtualchat.chat.dto.SendMessageRequest;
import com.virtualchat.chat.service.ChatService;
import com.virtualchat.common.ApiResponse;
import jakarta.validation.Valid;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/chat")
public class ChatController {

    private final ChatService chatService;
    private final SimpMessagingTemplate messagingTemplate;

    public ChatController(ChatService chatService, SimpMessagingTemplate messagingTemplate) {
        this.chatService = chatService;
        this.messagingTemplate = messagingTemplate;
    }

    @PostMapping("/rooms")
    public ApiResponse<Map<String, Object>> createRoom(Authentication authentication,
                                                       @Valid @RequestBody CreateRoomRequest request) {
        Long roomId = chatService.createRoom(request, authentication.getName());
        return ApiResponse.ok("Room created", Map.of("roomId", roomId));
    }

    @PostMapping("/messages")
    public ApiResponse<ChatMessageResponse> sendMessage(Authentication authentication,
                                                        @Valid @RequestBody SendMessageRequest request) {
        ChatMessageResponse message = chatService.sendMessage(request, authentication.getName());
        messagingTemplate.convertAndSend("/topic/chat/" + request.roomId(), message);
        return ApiResponse.ok("Message sent", message);
    }

    @GetMapping("/rooms/{roomId}/messages")
    public ApiResponse<List<ChatMessageResponse>> roomMessages(@PathVariable Long roomId) {
        return ApiResponse.ok("Messages fetched", chatService.roomMessages(roomId));
    }

    @PostMapping("/messages/{messageId}/read")
    public ApiResponse<Void> read(@PathVariable Long messageId) {
        chatService.markAsRead(messageId);
        return ApiResponse.ok("Message marked as read", null);
    }

    @GetMapping("/offline")
    public ApiResponse<List<ChatMessageResponse>> offline(Authentication authentication) {
        return ApiResponse.ok("Offline messages delivered", chatService.deliverOffline(authentication.getName()));
    }
}
