package com.healthcare.medicalrecords.service;

import com.healthcare.medicalrecords.entity.MedicalRecord;
import com.healthcare.medicalrecords.entity.VitalSigns;
import com.healthcare.medicalrecords.repository.MedicalRecordRepository;
import com.healthcare.medicalrecords.repository.VitalSignsRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class MedicalRecordService {
    
    private final MedicalRecordRepository medicalRecordRepository;
    private final VitalSignsRepository vitalSignsRepository;
    
    @Transactional
    @PreAuthorize("hasRole('DOCTOR')")
    public MedicalRecord createMedicalRecord(MedicalRecord record, Long doctorId) {
        record.setDoctorId(doctorId);
        record.setVisitDate(LocalDateTime.now());
        record.setRecordStatus(MedicalRecord.RecordStatus.DRAFT);
        
        MedicalRecord savedRecord = medicalRecordRepository.save(record);
        log.info("Medical record created for patient {} by doctor {}", 
            record.getPatientId(), doctorId);
        
        return savedRecord;
    }
    
    @Transactional
    @PreAuthorize("hasRole('DOCTOR')")
    public MedicalRecord updateMedicalRecord(UUID recordId, MedicalRecord updatedRecord, Long doctorId) {
        MedicalRecord existingRecord = medicalRecordRepository.findById(recordId)
            .orElseThrow(() -> new RuntimeException("Medical record not found"));
        
        if (!existingRecord.getDoctorId().equals(doctorId)) {
            throw new RuntimeException("You can only update your own medical records");
        }
        
        // Update fields
        existingRecord.setChiefComplaint(updatedRecord.getChiefComplaint());
        existingRecord.setHistoryOfPresentIllness(updatedRecord.getHistoryOfPresentIllness());
        existingRecord.setPhysicalExamination(updatedRecord.getPhysicalExamination());
        existingRecord.setDiagnosis(updatedRecord.getDiagnosis());
        existingRecord.setTreatmentPlan(updatedRecord.getTreatmentPlan());
        existingRecord.setPrescription(updatedRecord.getPrescription());
        existingRecord.setFollowUpInstructions(updatedRecord.getFollowUpInstructions());
        existingRecord.setNextAppointmentDate(updatedRecord.getNextAppointmentDate());
        
        return medicalRecordRepository.save(existingRecord);
    }
    
    @Transactional
    @PreAuthorize("hasRole('DOCTOR')")
    public MedicalRecord completeMedicalRecord(UUID recordId, Long doctorId) {
        MedicalRecord record = medicalRecordRepository.findById(recordId)
            .orElseThrow(() -> new RuntimeException("Medical record not found"));
        
        if (!record.getDoctorId().equals(doctorId)) {
            throw new RuntimeException("You can only complete your own medical records");
        }
        
        record.setRecordStatus(MedicalRecord.RecordStatus.COMPLETED);
        return medicalRecordRepository.save(record);
    }
    
    @PreAuthorize("hasRole('PATIENT') or hasRole('DOCTOR') or hasRole('ADMIN')")
    public List<MedicalRecord> getPatientMedicalHistory(Long patientId, Long requestingUserId, String role) {
        // Patients can only view their own records
        if ("PATIENT".equals(role) && !patientId.equals(requestingUserId)) {
            throw new RuntimeException("You can only view your own medical records");
        }
        
        return medicalRecordRepository.findByPatientIdOrderByVisitDateDesc(patientId);
    }
    
    @PreAuthorize("hasRole('DOCTOR')")
    public List<MedicalRecord> getDoctorMedicalRecords(Long doctorId) {
        return medicalRecordRepository.findByDoctorIdOrderByVisitDateDesc(doctorId);
    }
    
    @PreAuthorize("hasRole('DOCTOR') or hasRole('PATIENT')")
    public MedicalRecord getMedicalRecord(UUID recordId, Long requestingUserId, String role) {
        MedicalRecord record = medicalRecordRepository.findById(recordId)
            .orElseThrow(() -> new RuntimeException("Medical record not found"));
        
        // Authorization check
        if ("PATIENT".equals(role) && !record.getPatientId().equals(requestingUserId)) {
            throw new RuntimeException("You can only view your own medical records");
        }
        if ("DOCTOR".equals(role) && !record.getDoctorId().equals(requestingUserId)) {
            throw new RuntimeException("You can only view medical records you created");
        }
        
        return record;
    }
    
    @Transactional
    @PreAuthorize("hasRole('DOCTOR') or hasRole('NURSE')")
    public VitalSigns recordVitalSigns(UUID recordId, VitalSigns vitalSigns, Long recordedBy) {
        MedicalRecord record = medicalRecordRepository.findById(recordId)
            .orElseThrow(() -> new RuntimeException("Medical record not found"));
        
        vitalSigns.setMedicalRecord(record);
        vitalSigns.setRecordedBy(recordedBy);
        
        // Calculate BMI if height and weight are provided
        if (vitalSigns.getHeight() != null && vitalSigns.getWeight() != null) {
            double heightInMeters = vitalSigns.getHeight().doubleValue() / 100;
            double bmi = vitalSigns.getWeight().doubleValue() / (heightInMeters * heightInMeters);
            vitalSigns.setBmi(java.math.BigDecimal.valueOf(Math.round(bmi * 10.0) / 10.0));
        }
        
        return vitalSignsRepository.save(vitalSigns);
    }
    
    @PreAuthorize("hasRole('DOCTOR') or hasRole('PATIENT')")
    public List<VitalSigns> getPatientVitalSigns(Long patientId, Long requestingUserId, String role) {
        if ("PATIENT".equals(role) && !patientId.equals(requestingUserId)) {
            throw new RuntimeException("You can only view your own vital signs");
        }
        
        return vitalSignsRepository.findByPatientIdOrderByRecordedAtDesc(patientId);
    }
    
    @PreAuthorize("hasRole('DOCTOR')")
    public List<MedicalRecord> searchMedicalRecords(String diagnosis, LocalDateTime fromDate, LocalDateTime toDate) {
        if (diagnosis != null && fromDate != null && toDate != null) {
            return medicalRecordRepository.findByDiagnosisContainingAndVisitDateBetween(diagnosis, fromDate, toDate);
        } else if (diagnosis != null) {
            return medicalRecordRepository.findByDiagnosisContaining(diagnosis);
        } else if (fromDate != null && toDate != null) {
            return medicalRecordRepository.findByVisitDateBetween(fromDate, toDate);
        }
        return List.of();
    }
}