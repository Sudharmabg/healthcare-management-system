package com.healthcare.appointmentservice.dto;

import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AvailabilityRequest {

    @NotNull(message = "Available from time is required")
    @Future(message = "Available from time must be in the future")
    private LocalDateTime availableFrom;

    @NotNull(message = "Available to time is required")
    @Future(message = "Available to time must be in the future")
    private LocalDateTime availableTo;

    private String recurrenceRule;
}