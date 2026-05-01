package com.virtualchat.sos.entity;

import com.virtualchat.user.entity.AppUser;
import jakarta.persistence.*;

import java.time.Instant;

@Entity
@Table(name = "sos_incidents")
public class SosIncident {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    private AppUser initiator;

    @Column(nullable = false, unique = true)
    private String incidentKey;

    @Column(nullable = false)
    private String callRoomKey;

    @Column(nullable = false)
    private boolean active = true;

    @Column(nullable = false)
    private Instant createdAt = Instant.now();

    public Long getId() { return id; }
    public AppUser getInitiator() { return initiator; }
    public void setInitiator(AppUser initiator) { this.initiator = initiator; }
    public String getIncidentKey() { return incidentKey; }
    public void setIncidentKey(String incidentKey) { this.incidentKey = incidentKey; }
    public String getCallRoomKey() { return callRoomKey; }
    public void setCallRoomKey(String callRoomKey) { this.callRoomKey = callRoomKey; }
    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }
    public Instant getCreatedAt() { return createdAt; }
}
