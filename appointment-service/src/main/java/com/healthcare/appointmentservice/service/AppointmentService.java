package com.healthcare.appointmentservice.service;

import com.healthcare.appointmentservice.dto.AppointmentRequest;
import com.healthcare.appointmentservice.dto.AppointmentResponse;
import com.healthcare.appointmentservice.entity.Appointment;
import com.healthcare.appointmentservice.entity.AppointmentAudit;
import com.healthcare.appointmentservice.exception.AppointmentException;
import com.healthcare.appointmentservice.repository.AppointmentAuditRepository;
import com.healthcare.appointmentservice.repository.AppointmentRepository;
import com.healthcare.appointmentservice.repository.DoctorAvailabilityRepository;
import com.healthcare.appointmentservice.security.UserPrincipal;
import com.healthcare.appointmentservice.dto.UserSearchResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AppointmentService {

    private final AppointmentRepository appointmentRepository;
    private final DoctorAvailabilityRepository availabilityRepository;
    private final AppointmentAuditRepository auditRepository;
    private final AuthService authService;

    @Transactional
    @PreAuthorize("hasRole('PATIENT')")
    public AppointmentResponse bookAppointment(AppointmentRequest request, UserPrincipal user) {
        // Check if doctor is available
        if (availabilityRepository.findByDoctorIdAndTimeSlot(request.getDoctorId(), request.getAppointmentTime()).isEmpty()) {
            throw AppointmentException.doctorNotAvailable();
        }

        // Check if slot is already booked
        if (appointmentRepository.existsByDoctorIdAndAppointmentTimeAndStatusNot(request.getDoctorId(), request.getAppointmentTime())) {
            throw AppointmentException.timeSlotBooked();
        }

        Appointment appointment = new Appointment();
        appointment.setPatientId(user.getUserId());
        appointment.setDoctorId(request.getDoctorId());
        appointment.setAppointmentTime(request.getAppointmentTime());
        appointment.setStatus(Appointment.AppointmentStatus.BOOKED);

        appointment = appointmentRepository.save(appointment);

        // Create audit log
        createAuditLog(appointment.getAppointmentId(), AppointmentAudit.AuditAction.BOOKED, user.getUserId());

        return AppointmentResponse.from(appointment);
    }

    @Transactional
    @PreAuthorize("hasRole('PATIENT')")
    @CacheEvict(value = "appointments", key = "#appointmentId")
    public AppointmentResponse rescheduleAppointment(UUID appointmentId, LocalDateTime newTime, UserPrincipal user) {
        Appointment appointment = appointmentRepository.findById(appointmentId)
                .orElseThrow(() -> AppointmentException.appointmentNotFound());

        if (!appointment.getPatientId().equals(user.getUserId())) {
            throw AppointmentException.unauthorizedAccess("You can only reschedule your own appointments");
        }

        // Check availability for new time
        if (availabilityRepository.findByDoctorIdAndTimeSlot(appointment.getDoctorId(), newTime).isEmpty()) {
            throw AppointmentException.doctorNotAvailable();
        }

        appointment.setAppointmentTime(newTime);
        appointment.setStatus(Appointment.AppointmentStatus.RESCHEDULED);
        appointment = appointmentRepository.save(appointment);

        createAuditLog(appointmentId, AppointmentAudit.AuditAction.RESCHEDULED, user.getUserId());

        return AppointmentResponse.from(appointment);
    }

    @Transactional
    @PreAuthorize("hasRole('PATIENT') or hasRole('DOCTOR') or hasRole('ADMIN')")
    @CacheEvict(value = "appointments", key = "#appointmentId")
    public void cancelAppointment(UUID appointmentId, UserPrincipal user) {
        Appointment appointment = appointmentRepository.findById(appointmentId)
                .orElseThrow(() -> new RuntimeException("Appointment not found"));

        // Check authorization
        if (user.getRole().equals("PATIENT") && !appointment.getPatientId().equals(user.getUserId())) {
            throw new RuntimeException("You can only cancel your own appointments");
        }
        if (user.getRole().equals("DOCTOR") && !appointment.getDoctorId().equals(user.getUserId())) {
            throw new RuntimeException("You can only cancel appointments with your patients");
        }

        appointment.setStatus(Appointment.AppointmentStatus.CANCELLED);
        appointmentRepository.save(appointment);

        createAuditLog(appointmentId, AppointmentAudit.AuditAction.CANCELLED, user.getUserId());
    }

    @Cacheable(value = "appointments", key = "#appointmentId")
    public AppointmentResponse getAppointment(UUID appointmentId, UserPrincipal user) {
        Appointment appointment = appointmentRepository.findById(appointmentId)
                .orElseThrow(() -> new RuntimeException("Appointment not found"));

        // Check authorization
        if (user.getRole().equals("PATIENT") && !appointment.getPatientId().equals(user.getUserId())) {
            throw new RuntimeException("You can only view your own appointments");
        }
        if (user.getRole().equals("DOCTOR") && !appointment.getDoctorId().equals(user.getUserId())) {
            throw new RuntimeException("You can only view appointments with your patients");
        }

        return AppointmentResponse.from(appointment);
    }

    @Cacheable(value = "patientAppointments", key = "#patientId")
    public List<AppointmentResponse> getPatientAppointments(Long patientId, UserPrincipal user) {
        // Check authorization
        if (user.getRole().equals("PATIENT") && !user.getUserId().equals(patientId)) {
            throw new RuntimeException("You can only view your own appointments");
        }

        return appointmentRepository.findByPatientIdOrderByAppointmentTimeDesc(patientId)
                .stream()
                .map(AppointmentResponse::from)
                .collect(Collectors.toList());
    }

    @Cacheable(value = "doctorAppointments", key = "#doctorId")
    public List<AppointmentResponse> getDoctorAppointments(Long doctorId, UserPrincipal user) {
        // Check authorization
        if (user.getRole().equals("DOCTOR") && !user.getUserId().equals(doctorId)) {
            throw new RuntimeException("You can only view your own appointments");
        }

        return appointmentRepository.findByDoctorIdOrderByAppointmentTimeDesc(doctorId)
                .stream()
                .map(AppointmentResponse::from)
                .collect(Collectors.toList());
    }

    // Search methods
    @PreAuthorize("hasRole('DOCTOR') or hasRole('ADMIN')")
    public List<UserSearchResponse> searchPatients(String name) {
        return authService.searchUsers(name, "PATIENT");
    }

    @PreAuthorize("hasRole('PATIENT') or hasRole('ADMIN')")
    public List<UserSearchResponse> searchDoctors(String name) {
        return authService.searchUsers(name, "DOCTOR");
    }

    public List<AppointmentResponse> getMyAppointments(UserPrincipal user) {
        if (user.getRole().equals("PATIENT")) {
            return getPatientAppointments(user.getUserId(), user);
        } else if (user.getRole().equals("DOCTOR")) {
            return getDoctorAppointments(user.getUserId(), user);
        }
        throw AppointmentException.unauthorizedAccess("Invalid role for appointment access");
    }

    @PreAuthorize("hasRole('DOCTOR') or hasRole('ADMIN')")
    public List<AppointmentResponse> getAppointmentsByPatientName(String patientName) {
        List<UserSearchResponse> patients = authService.searchUsers(patientName, "PATIENT");
        if (patients.isEmpty()) {
            throw AppointmentException.appointmentNotFound();
        }
        
        return patients.stream()
                .flatMap(patient -> appointmentRepository.findByPatientIdOrderByAppointmentTimeDesc(patient.getId()).stream())
                .map(AppointmentResponse::from)
                .collect(Collectors.toList());
    }

    private void createAuditLog(UUID appointmentId, AppointmentAudit.AuditAction action, Long userId) {
        AppointmentAudit audit = new AppointmentAudit();
        audit.setAppointmentId(appointmentId);
        audit.setAction(action);
        audit.setChangedBy(userId);
        auditRepository.save(audit);
    }
}