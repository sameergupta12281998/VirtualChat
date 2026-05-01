package com.virtualchat.mediaadapter.service;

import com.virtualchat.mediaadapter.controller.IceServerResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
public class MediaAdapterService {

    @Value("${media.mediasoup.base-url}")
    private String mediasoupBaseUrl;

    @Value("${media.ice.stun-url}")
    private String stunUrl;

    @Value("${media.ice.turn-url}")
    private String turnUrl;

    @Value("${media.ice.turn-username}")
    private String turnUsername;

    @Value("${media.ice.turn-password}")
    private String turnPassword;

    public IceServerResponse iceServers() {
        return new IceServerResponse(List.of(
                new IceServerResponse.IceServer(List.of(stunUrl), null, null),
                new IceServerResponse.IceServer(List.of(turnUrl), turnUsername, turnPassword)
        ));
    }

    public Map<String, String> mediaConfig() {
        return Map.of("mediasoupBaseUrl", mediasoupBaseUrl);
    }
}
