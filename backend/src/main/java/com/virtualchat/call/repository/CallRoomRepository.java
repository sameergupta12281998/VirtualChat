package com.virtualchat.call.repository;

import com.virtualchat.call.entity.CallRoom;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface CallRoomRepository extends JpaRepository<CallRoom, Long> {
    Optional<CallRoom> findByRoomKey(String roomKey);
}
