package com.healthcare.appointmentservice.repository;

import com.healthcare.appointmentservice.entity.PatientVitals;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface PatientVitalsRepository extends JpaRepository<PatientVitals, UUID> {

    List<PatientVitals> findByAppointmentIdOrderByRecordedAtDesc(UUID appointmentId);

    List<PatientVitals> findByPatientIdOrderByRecordedAtDesc(Long patientId);
}