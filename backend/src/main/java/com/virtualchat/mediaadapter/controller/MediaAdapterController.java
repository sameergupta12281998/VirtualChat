package com.virtualchat.mediaadapter.controller;

import com.virtualchat.common.ApiResponse;
import com.virtualchat.mediaadapter.service.MediaAdapterService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/media")
public class MediaAdapterController {

    private final MediaAdapterService mediaAdapterService;

    public MediaAdapterController(MediaAdapterService mediaAdapterService) {
        this.mediaAdapterService = mediaAdapterService;
    }

    @GetMapping("/ice")
    public ApiResponse<IceServerResponse> ice() {
        return ApiResponse.ok("ICE servers fetched", mediaAdapterService.iceServers());
    }

    @GetMapping("/config")
    public ApiResponse<Map<String, String>> config() {
        return ApiResponse.ok("Media config fetched", mediaAdapterService.mediaConfig());
    }
}
