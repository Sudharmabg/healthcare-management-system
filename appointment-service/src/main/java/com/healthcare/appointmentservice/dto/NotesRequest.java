package com.healthcare.appointmentservice.dto;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class NotesRequest {

    @NotNull(message = "Appointment ID is required")
    private UUID appointmentId;

    private String notes;
    private String prescription;
}