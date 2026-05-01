package com.virtualchat.call.entity;

import jakarta.persistence.*;

import java.time.Instant;

@Entity
@Table(name = "call_rooms")
public class CallRoom {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String roomKey;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private CallRoomType type;

    @Column(nullable = false)
    private boolean audioEnabled = true;

    @Column(nullable = false)
    private Instant createdAt = Instant.now();

    public Long getId() { return id; }
    public String getRoomKey() { return roomKey; }
    public void setRoomKey(String roomKey) { this.roomKey = roomKey; }
    public CallRoomType getType() { return type; }
    public void setType(CallRoomType type) { this.type = type; }
    public boolean isAudioEnabled() { return audioEnabled; }
    public void setAudioEnabled(boolean audioEnabled) { this.audioEnabled = audioEnabled; }
    public Instant getCreatedAt() { return createdAt; }
}
