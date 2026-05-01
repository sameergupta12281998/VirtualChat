package com.virtualchat.call.service;

import com.virtualchat.call.dto.CallRoomResponse;
import com.virtualchat.call.entity.CallRoom;
import com.virtualchat.call.entity.CallRoomType;
import com.virtualchat.call.repository.CallRoomRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class CallService {

    private final CallRoomRepository callRoomRepository;
    private final ConcurrentHashMap<String, Set<String>> liveViewers = new ConcurrentHashMap<>();

    public CallService(CallRoomRepository callRoomRepository) {
        this.callRoomRepository = callRoomRepository;
    }

    @Transactional
    public CallRoomResponse createRoom(CallRoomType type, boolean audioEnabled) {
        CallRoom room = new CallRoom();
        room.setRoomKey(type.name().toLowerCase() + "-" + UUID.randomUUID().toString().substring(0, 8));
        room.setType(type);
        room.setAudioEnabled(audioEnabled);
        CallRoom saved = callRoomRepository.save(room);
        return new CallRoomResponse(saved.getRoomKey(), saved.getType(), saved.isAudioEnabled());
    }

    public CallRoomResponse findRoom(String roomKey) {
        CallRoom room = callRoomRepository.findByRoomKey(roomKey)
                .orElseThrow(() -> new IllegalArgumentException("Call room not found"));
        return new CallRoomResponse(room.getRoomKey(), room.getType(), room.isAudioEnabled());
    }

    public int viewerJoin(String roomKey, String username) {
        liveViewers.computeIfAbsent(roomKey, k -> ConcurrentHashMap.newKeySet()).add(username);
        return liveViewers.get(roomKey).size();
    }

    public int viewerLeave(String roomKey, String username) {
        Set<String> viewers = liveViewers.computeIfAbsent(roomKey, k -> ConcurrentHashMap.newKeySet());
        viewers.remove(username);
        return viewers.size();
    }

    public int viewerCount(String roomKey) {
        return liveViewers.getOrDefault(roomKey, Set.of()).size();
    }
}
