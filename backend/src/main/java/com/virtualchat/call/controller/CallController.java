package com.virtualchat.call.controller;

import com.virtualchat.call.dto.CallRoomResponse;
import com.virtualchat.call.dto.CreateCallRoomRequest;
import com.virtualchat.call.service.CallService;
import com.virtualchat.common.ApiResponse;
import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/calls")
public class CallController {

    private final CallService callService;

    public CallController(CallService callService) {
        this.callService = callService;
    }

    @PostMapping("/rooms")
    public ApiResponse<CallRoomResponse> createRoom(@Valid @RequestBody CreateCallRoomRequest request) {
        return ApiResponse.ok("Call room created", callService.createRoom(request.type(), request.audioEnabled()));
    }

    @GetMapping("/rooms/{roomKey}")
    public ApiResponse<CallRoomResponse> room(@PathVariable String roomKey) {
        return ApiResponse.ok("Call room fetched", callService.findRoom(roomKey));
    }

    @PostMapping("/rooms/{roomKey}/viewers/join")
    public ApiResponse<Map<String, Integer>> viewerJoin(@PathVariable String roomKey, Authentication authentication) {
        int count = callService.viewerJoin(roomKey, authentication.getName());
        return ApiResponse.ok("Viewer joined", Map.of("viewerCount", count));
    }

    @PostMapping("/rooms/{roomKey}/viewers/leave")
    public ApiResponse<Map<String, Integer>> viewerLeave(@PathVariable String roomKey, Authentication authentication) {
        int count = callService.viewerLeave(roomKey, authentication.getName());
        return ApiResponse.ok("Viewer left", Map.of("viewerCount", count));
    }
}
