package com.healthcare.appointmentservice.service;

import com.healthcare.appointmentservice.entity.AppointmentAudit;
import com.healthcare.appointmentservice.repository.AppointmentAuditRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AuditService {

    private final AppointmentAuditRepository auditRepository;

    @Cacheable(value = "appointmentAudit", key = "#appointmentId")
    @PreAuthorize("hasRole('ADMIN')")
    public List<AppointmentAudit> getAppointmentAudit(UUID appointmentId) {
        return auditRepository.findByAppointmentIdOrderByTimestampDesc(appointmentId);
    }
}