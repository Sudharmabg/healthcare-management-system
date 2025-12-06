package com.healthcare.appointmentservice.controller;

import com.healthcare.appointmentservice.dto.AppointmentRequest;
import com.healthcare.appointmentservice.dto.AppointmentResponse;
import com.healthcare.appointmentservice.dto.UserSearchResponse;
import com.healthcare.appointmentservice.security.UserPrincipal;
import com.healthcare.appointmentservice.service.AppointmentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/appointments")
@RequiredArgsConstructor
public class AppointmentController {

    private final AppointmentService appointmentService;

    @PostMapping
    public ResponseEntity<AppointmentResponse> bookAppointment(
            @Valid @RequestBody AppointmentRequest request,
            @AuthenticationPrincipal UserPrincipal user) {
        AppointmentResponse response = appointmentService.bookAppointment(request, user);
        return ResponseEntity.ok(response);
    }

    @PutMapping("/{id}")
    public ResponseEntity<AppointmentResponse> rescheduleAppointment(
            @PathVariable UUID id,
            @RequestBody Map<String, String> request,
            @AuthenticationPrincipal UserPrincipal user) {
        LocalDateTime newTime = LocalDateTime.parse(request.get("appointmentTime"));
        AppointmentResponse response = appointmentService.rescheduleAppointment(id, newTime, user);
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, String>> cancelAppointment(
            @PathVariable UUID id,
            @AuthenticationPrincipal UserPrincipal user) {
        appointmentService.cancelAppointment(id, user);
        return ResponseEntity.ok(Map.of("message", "Appointment cancelled successfully"));
    }

    @GetMapping("/{id}")
    public ResponseEntity<AppointmentResponse> getAppointment(
            @PathVariable UUID id,
            @AuthenticationPrincipal UserPrincipal user) {
        AppointmentResponse response = appointmentService.getAppointment(id, user);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/patient/{patientId}")
    public ResponseEntity<List<AppointmentResponse>> getPatientAppointments(
            @PathVariable Long patientId,
            @AuthenticationPrincipal UserPrincipal user) {
        List<AppointmentResponse> appointments = appointmentService.getPatientAppointments(patientId, user);
        return ResponseEntity.ok(appointments);
    }

    @GetMapping("/doctor/{doctorId}")
    public ResponseEntity<List<AppointmentResponse>> getDoctorAppointments(
            @PathVariable Long doctorId,
            @AuthenticationPrincipal UserPrincipal user) {
        List<AppointmentResponse> appointments = appointmentService.getDoctorAppointments(doctorId, user);
        return ResponseEntity.ok(appointments);
    }

    // Search endpoints
    @GetMapping("/search/patients")
    public ResponseEntity<List<UserSearchResponse>> searchPatients(
            @RequestParam String name,
            @AuthenticationPrincipal UserPrincipal user) {
        List<UserSearchResponse> patients = appointmentService.searchPatients(name);
        return ResponseEntity.ok(patients);
    }

    @GetMapping("/search/doctors")
    public ResponseEntity<List<UserSearchResponse>> searchDoctors(
            @RequestParam String name,
            @AuthenticationPrincipal UserPrincipal user) {
        List<UserSearchResponse> doctors = appointmentService.searchDoctors(name);
        return ResponseEntity.ok(doctors);
    }

    @GetMapping("/my")
    public ResponseEntity<List<AppointmentResponse>> getMyAppointments(
            @AuthenticationPrincipal UserPrincipal user) {
        List<AppointmentResponse> appointments = appointmentService.getMyAppointments(user);
        return ResponseEntity.ok(appointments);
    }

    @GetMapping("/search/by-patient")
    public ResponseEntity<List<AppointmentResponse>> getAppointmentsByPatientName(
            @RequestParam String patientName,
            @AuthenticationPrincipal UserPrincipal user) {
        List<AppointmentResponse> appointments = appointmentService.getAppointmentsByPatientName(patientName);
        return ResponseEntity.ok(appointments);
    }
}