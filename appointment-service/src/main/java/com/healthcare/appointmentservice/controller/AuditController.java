package com.healthcare.appointmentservice.controller;

import com.healthcare.appointmentservice.entity.AppointmentAudit;
import com.healthcare.appointmentservice.service.AuditService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/audit")
@RequiredArgsConstructor
public class AuditController {

    private final AuditService auditService;

    @GetMapping("/{appointmentId}")
    public ResponseEntity<List<AppointmentAudit>> getAppointmentAudit(@PathVariable UUID appointmentId) {
        List<AppointmentAudit> auditLogs = auditService.getAppointmentAudit(appointmentId);
        return ResponseEntity.ok(auditLogs);
    }
}