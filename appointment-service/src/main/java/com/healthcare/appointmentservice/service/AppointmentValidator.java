package com.healthcare.appointmentservice.service;

import com.healthcare.appointmentservice.entity.DoctorAvailability;
import com.healthcare.appointmentservice.repository.AppointmentRepository;
import com.healthcare.appointmentservice.repository.DoctorAvailabilityRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.DayOfWeek;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class AppointmentValidator {
    
    private final AppointmentRepository appointmentRepository;
    private final DoctorAvailabilityRepository availabilityRepository;
    
    @Value("${appointment.business-hours.start:09:00}")
    private String businessHoursStart;
    
    @Value("${appointment.business-hours.end:17:00}")
    private String businessHoursEnd;
    
    @Value("${appointment.advance-booking.min-hours:2}")
    private int minAdvanceBookingHours;
    
    @Value("${appointment.advance-booking.max-days:30}")
    private int maxAdvanceBookingDays;
    
    @Value("${appointment.duration.default:30}")
    private int defaultAppointmentDuration;
    
    public void validateAppointmentTime(LocalDateTime appointmentTime, Long doctorId) {
        validateBusinessHours(appointmentTime);
        validateAdvanceBooking(appointmentTime);
        validateWeekend(appointmentTime);
        validateDoctorAvailability(appointmentTime, doctorId);
        validateTimeSlotAvailability(appointmentTime, doctorId);
        validateAppointmentDuration(appointmentTime);
    }
    
    public boolean isWithinBusinessHours(LocalDateTime appointmentTime) {
        LocalTime startTime = LocalTime.parse(businessHoursStart);
        LocalTime endTime = LocalTime.parse(businessHoursEnd);
        LocalTime appointmentLocalTime = appointmentTime.toLocalTime();
        
        return !appointmentLocalTime.isBefore(startTime) && 
               !appointmentLocalTime.isAfter(endTime.minusMinutes(defaultAppointmentDuration));
    }
    
    public boolean isAdvanceBookingValid(LocalDateTime appointmentTime) {
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime minBookingTime = now.plusHours(minAdvanceBookingHours);
        LocalDateTime maxBookingTime = now.plusDays(maxAdvanceBookingDays);
        
        return appointmentTime.isAfter(minBookingTime) && appointmentTime.isBefore(maxBookingTime);
    }
    
    public boolean isDoctorAvailable(LocalDateTime appointmentTime, Long doctorId) {
        DayOfWeek dayOfWeek = appointmentTime.getDayOfWeek();
        LocalTime time = appointmentTime.toLocalTime();
        
        List<DoctorAvailability> availabilities = availabilityRepository
            .findByDoctorIdAndDayOfWeek(doctorId, dayOfWeek);
        
        return availabilities.stream()
            .anyMatch(availability -> 
                !time.isBefore(availability.getStartTime()) && 
                !time.isAfter(availability.getEndTime().minusMinutes(defaultAppointmentDuration))
            );
    }
    
    public boolean isTimeSlotAvailable(LocalDateTime appointmentTime, Long doctorId) {
        LocalDateTime slotStart = appointmentTime;
        LocalDateTime slotEnd = appointmentTime.plusMinutes(defaultAppointmentDuration);
        
        return !appointmentRepository.existsByDoctorIdAndAppointmentTimeBetweenAndStatusNot(
            doctorId, slotStart, slotEnd, "CANCELLED"
        );
    }
    
    public List<LocalDateTime> getAvailableSlots(Long doctorId, LocalDateTime date) {
        DayOfWeek dayOfWeek = date.getDayOfWeek();
        
        List<DoctorAvailability> availabilities = availabilityRepository
            .findByDoctorIdAndDayOfWeek(doctorId, dayOfWeek);
        
        return availabilities.stream()
            .flatMap(availability -> generateTimeSlots(date, availability).stream())
            .filter(slot -> isTimeSlotAvailable(slot, doctorId))
            .filter(this::isAdvanceBookingValid)
            .sorted()
            .toList();
    }
    
    private void validateBusinessHours(LocalDateTime appointmentTime) {
        if (!isWithinBusinessHours(appointmentTime)) {
            throw new IllegalArgumentException(
                String.format("Appointment must be between %s and %s", 
                    businessHoursStart, businessHoursEnd)
            );
        }
    }
    
    private void validateAdvanceBooking(LocalDateTime appointmentTime) {
        if (!isAdvanceBookingValid(appointmentTime)) {
            throw new IllegalArgumentException(
                String.format("Appointment must be booked at least %d hours in advance and not more than %d days ahead", 
                    minAdvanceBookingHours, maxAdvanceBookingDays)
            );
        }
    }
    
    private void validateWeekend(LocalDateTime appointmentTime) {
        DayOfWeek dayOfWeek = appointmentTime.getDayOfWeek();
        if (dayOfWeek == DayOfWeek.SATURDAY || dayOfWeek == DayOfWeek.SUNDAY) {
            throw new IllegalArgumentException("Appointments cannot be booked on weekends");
        }
    }
    
    private void validateDoctorAvailability(LocalDateTime appointmentTime, Long doctorId) {
        if (!isDoctorAvailable(appointmentTime, doctorId)) {
            throw new IllegalArgumentException("Doctor is not available at the requested time");
        }
    }
    
    private void validateTimeSlotAvailability(LocalDateTime appointmentTime, Long doctorId) {
        if (!isTimeSlotAvailable(appointmentTime, doctorId)) {
            throw new IllegalArgumentException("The requested time slot is already booked");
        }
    }
    
    private void validateAppointmentDuration(LocalDateTime appointmentTime) {
        int minutes = appointmentTime.getMinute();
        if (minutes % defaultAppointmentDuration != 0) {
            throw new IllegalArgumentException(
                String.format("Appointments must be scheduled in %d-minute intervals", defaultAppointmentDuration)
            );
        }
    }
    
    private List<LocalDateTime> generateTimeSlots(LocalDateTime date, DoctorAvailability availability) {
        List<LocalDateTime> slots = new java.util.ArrayList<>();
        LocalDateTime current = date.toLocalDate().atTime(availability.getStartTime());
        LocalDateTime end = date.toLocalDate().atTime(availability.getEndTime());
        
        while (current.plusMinutes(defaultAppointmentDuration).isBefore(end) || 
               current.plusMinutes(defaultAppointmentDuration).equals(end)) {
            slots.add(current);
            current = current.plusMinutes(defaultAppointmentDuration);
        }
        
        return slots;
    }
}