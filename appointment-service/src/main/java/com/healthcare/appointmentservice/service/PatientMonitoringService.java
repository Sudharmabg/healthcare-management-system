package com.healthcare.appointmentservice.service;

import com.healthcare.appointmentservice.dto.NotesRequest;
import com.healthcare.appointmentservice.dto.VitalsRequest;
import com.healthcare.appointmentservice.entity.DoctorNotes;
import com.healthcare.appointmentservice.entity.PatientVitals;
import com.healthcare.appointmentservice.repository.DoctorNotesRepository;
import com.healthcare.appointmentservice.repository.PatientVitalsRepository;
import com.healthcare.appointmentservice.security.UserPrincipal;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class PatientMonitoringService {

    private final PatientVitalsRepository vitalsRepository;
    private final DoctorNotesRepository notesRepository;

    @Transactional
    @PreAuthorize("hasRole('DOCTOR')")
    public PatientVitals addVitals(VitalsRequest request, UserPrincipal user) {
        PatientVitals vitals = new PatientVitals();
        vitals.setAppointmentId(request.getAppointmentId());
        vitals.setPatientId(request.getPatientId());
        vitals.setBloodPressure(request.getBloodPressure());
        vitals.setHeartRate(request.getHeartRate());
        vitals.setTemperature(request.getTemperature());
        vitals.setSpo2(request.getSpo2());

        return vitalsRepository.save(vitals);
    }

    @Transactional
    @PreAuthorize("hasRole('DOCTOR')")
    public DoctorNotes addNotes(NotesRequest request, UserPrincipal user) {
        DoctorNotes notes = new DoctorNotes();
        notes.setAppointmentId(request.getAppointmentId());
        notes.setDoctorId(user.getUserId());
        notes.setNotes(request.getNotes());
        notes.setPrescription(request.getPrescription());

        return notesRepository.save(notes);
    }

    @Cacheable(value = "patientNotes", key = "#patientId")
    @PreAuthorize("hasRole('DOCTOR') or hasRole('ADMIN')")
    public List<DoctorNotes> getPatientNotes(Long patientId) {
        return notesRepository.findByPatientIdOrderByCreatedAtDesc(patientId);
    }
}