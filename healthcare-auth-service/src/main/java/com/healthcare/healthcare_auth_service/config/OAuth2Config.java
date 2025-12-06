package com.healthcare.healthcare_auth_service.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;

@Configuration
@EnableWebSecurity
public class OAuth2Config {
    // OAuth2 configuration is handled through application.properties
    // Additional OAuth2 customization can be added here if needed
}