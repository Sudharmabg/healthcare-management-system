package com.healthcare.appointmentservice.repository;

import com.healthcare.appointmentservice.entity.DoctorNotes;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface DoctorNotesRepository extends JpaRepository<DoctorNotes, UUID> {

    List<DoctorNotes> findByAppointmentIdOrderByCreatedAtDesc(UUID appointmentId);

    @Query("SELECT dn FROM DoctorNotes dn JOIN Appointment a ON dn.appointmentId = a.appointmentId WHERE a.patientId = :patientId ORDER BY dn.createdAt DESC")
    List<DoctorNotes> findByPatientIdOrderByCreatedAtDesc(@Param("patientId") Long patientId);
}