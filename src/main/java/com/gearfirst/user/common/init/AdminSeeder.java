package com.gearfirst.user.common.init;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/**
 * Seeds a default ADMIN account for local development if none exists.
 * Profile restricted to "local-h2" to avoid creating users in other environments.
 */
@Component
@Profile("local-h2")
public class AdminSeeder implements ApplicationRunner {

    private final JdbcTemplate jdbcTemplate;
    private final PasswordEncoder passwordEncoder;

    @Value("${jwt.admin.email}")
    private String adminEmail;

    @Value("${jwt.admin.password}")
    private String adminPassword;

    public AdminSeeder(JdbcTemplate jdbcTemplate, PasswordEncoder passwordEncoder) {
        this.jdbcTemplate = jdbcTemplate;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(ApplicationArguments args) {
        try {
            Integer count = jdbcTemplate.queryForObject(
                // language=SQL
                //noinspection SqlNoDataSourceInspection
                "select count(1) from users where email = ? and deleted_at is null",
                Integer.class,
                adminEmail
            );
            if (count != null && count > 0) {
                return; // admin already exists
            }
        } catch (Exception e) {
            // Table may not exist in some profiles; ignore in that case
            return;
        }

        // Insert default admin user
        String hashed = passwordEncoder.encode(adminPassword);
        jdbcTemplate.update(
            // language=SQL
            //noinspection SqlNoDataSourceInspection
            "insert into users (email, name, phone, password_hash, role, status, enabled, created_at, updated_at) " +
                "values (?,?,?,?, 'ROLE_ADMIN', 'ACTIVE', true, now(), now())",
            adminEmail,
            "Administrator",
            null,
            hashed
        );
    }
}
