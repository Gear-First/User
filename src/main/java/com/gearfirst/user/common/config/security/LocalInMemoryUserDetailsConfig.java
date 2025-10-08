package com.gearfirst.user.common.config.security;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
@Profile("local-h2")
public class LocalInMemoryUserDetailsConfig {

    @Bean
    public UserDetailsService userDetailsService(
            @Value("${security.admin.email:admin@gearfirst.local}") String adminEmail,
            @Value("${security.admin.password:Admin!234}") String adminPassword,
            PasswordEncoder passwordEncoder
    ) {
        UserDetails admin = User
                .withUsername(adminEmail)
                .password(passwordEncoder.encode(adminPassword))
                .roles("ADMIN")
                .build();
        return new InMemoryUserDetailsManager(admin);
    }
}
