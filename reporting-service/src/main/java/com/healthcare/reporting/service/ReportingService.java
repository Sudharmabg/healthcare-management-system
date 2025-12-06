package com.healthcare.reporting.service;

import com.healthcare.reporting.dto.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class ReportingService {
    
    private final RestTemplate restTemplate;
    
    @PreAuthorize("hasRole('DOCTOR') or hasRole('ADMIN')")
    public DoctorPerformanceReport generateDoctorReport(Long doctorId, LocalDate fromDate, LocalDate toDate) {
        log.info("Generating doctor performance report for doctor {} from {} to {}", doctorId, fromDate, toDate);
        
        // Fetch appointments from appointment service
        String appointmentUrl = String.format(
            "http://appointment-service/appointments/doctor/%d?from=%s&to=%s", 
            doctorId, fromDate, toDate
        );
        List<AppointmentData> appointments = List.of(
            restTemplate.getForObject(appointmentUrl, AppointmentData[].class)
        );
        
        // Fetch payments from payment service
        String paymentUrl = String.format(
            "http://payment-service/payments/doctor/%d?from=%s&to=%s", 
            doctorId, fromDate, toDate
        );
        List<PaymentData> payments = List.of(
            restTemplate.getForObject(paymentUrl, PaymentData[].class)
        );
        
        // Calculate metrics
        int totalAppointments = appointments.size();
        int completedAppointments = (int) appointments.stream()
            .filter(apt -> "COMPLETED".equals(apt.getStatus()))
            .count();
        int cancelledAppointments = (int) appointments.stream()
            .filter(apt -> "CANCELLED".equals(apt.getStatus()))
            .count();
        
        BigDecimal totalRevenue = payments.stream()
            .filter(payment -> "COMPLETED".equals(payment.getStatus()))
            .map(PaymentData::getAmount)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
        
        double completionRate = totalAppointments > 0 ? 
            (double) completedAppointments / totalAppointments * 100 : 0;
        
        double cancellationRate = totalAppointments > 0 ? 
            (double) cancelledAppointments / totalAppointments * 100 : 0;
        
        // Calculate average rating (mock data)
        double averageRating = 4.5; // This would come from a rating service
        
        return DoctorPerformanceReport.builder()
            .doctorId(doctorId)
            .reportPeriod(fromDate + " to " + toDate)
            .totalAppointments(totalAppointments)
            .completedAppointments(completedAppointments)
            .cancelledAppointments(cancelledAppointments)
            .completionRate(completionRate)
            .cancellationRate(cancellationRate)
            .totalRevenue(totalRevenue)
            .averageRating(averageRating)
            .generatedAt(LocalDateTime.now())
            .build();
    }
    
    @PreAuthorize("hasRole('PATIENT') or hasRole('DOCTOR') or hasRole('ADMIN')")
    public PatientReport generatePatientReport(Long patientId, Long requestingUserId, String role) {
        // Authorization check
        if ("PATIENT".equals(role) && !patientId.equals(requestingUserId)) {
            throw new RuntimeException("You can only view your own patient report");
        }
        
        log.info("Generating patient report for patient {}", patientId);
        
        // Fetch appointments
        String appointmentUrl = String.format("http://appointment-service/appointments/patient/%d", patientId);
        List<AppointmentData> appointments = List.of(
            restTemplate.getForObject(appointmentUrl, AppointmentData[].class)
        );
        
        // Fetch medical records
        String medicalRecordsUrl = String.format("http://medical-records-service/records/patient/%d", patientId);
        List<MedicalRecordData> medicalRecords = List.of(
            restTemplate.getForObject(medicalRecordsUrl, MedicalRecordData[].class)
        );
        
        // Fetch payments
        String paymentUrl = String.format("http://payment-service/payments/patient/%d", patientId);
        List<PaymentData> payments = List.of(
            restTemplate.getForObject(paymentUrl, PaymentData[].class)
        );
        
        // Calculate metrics
        int totalAppointments = appointments.size();
        int completedAppointments = (int) appointments.stream()
            .filter(apt -> "COMPLETED".equals(apt.getStatus()))
            .count();
        
        BigDecimal totalSpent = payments.stream()
            .filter(payment -> "COMPLETED".equals(payment.getStatus()))
            .map(PaymentData::getAmount)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
        
        LocalDateTime lastVisit = appointments.stream()
            .filter(apt -> "COMPLETED".equals(apt.getStatus()))
            .map(AppointmentData::getAppointmentTime)
            .max(LocalDateTime::compareTo)
            .orElse(null);
        
        LocalDateTime nextAppointment = appointments.stream()
            .filter(apt -> "BOOKED".equals(apt.getStatus()))
            .filter(apt -> apt.getAppointmentTime().isAfter(LocalDateTime.now()))
            .map(AppointmentData::getAppointmentTime)
            .min(LocalDateTime::compareTo)
            .orElse(null);
        
        return PatientReport.builder()
            .patientId(patientId)
            .totalAppointments(totalAppointments)
            .completedAppointments(completedAppointments)
            .totalMedicalRecords(medicalRecords.size())
            .totalAmountSpent(totalSpent)
            .lastVisitDate(lastVisit)
            .nextAppointmentDate(nextAppointment)
            .recentDiagnoses(medicalRecords.stream()
                .map(MedicalRecordData::getDiagnosis)
                .filter(diagnosis -> diagnosis != null && !diagnosis.isEmpty())
                .limit(5)
                .collect(Collectors.toList()))
            .generatedAt(LocalDateTime.now())
            .build();
    }
    
    @PreAuthorize("hasRole('ADMIN')")
    public SystemAnalyticsReport generateSystemAnalytics(LocalDate fromDate, LocalDate toDate) {
        log.info("Generating system analytics report from {} to {}", fromDate, toDate);
        
        // Fetch system-wide data
        String appointmentStatsUrl = String.format(
            "http://appointment-service/appointments/stats?from=%s&to=%s", fromDate, toDate
        );
        String paymentStatsUrl = String.format(
            "http://payment-service/payments/stats?from=%s&to=%s", fromDate, toDate
        );
        String userStatsUrl = String.format(
            "http://auth-service/users/stats?from=%s&to=%s", fromDate, toDate
        );
        
        // Mock data - replace with actual service calls
        Map<String, Object> appointmentStats = Map.of(
            "totalAppointments", 1250,
            "completedAppointments", 1100,
            "cancelledAppointments", 150,
            "averageAppointmentsPerDay", 41.7
        );
        
        Map<String, Object> paymentStats = Map.of(
            "totalRevenue", new BigDecimal("125000.00"),
            "totalTransactions", 1100,
            "averageTransactionAmount", new BigDecimal("113.64"),
            "paymentMethodBreakdown", Map.of(
                "CREDIT_CARD", 60,
                "INSURANCE", 30,
                "CASH", 10
            )
        );
        
        Map<String, Object> userStats = Map.of(
            "totalUsers", 5000,
            "newPatients", 150,
            "newDoctors", 5,
            "activeUsers", 4500
        );
        
        return SystemAnalyticsReport.builder()
            .reportPeriod(fromDate + " to " + toDate)
            .totalAppointments((Integer) appointmentStats.get("totalAppointments"))
            .completedAppointments((Integer) appointmentStats.get("completedAppointments"))
            .cancelledAppointments((Integer) appointmentStats.get("cancelledAppointments"))
            .totalRevenue((BigDecimal) paymentStats.get("totalRevenue"))
            .totalUsers((Integer) userStats.get("totalUsers"))
            .newPatients((Integer) userStats.get("newPatients"))
            .newDoctors((Integer) userStats.get("newDoctors"))
            .activeUsers((Integer) userStats.get("activeUsers"))
            .averageAppointmentsPerDay((Double) appointmentStats.get("averageAppointmentsPerDay"))
            .paymentMethodBreakdown((Map<String, Integer>) paymentStats.get("paymentMethodBreakdown"))
            .generatedAt(LocalDateTime.now())
            .build();
    }
    
    @PreAuthorize("hasRole('ADMIN')")
    public FinancialReport generateFinancialReport(LocalDate fromDate, LocalDate toDate) {
        log.info("Generating financial report from {} to {}", fromDate, toDate);
        
        // Fetch financial data from payment service
        String revenueUrl = String.format(
            "http://payment-service/payments/revenue?from=%s&to=%s", fromDate, toDate
        );
        
        // Mock financial data
        BigDecimal totalRevenue = new BigDecimal("125000.00");
        BigDecimal totalRefunds = new BigDecimal("2500.00");
        BigDecimal netRevenue = totalRevenue.subtract(totalRefunds);
        
        Map<String, BigDecimal> revenueByDoctor = Map.of(
            "Dr. Smith", new BigDecimal("25000.00"),
            "Dr. Johnson", new BigDecimal("22000.00"),
            "Dr. Williams", new BigDecimal("20000.00")
        );
        
        Map<String, BigDecimal> revenueByPaymentMethod = Map.of(
            "CREDIT_CARD", new BigDecimal("75000.00"),
            "INSURANCE", new BigDecimal("37500.00"),
            "CASH", new BigDecimal("12500.00")
        );
        
        return FinancialReport.builder()
            .reportPeriod(fromDate + " to " + toDate)
            .totalRevenue(totalRevenue)
            .totalRefunds(totalRefunds)
            .netRevenue(netRevenue)
            .revenueByDoctor(revenueByDoctor)
            .revenueByPaymentMethod(revenueByPaymentMethod)
            .generatedAt(LocalDateTime.now())
            .build();
    }
}