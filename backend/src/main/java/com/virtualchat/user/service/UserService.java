package com.virtualchat.user.service;

import com.virtualchat.user.dto.UserProfileResponse;
import com.virtualchat.user.entity.AppUser;
import com.virtualchat.user.entity.EmergencyContact;
import com.virtualchat.user.repository.AppUserRepository;
import com.virtualchat.user.repository.EmergencyContactRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class UserService {

    private final AppUserRepository appUserRepository;
    private final EmergencyContactRepository emergencyContactRepository;

    public UserService(AppUserRepository appUserRepository,
                       EmergencyContactRepository emergencyContactRepository) {
        this.appUserRepository = appUserRepository;
        this.emergencyContactRepository = emergencyContactRepository;
    }

    public AppUser findByUsernameOrThrow(String username) {
        return appUserRepository.findByUsername(username)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
    }

    public AppUser findByIdOrThrow(Long userId) {
        return appUserRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
    }

    public List<UserProfileResponse> listUsers() {
        return appUserRepository.findAll().stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional
    public List<UserProfileResponse> setEmergencyContacts(String username, List<Long> contactUserIds) {
        AppUser owner = findByUsernameOrThrow(username);
        emergencyContactRepository.deleteByOwnerId(owner.getId());

        List<EmergencyContact> contacts = contactUserIds.stream().distinct().map(id -> {
            AppUser contact = findByIdOrThrow(id);
            EmergencyContact item = new EmergencyContact();
            item.setOwner(owner);
            item.setContact(contact);
            return item;
        }).toList();

        emergencyContactRepository.saveAll(contacts);
        return getEmergencyContacts(username);
    }

    public List<UserProfileResponse> getEmergencyContacts(String username) {
        AppUser owner = findByUsernameOrThrow(username);
        return emergencyContactRepository.findByOwnerId(owner.getId()).stream()
                .map(EmergencyContact::getContact)
                .map(this::toResponse)
                .toList();
    }

    private UserProfileResponse toResponse(AppUser user) {
        return new UserProfileResponse(user.getId(), user.getUsername(), user.getEmail(), user.getRole());
    }
}
