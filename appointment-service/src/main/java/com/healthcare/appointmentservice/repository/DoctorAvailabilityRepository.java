package com.healthcare.appointmentservice.repository;

import com.healthcare.appointmentservice.entity.DoctorAvailability;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Repository
public interface DoctorAvailabilityRepository extends JpaRepository<DoctorAvailability, UUID> {

    List<DoctorAvailability> findByDoctorIdOrderByAvailableFromAsc(Long doctorId);

    @Query("SELECT da FROM DoctorAvailability da WHERE da.doctorId = :doctorId AND da.availableFrom <= :appointmentTime AND da.availableTo >= :appointmentTime")
    List<DoctorAvailability> findByDoctorIdAndTimeSlot(
            @Param("doctorId") Long doctorId,
            @Param("appointmentTime") LocalDateTime appointmentTime
    );
}