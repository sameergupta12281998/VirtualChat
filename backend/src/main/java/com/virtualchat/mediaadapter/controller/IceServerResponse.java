package com.virtualchat.mediaadapter.controller;

import java.util.List;

public record IceServerResponse(List<IceServer> iceServers) {
    public record IceServer(List<String> urls, String username, String credential) {
    }
}
