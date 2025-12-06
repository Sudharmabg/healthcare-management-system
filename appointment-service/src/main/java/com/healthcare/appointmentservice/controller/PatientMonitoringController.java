package com.healthcare.appointmentservice.controller;

import com.healthcare.appointmentservice.dto.NotesRequest;
import com.healthcare.appointmentservice.dto.VitalsRequest;
import com.healthcare.appointmentservice.entity.DoctorNotes;
import com.healthcare.appointmentservice.entity.PatientVitals;
import com.healthcare.appointmentservice.security.UserPrincipal;
import com.healthcare.appointmentservice.service.PatientMonitoringService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
public class PatientMonitoringController {

    private final PatientMonitoringService patientMonitoringService;

    @PostMapping("/vitals")
    public ResponseEntity<PatientVitals> addVitals(
            @Valid @RequestBody VitalsRequest request,
            @AuthenticationPrincipal UserPrincipal user) {
        PatientVitals vitals = patientMonitoringService.addVitals(request, user);
        return ResponseEntity.ok(vitals);
    }

    @PostMapping("/notes")
    public ResponseEntity<DoctorNotes> addNotes(
            @Valid @RequestBody NotesRequest request,
            @AuthenticationPrincipal UserPrincipal user) {
        DoctorNotes notes = patientMonitoringService.addNotes(request, user);
        return ResponseEntity.ok(notes);
    }

    @GetMapping("/notes/{patientId}")
    public ResponseEntity<List<DoctorNotes>> getPatientNotes(@PathVariable Long patientId) {
        List<DoctorNotes> notes = patientMonitoringService.getPatientNotes(patientId);
        return ResponseEntity.ok(notes);
    }
}