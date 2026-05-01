package com.virtualchat.user.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "emergency_contacts",
        uniqueConstraints = @UniqueConstraint(columnNames = {"owner_id", "contact_id"}))
public class EmergencyContact {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "owner_id")
    private AppUser owner;

    @ManyToOne(optional = false)
    @JoinColumn(name = "contact_id")
    private AppUser contact;

    public Long getId() { return id; }
    public AppUser getOwner() { return owner; }
    public void setOwner(AppUser owner) { this.owner = owner; }
    public AppUser getContact() { return contact; }
    public void setContact(AppUser contact) { this.contact = contact; }
}
