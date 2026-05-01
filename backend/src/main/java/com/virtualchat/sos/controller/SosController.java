package com.virtualchat.sos.controller;

import com.virtualchat.common.ApiResponse;
import com.virtualchat.sos.dto.SosResponse;
import com.virtualchat.sos.service.SosService;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/sos")
public class SosController {

    private final SosService sosService;

    public SosController(SosService sosService) {
        this.sosService = sosService;
    }

    @PostMapping("/trigger")
    public ApiResponse<SosResponse> trigger(Authentication authentication) {
        return ApiResponse.ok("SOS triggered", sosService.trigger(authentication.getName()));
    }

    @PostMapping("/{incidentKey}/close")
    public ApiResponse<Void> close(@PathVariable String incidentKey) {
        sosService.close(incidentKey);
        return ApiResponse.ok("SOS closed", null);
    }
}
