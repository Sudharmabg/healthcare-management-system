package com.healthcare.appointmentservice.controller;

import com.healthcare.appointmentservice.dto.AvailabilityRequest;
import com.healthcare.appointmentservice.dto.AvailabilityResponse;
import com.healthcare.appointmentservice.dto.UserSearchResponse;
import com.healthcare.appointmentservice.security.UserPrincipal;
import com.healthcare.appointmentservice.service.AvailabilityService;
import com.healthcare.appointmentservice.service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/availability")
@RequiredArgsConstructor
public class AvailabilityController {

    private final AvailabilityService availabilityService;
    private final AuthService authService;

    @PostMapping
    public ResponseEntity<AvailabilityResponse> addAvailability(
            @Valid @RequestBody AvailabilityRequest request,
            @AuthenticationPrincipal UserPrincipal user) {
        AvailabilityResponse response = availabilityService.addAvailability(request, user);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{doctorId}")
    public ResponseEntity<List<AvailabilityResponse>> getDoctorAvailability(@PathVariable Long doctorId) {
        List<AvailabilityResponse> availability = availabilityService.getDoctorAvailability(doctorId);
        return ResponseEntity.ok(availability);
    }

    @GetMapping("/search/doctors")
    public ResponseEntity<List<UserSearchResponse>> searchDoctors(@RequestParam String name) {
        List<UserSearchResponse> doctors = authService.searchUsers(name, "DOCTOR");
        return ResponseEntity.ok(doctors);
    }

    @GetMapping("/search/by-name")
    public ResponseEntity<List<AvailabilityResponse>> getDoctorAvailabilityByName(@RequestParam String doctorName) {
        List<UserSearchResponse> doctors = authService.searchUsers(doctorName, "DOCTOR");
        if (doctors.isEmpty()) {
            return ResponseEntity.ok(List.of());
        }
        
        return doctors.stream()
                .findFirst()
                .map(doctor -> {
                    List<AvailabilityResponse> availability = availabilityService.getDoctorAvailability(doctor.getId());
                    return ResponseEntity.ok(availability);
                })
                .orElse(ResponseEntity.ok(List.of()));
    }
}