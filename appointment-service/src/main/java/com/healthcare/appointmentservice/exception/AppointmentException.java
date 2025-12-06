package com.healthcare.appointmentservice.exception;

import org.springframework.http.HttpStatus;

public class AppointmentException extends RuntimeException {
    private final HttpStatus status;
    private final String errorCode;

    public AppointmentException(String message, HttpStatus status, String errorCode) {
        super(message);
        this.status = status;
        this.errorCode = errorCode;
    }

    public HttpStatus getStatus() {
        return status;
    }

    public String getErrorCode() {
        return errorCode;
    }

    // Static factory methods for common exceptions
    public static AppointmentException doctorNotAvailable() {
        return new AppointmentException("Doctor is not available at the requested time", HttpStatus.CONFLICT, "DOCTOR_NOT_AVAILABLE");
    }

    public static AppointmentException timeSlotBooked() {
        return new AppointmentException("Time slot is already booked", HttpStatus.CONFLICT, "TIME_SLOT_BOOKED");
    }

    public static AppointmentException appointmentNotFound() {
        return new AppointmentException("Appointment not found", HttpStatus.NOT_FOUND, "APPOINTMENT_NOT_FOUND");
    }

    public static AppointmentException unauthorizedAccess(String message) {
        return new AppointmentException(message, HttpStatus.FORBIDDEN, "UNAUTHORIZED_ACCESS");
    }
}