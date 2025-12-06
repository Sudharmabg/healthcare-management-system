package com.healthcare.appointmentservice.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "appointment_audit")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class AppointmentAudit {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private UUID id;

    @Column(name = "appointment_id", nullable = false)
    private UUID appointmentId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private AuditAction action;

    @Column(name = "changed_by", nullable = false)
    private Long changedBy;

    @CreationTimestamp
    private LocalDateTime timestamp;

    public enum AuditAction {
        BOOKED, UPDATED, CANCELLED, RESCHEDULED
    }
}