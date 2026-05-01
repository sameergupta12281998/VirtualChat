package com.virtualchat.user.repository;

import com.virtualchat.user.entity.EmergencyContact;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface EmergencyContactRepository extends JpaRepository<EmergencyContact, Long> {
    List<EmergencyContact> findByOwnerId(Long ownerId);
    void deleteByOwnerId(Long ownerId);
}
