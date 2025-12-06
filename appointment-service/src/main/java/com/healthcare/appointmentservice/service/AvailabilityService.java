package com.healthcare.appointmentservice.service;

import com.healthcare.appointmentservice.dto.AvailabilityRequest;
import com.healthcare.appointmentservice.dto.AvailabilityResponse;
import com.healthcare.appointmentservice.entity.DoctorAvailability;
import com.healthcare.appointmentservice.repository.DoctorAvailabilityRepository;
import com.healthcare.appointmentservice.security.UserPrincipal;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AvailabilityService {

    private final DoctorAvailabilityRepository availabilityRepository;

    @Transactional
    @PreAuthorize("hasRole('DOCTOR')")
    public AvailabilityResponse addAvailability(AvailabilityRequest request, UserPrincipal user) {
        if (request.getAvailableFrom().isAfter(request.getAvailableTo())) {
            throw new RuntimeException("Available from time must be before available to time");
        }

        DoctorAvailability availability = new DoctorAvailability();
        availability.setDoctorId(user.getUserId());
        availability.setAvailableFrom(request.getAvailableFrom());
        availability.setAvailableTo(request.getAvailableTo());
        availability.setRecurrenceRule(request.getRecurrenceRule());

        availability = availabilityRepository.save(availability);
        return AvailabilityResponse.from(availability);
    }

    @Cacheable(value = "doctorAvailability", key = "#doctorId")
    public List<AvailabilityResponse> getDoctorAvailability(Long doctorId) {
        return availabilityRepository.findByDoctorIdOrderByAvailableFromAsc(doctorId)
                .stream()
                .map(AvailabilityResponse::from)
                .collect(Collectors.toList());
    }
}