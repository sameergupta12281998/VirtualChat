package com.virtualchat.sos.dto;

import java.util.List;

public record SosResponse(
        String incidentKey,
        String callRoomKey,
        List<String> autoJoinedContacts
) {
}
