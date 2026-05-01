package com.virtualchat.user.controller;

import com.virtualchat.common.ApiResponse;
import com.virtualchat.user.dto.EmergencyContactRequest;
import com.virtualchat.user.dto.UserProfileResponse;
import com.virtualchat.user.service.UserService;
import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/me")
    public ApiResponse<UserProfileResponse> me(Authentication authentication) {
        var user = userService.findByUsernameOrThrow(authentication.getName());
        return ApiResponse.ok("Profile fetched", new UserProfileResponse(user.getId(), user.getUsername(), user.getEmail(), user.getRole()));
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<List<UserProfileResponse>> allUsers() {
        return ApiResponse.ok("Users fetched", userService.listUsers());
    }

    @PutMapping("/emergency-contacts")
    public ApiResponse<List<UserProfileResponse>> setEmergencyContacts(Authentication authentication,
                                                                       @Valid @RequestBody EmergencyContactRequest request) {
        return ApiResponse.ok(
                "Emergency contacts updated",
                userService.setEmergencyContacts(authentication.getName(), request.contactUserIds())
        );
    }

    @GetMapping("/emergency-contacts")
    public ApiResponse<List<UserProfileResponse>> emergencyContacts(Authentication authentication) {
        return ApiResponse.ok("Emergency contacts fetched", userService.getEmergencyContacts(authentication.getName()));
    }
}
