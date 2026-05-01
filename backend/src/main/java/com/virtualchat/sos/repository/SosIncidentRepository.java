package com.virtualchat.sos.repository;

import com.virtualchat.sos.entity.SosIncident;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface SosIncidentRepository extends JpaRepository<SosIncident, Long> {
    Optional<SosIncident> findByIncidentKey(String incidentKey);
}
