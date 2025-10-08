package com.gearfirst.user.common.config.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;

import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;

/**
 * Local profile JwtDecoder configuration.
 *
 * This provides a simple HMAC-based JwtDecoder for local development when
 * an external issuer/jwk-set-uri is not configured. Do NOT use this in production.
 */
@Configuration
@Profile("local-h2")
public class SecurityJwtConfig {

    @Bean
    public JwtDecoder jwtDecoder(@Value("${security.jwt.secret:dev-secret-very-insecure}") String secret) {
        byte[] keyBytes = secret.getBytes(StandardCharsets.UTF_8);
        SecretKeySpec key = new SecretKeySpec(keyBytes, "HmacSHA256");
        return NimbusJwtDecoder.withSecretKey(key).build();
    }
}
