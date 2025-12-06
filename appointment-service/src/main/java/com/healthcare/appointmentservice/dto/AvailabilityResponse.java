package com.healthcare.appointmentservice.dto;

import com.healthcare.appointmentservice.entity.DoctorAvailability;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AvailabilityResponse {

    private UUID availabilityId;
    private Long doctorId;
    private LocalDateTime availableFrom;
    private LocalDateTime availableTo;
    private String recurrenceRule;

    public static AvailabilityResponse from(DoctorAvailability availability) {
        return new AvailabilityResponse(
                availability.getAvailabilityId(),
                availability.getDoctorId(),
                availability.getAvailableFrom(),
                availability.getAvailableTo(),
                availability.getRecurrenceRule()
        );
    }
}