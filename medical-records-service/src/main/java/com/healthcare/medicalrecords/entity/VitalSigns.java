package com.healthcare.medicalrecords.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "vital_signs")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class VitalSigns {
    
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private UUID vitalId;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "record_id", nullable = false)
    private MedicalRecord medicalRecord;
    
    @Column(name = "systolic_bp")
    private Integer systolicBP;
    
    @Column(name = "diastolic_bp")
    private Integer diastolicBP;
    
    @Column(name = "heart_rate")
    private Integer heartRate;
    
    @Column(name = "temperature", precision = 4, scale = 1)
    private BigDecimal temperature;
    
    @Column(name = "respiratory_rate")
    private Integer respiratoryRate;
    
    @Column(name = "oxygen_saturation")
    private Integer oxygenSaturation;
    
    @Column(name = "weight", precision = 5, scale = 2)
    private BigDecimal weight;
    
    @Column(name = "height", precision = 5, scale = 2)
    private BigDecimal height;
    
    @Column(name = "bmi", precision = 4, scale = 1)
    private BigDecimal bmi;
    
    @CreationTimestamp
    @Column(name = "recorded_at")
    private LocalDateTime recordedAt;
    
    @Column(name = "recorded_by")
    private Long recordedBy;
}