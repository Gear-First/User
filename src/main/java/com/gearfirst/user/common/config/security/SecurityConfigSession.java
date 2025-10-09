package com.gearfirst.user.common.config.security;

import com.gearfirst.user.api.auth.util.JwtProvider;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity(prePostEnabled = true)
public class SecurityConfigSession {

    @Autowired
    private JwtProvider jwtProvider;
    @Autowired
    private TokenBlacklistService tokenBlacklistService;

    @Bean
    @Order(Ordered.LOWEST_PRECEDENCE)
    SecurityFilterChain sessionChain(HttpSecurity http) throws Exception {
        http
                .securityMatcher(request -> {
                    String uri = request.getRequestURI();
                    return !uri.startsWith("/api/") && !uri.startsWith("/admin/");
                }) // /api/**, /admin/** 제외
                .csrf(csrf -> {
                    org.springframework.security.web.csrf.CookieCsrfTokenRepository repo = org.springframework.security.web.csrf.CookieCsrfTokenRepository.withHttpOnlyFalse();
                    repo.setHeaderName("X-CSRF-TOKEN");
                    csrf.csrfTokenRepository(repo)
                        .ignoringRequestMatchers("/api/**", "/h2-console/**");
                }) // 세션 경로는 기본 ON
                .cors(Customizer.withDefaults())
        .authorizeHttpRequests(auth -> auth
            // Public endpoints for web UI, docs, H2 console and actuator health/info
            .requestMatchers(
                "/login",
                "/api/v1/invites/accept",
                "/swagger-ui.html",
                "/swagger-ui/index.html",
                "/swagger-ui/**",
                "/v3/api-docs/**",
                "/h2-console",
                "/h2-console/**",
                "/actuator/health",
                "/actuator/info",
                    "/health"
            ).permitAll()
                        .anyRequest().authenticated()
                )
                .formLogin(form -> form.disable())
                .logout(logout -> logout.logoutUrl("/logout").deleteCookies("JSESSIONID"))
                .sessionManagement(sess -> sess.sessionFixation().migrateSession())
                .addFilterBefore(new JwtAuthenticationFilter(jwtProvider, tokenBlacklistService), UsernamePasswordAuthenticationFilter.class);
        // Allow H2 console to be displayed in a frame
        http.headers(headers -> headers.frameOptions(frame -> frame.disable()));
        return http.build();
    }

    @Bean
    CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration c = new CorsConfiguration();
        c.setAllowedOrigins(List.of("http://localhost:5173")); // dev: vite
        c.setAllowedMethods(List.of("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"));
        c.setAllowedHeaders(List.of("Authorization", "Content-Type", "X-CSRF-TOKEN"));
        c.setAllowCredentials(true);
        c.setExposedHeaders(List.of("Authorization", "Refresh-Token"));
        UrlBasedCorsConfigurationSource s = new UrlBasedCorsConfigurationSource();
        s.registerCorsConfiguration("/**", c);
        return s;
    }
}
