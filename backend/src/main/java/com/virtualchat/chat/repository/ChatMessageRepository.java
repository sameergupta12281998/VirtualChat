package com.virtualchat.chat.repository;

import com.virtualchat.chat.entity.ChatMessage;
import com.virtualchat.chat.entity.MessageStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;

public interface ChatMessageRepository extends JpaRepository<ChatMessage, Long> {
    List<ChatMessage> findByRoomIdOrderByCreatedAtAsc(Long roomId);
    List<ChatMessage> findByRoomIdAndStatusIn(Long roomId, Collection<MessageStatus> statuses);
}
