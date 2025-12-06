package com.healthcare.paymentservice.service;

import com.healthcare.paymentservice.dto.PaymentRequest;
import com.healthcare.paymentservice.dto.PaymentResponse;
import com.healthcare.paymentservice.dto.RefundRequest;
import com.healthcare.paymentservice.entity.Payment;
import com.healthcare.paymentservice.repository.PaymentRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class PaymentService {
    
    private final PaymentRepository paymentRepository;
    private final StripePaymentGateway stripeGateway;
    private final PayPalPaymentGateway paypalGateway;
    
    @Transactional
    public PaymentResponse processPayment(PaymentRequest request) {
        log.info("Processing payment for appointment: {}", request.getAppointmentId());
        
        // Create payment record
        Payment payment = new Payment();
        payment.setAppointmentId(request.getAppointmentId());
        payment.setPatientId(request.getPatientId());
        payment.setDoctorId(request.getDoctorId());
        payment.setAmount(request.getAmount());
        payment.setCurrency(request.getCurrency());
        payment.setPaymentMethod(request.getPaymentMethod());
        payment.setStatus(Payment.PaymentStatus.PROCESSING);
        
        payment = paymentRepository.save(payment);
        
        try {
            // Process payment through gateway
            PaymentGatewayResponse gatewayResponse = processPaymentThroughGateway(payment, request);
            
            // Update payment status
            payment.setTransactionId(gatewayResponse.getTransactionId());
            payment.setPaymentGateway(gatewayResponse.getGatewayName());
            payment.setGatewayResponse(gatewayResponse.getRawResponse());
            payment.setStatus(gatewayResponse.isSuccess() ? 
                Payment.PaymentStatus.COMPLETED : Payment.PaymentStatus.FAILED);
            payment.setProcessedAt(LocalDateTime.now());
            
            if (!gatewayResponse.isSuccess()) {
                payment.setFailureReason(gatewayResponse.getErrorMessage());
            }
            
            payment = paymentRepository.save(payment);
            
            log.info("Payment {} for appointment {}", 
                payment.getStatus(), request.getAppointmentId());
            
            return PaymentResponse.from(payment);
            
        } catch (Exception e) {
            log.error("Payment processing failed for appointment {}: {}", 
                request.getAppointmentId(), e.getMessage());
            
            payment.setStatus(Payment.PaymentStatus.FAILED);
            payment.setFailureReason(e.getMessage());
            paymentRepository.save(payment);
            
            throw new RuntimeException("Payment processing failed: " + e.getMessage());
        }
    }
    
    @Transactional
    public PaymentResponse refundPayment(UUID paymentId, RefundRequest request) {
        Payment payment = paymentRepository.findById(paymentId)
            .orElseThrow(() -> new RuntimeException("Payment not found"));
        
        if (payment.getStatus() != Payment.PaymentStatus.COMPLETED) {
            throw new RuntimeException("Only completed payments can be refunded");
        }
        
        try {
            // Process refund through gateway
            PaymentGatewayResponse refundResponse = processRefundThroughGateway(payment, request);
            
            if (refundResponse.isSuccess()) {
                payment.setRefundAmount(request.getAmount());
                payment.setRefundReason(request.getReason());
                
                if (request.getAmount().compareTo(payment.getAmount()) == 0) {
                    payment.setStatus(Payment.PaymentStatus.REFUNDED);
                } else {
                    payment.setStatus(Payment.PaymentStatus.PARTIALLY_REFUNDED);
                }
                
                paymentRepository.save(payment);
                log.info("Refund processed for payment: {}", paymentId);
            }
            
            return PaymentResponse.from(payment);
            
        } catch (Exception e) {
            log.error("Refund processing failed for payment {}: {}", paymentId, e.getMessage());
            throw new RuntimeException("Refund processing failed: " + e.getMessage());
        }
    }
    
    public List<PaymentResponse> getPaymentsByAppointment(UUID appointmentId) {
        return paymentRepository.findByAppointmentId(appointmentId)
            .stream()
            .map(PaymentResponse::from)
            .collect(Collectors.toList());
    }
    
    public List<PaymentResponse> getPaymentsByPatient(Long patientId) {
        return paymentRepository.findByPatientIdOrderByCreatedAtDesc(patientId)
            .stream()
            .map(PaymentResponse::from)
            .collect(Collectors.toList());
    }
    
    public PaymentResponse getPaymentStatus(UUID paymentId) {
        Payment payment = paymentRepository.findById(paymentId)
            .orElseThrow(() -> new RuntimeException("Payment not found"));
        return PaymentResponse.from(payment);
    }
    
    private PaymentGatewayResponse processPaymentThroughGateway(Payment payment, PaymentRequest request) {
        switch (payment.getPaymentMethod()) {
            case CREDIT_CARD:
            case DEBIT_CARD:
                return stripeGateway.processPayment(payment, request.getCardDetails());
            case PAYPAL:
                return paypalGateway.processPayment(payment, request.getPaypalDetails());
            case BANK_TRANSFER:
                return processBankTransfer(payment, request);
            case CASH:
                return processCashPayment(payment);
            case INSURANCE:
                return processInsurancePayment(payment, request);
            default:
                throw new RuntimeException("Unsupported payment method: " + payment.getPaymentMethod());
        }
    }
    
    private PaymentGatewayResponse processRefundThroughGateway(Payment payment, RefundRequest request) {
        switch (payment.getPaymentMethod()) {
            case CREDIT_CARD:
            case DEBIT_CARD:
                return stripeGateway.processRefund(payment.getTransactionId(), request.getAmount());
            case PAYPAL:
                return paypalGateway.processRefund(payment.getTransactionId(), request.getAmount());
            default:
                throw new RuntimeException("Refund not supported for payment method: " + payment.getPaymentMethod());
        }
    }
    
    private PaymentGatewayResponse processBankTransfer(Payment payment, PaymentRequest request) {
        // Simulate bank transfer processing
        return new PaymentGatewayResponse(
            true, "BT" + System.currentTimeMillis(), "BankTransfer", 
            "Bank transfer initiated", null
        );
    }
    
    private PaymentGatewayResponse processCashPayment(Payment payment) {
        // Cash payments are processed manually
        return new PaymentGatewayResponse(
            true, "CASH" + System.currentTimeMillis(), "Cash", 
            "Cash payment recorded", null
        );
    }
    
    private PaymentGatewayResponse processInsurancePayment(Payment payment, PaymentRequest request) {
        // Insurance payment processing
        return new PaymentGatewayResponse(
            true, "INS" + System.currentTimeMillis(), "Insurance", 
            "Insurance claim submitted", null
        );
    }
}