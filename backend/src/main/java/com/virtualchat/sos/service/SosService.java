package com.virtualchat.sos.service;

import com.virtualchat.call.dto.CallRoomResponse;
import com.virtualchat.call.entity.CallRoomType;
import com.virtualchat.call.service.CallService;
import com.virtualchat.notification.service.NotificationService;
import com.virtualchat.sos.dto.SosResponse;
import com.virtualchat.sos.entity.SosIncident;
import com.virtualchat.sos.repository.SosIncidentRepository;
import com.virtualchat.user.service.UserService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
public class SosService {

    private final SosIncidentRepository sosIncidentRepository;
    private final UserService userService;
    private final CallService callService;
    private final NotificationService notificationService;

    public SosService(SosIncidentRepository sosIncidentRepository,
                      UserService userService,
                      CallService callService,
                      NotificationService notificationService) {
        this.sosIncidentRepository = sosIncidentRepository;
        this.userService = userService;
        this.callService = callService;
        this.notificationService = notificationService;
    }

    @Transactional
    public SosResponse trigger(String initiatorUsername) {
        var initiator = userService.findByUsernameOrThrow(initiatorUsername);
        CallRoomResponse room = callService.createRoom(CallRoomType.SOS, true);

        SosIncident incident = new SosIncident();
        incident.setInitiator(initiator);
        incident.setIncidentKey("sos-" + UUID.randomUUID().toString().substring(0, 10));
        incident.setCallRoomKey(room.roomKey());
        sosIncidentRepository.save(incident);

        var contacts = userService.getEmergencyContacts(initiatorUsername);
        contacts.forEach(contact -> notificationService.sosAlert(contact.username(), incident.getIncidentKey(), room.roomKey()));

        return new SosResponse(
                incident.getIncidentKey(),
                room.roomKey(),
                contacts.stream().map(contact -> contact.username()).toList()
        );
    }

    @Transactional
    public void close(String incidentKey) {
        SosIncident incident = sosIncidentRepository.findByIncidentKey(incidentKey)
                .orElseThrow(() -> new IllegalArgumentException("Incident not found"));
        incident.setActive(false);
        sosIncidentRepository.save(incident);
    }
}
