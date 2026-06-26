package com.epam.rd.autocode.assessment.appliances.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Configuration
@ConfigurationProperties(prefix = "jwt")
@Getter
@Setter
public class JwtConfig {
    private String secret = "your-256-bit-secret-key-for-jwt-authentication-2024-very-secure";
    private long expiration = 86400000;
    private String tokenPrefix = "Bearer ";
    private String headerString = "Authorization";
}
