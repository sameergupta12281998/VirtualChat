package com.virtualchat.chat.entity;

import jakarta.persistence.*;

import java.time.Instant;

@Entity
@Table(name = "chat_rooms")
public class ChatRoom {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false)
    private boolean groupRoom;

    @Column(nullable = false)
    private Instant createdAt = Instant.now();

    public Long getId() { return id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public boolean isGroupRoom() { return groupRoom; }
    public void setGroupRoom(boolean groupRoom) { this.groupRoom = groupRoom; }
    public Instant getCreatedAt() { return createdAt; }
}
