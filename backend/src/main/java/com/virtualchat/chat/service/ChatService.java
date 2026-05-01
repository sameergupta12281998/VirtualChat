package com.virtualchat.chat.service;

import com.virtualchat.chat.dto.ChatMessageResponse;
import com.virtualchat.chat.dto.CreateRoomRequest;
import com.virtualchat.chat.dto.SendMessageRequest;
import com.virtualchat.chat.entity.*;
import com.virtualchat.chat.repository.ChatMessageRepository;
import com.virtualchat.chat.repository.ChatRoomMemberRepository;
import com.virtualchat.chat.repository.ChatRoomRepository;
import com.virtualchat.notification.service.NotificationService;
import com.virtualchat.user.entity.AppUser;
import com.virtualchat.user.service.UserService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ChatService {

    private final ChatRoomRepository chatRoomRepository;
    private final ChatRoomMemberRepository chatRoomMemberRepository;
    private final ChatMessageRepository chatMessageRepository;
    private final UserService userService;
    private final NotificationService notificationService;

    public ChatService(ChatRoomRepository chatRoomRepository,
                       ChatRoomMemberRepository chatRoomMemberRepository,
                       ChatMessageRepository chatMessageRepository,
                       UserService userService,
                       NotificationService notificationService) {
        this.chatRoomRepository = chatRoomRepository;
        this.chatRoomMemberRepository = chatRoomMemberRepository;
        this.chatMessageRepository = chatMessageRepository;
        this.userService = userService;
        this.notificationService = notificationService;
    }

    @Transactional
    public Long createRoom(CreateRoomRequest request, String creatorUsername) {
        ChatRoom room = new ChatRoom();
        room.setName(request.name());
        room.setGroupRoom(request.groupRoom());
        ChatRoom saved = chatRoomRepository.save(room);

        AppUser creator = userService.findByUsernameOrThrow(creatorUsername);
        ChatRoomMember owner = new ChatRoomMember();
        owner.setRoom(saved);
        owner.setUser(creator);
        chatRoomMemberRepository.save(owner);

        request.memberIds().stream().distinct().forEach(memberId -> {
            AppUser user = userService.findByIdOrThrow(memberId);
            if (!user.getId().equals(creator.getId())) {
                ChatRoomMember member = new ChatRoomMember();
                member.setRoom(saved);
                member.setUser(user);
                chatRoomMemberRepository.save(member);
            }
        });

        return saved.getId();
    }

    @Transactional
    public ChatMessageResponse sendMessage(SendMessageRequest request, String senderUsername) {
        AppUser sender = userService.findByUsernameOrThrow(senderUsername);

        if (!chatRoomMemberRepository.existsByRoomIdAndUserId(request.roomId(), sender.getId())) {
            throw new IllegalArgumentException("Sender is not a member of this room");
        }

        ChatRoom room = chatRoomRepository.findById(request.roomId())
                .orElseThrow(() -> new IllegalArgumentException("Room not found"));

        ChatMessage message = new ChatMessage();
        message.setRoom(room);
        message.setSender(sender);
        message.setType(request.type());
        message.setContent(request.content());
        message.setMediaMetadata(request.mediaMetadata());
        message.setStatus(MessageStatus.SENT);

        ChatMessage saved = chatMessageRepository.save(message);

        chatRoomMemberRepository.findByRoomId(request.roomId()).stream()
                .filter(member -> !member.getUser().getId().equals(sender.getId()))
                .forEach(member -> notificationService.chatAlert(member.getUser().getUsername(), sender.getUsername(), room.getId()));

        return toResponse(saved);
    }

    @Transactional
    public void markAsRead(Long messageId) {
        ChatMessage message = chatMessageRepository.findById(messageId)
                .orElseThrow(() -> new IllegalArgumentException("Message not found"));
        message.setStatus(MessageStatus.READ);
        chatMessageRepository.save(message);
    }

    public List<ChatMessageResponse> roomMessages(Long roomId) {
        return chatMessageRepository.findByRoomIdOrderByCreatedAtAsc(roomId).stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional
    public List<ChatMessageResponse> deliverOffline(String username) {
        AppUser user = userService.findByUsernameOrThrow(username);
        List<Long> roomIds = chatRoomMemberRepository.findByUserId(user.getId()).stream()
                .map(member -> member.getRoom().getId())
                .toList();

        List<ChatMessage> pending = roomIds.stream()
                .flatMap(roomId -> chatMessageRepository.findByRoomIdAndStatusIn(roomId, List.of(MessageStatus.SENT)).stream())
                .filter(message -> !message.getSender().getId().equals(user.getId()))
                .toList();

        pending.forEach(msg -> msg.setStatus(MessageStatus.DELIVERED));
        chatMessageRepository.saveAll(pending);

        return pending.stream().map(this::toResponse).toList();
    }

    private ChatMessageResponse toResponse(ChatMessage message) {
        return new ChatMessageResponse(
                message.getId(),
                message.getRoom().getId(),
                message.getSender().getUsername(),
                message.getType(),
                message.getContent(),
                message.getMediaMetadata(),
                message.getStatus(),
                message.getCreatedAt()
        );
    }
}
