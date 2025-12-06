package com.healthcare.notificationservice.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

@Service
@Slf4j
public class SmsService {
    
    @Value("${sms.provider.api-key:demo-key}")
    private String apiKey;
    
    @Value("${sms.provider.url:https://api.twilio.com/2010-04-01/Accounts}")
    private String smsProviderUrl;
    
    private final RestTemplate restTemplate = new RestTemplate();
    
    public void sendSms(String phoneNumber, String message) {
        try {
            // Simulate SMS sending - replace with actual SMS provider integration
            log.info("Sending SMS to {}: {}", phoneNumber, message);
            
            // Example Twilio integration (commented out)
            /*
            SmsRequest smsRequest = new SmsRequest();
            smsRequest.setTo(phoneNumber);
            smsRequest.setBody(message);
            smsRequest.setFrom("+1234567890");
            
            HttpHeaders headers = new HttpHeaders();
            headers.setBasicAuth(accountSid, authToken);
            headers.setContentType(MediaType.APPLICATION_JSON);
            
            HttpEntity<SmsRequest> request = new HttpEntity<>(smsRequest, headers);
            restTemplate.postForEntity(smsProviderUrl, request, String.class);
            */
            
            // For demo purposes, just log the SMS
            Thread.sleep(100); // Simulate network delay
            log.info("SMS sent successfully to {}", phoneNumber);
            
        } catch (Exception e) {
            log.error("Failed to send SMS to {}: {}", phoneNumber, e.getMessage());
            throw new RuntimeException("SMS sending failed", e);
        }
    }
}