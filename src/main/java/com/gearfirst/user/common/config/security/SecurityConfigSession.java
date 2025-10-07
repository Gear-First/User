package com.gearfirst.user.common.config.security;

import java.util.List;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

@Configuration
@EnableWebSecurity
public class SecurityConfigSession {

    @Bean
    SecurityFilterChain sessionChain(HttpSecurity http) throws Exception {
        http
                .securityMatcher("/**") // 전역, 아래서 API 제외
                .csrf(csrf -> csrf.ignoringRequestMatchers("/api/**")) // 세션 경로는 기본 ON
                .cors(Customizer.withDefaults())
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/login", "/invites/accept/**", "/swagger-ui/**", "/v3/api-docs/**").permitAll()
                        .requestMatchers("/admin/**").hasRole("ADMIN")
                        .anyRequest().authenticated()
                )
                .formLogin(form -> form.loginPage("/login").defaultSuccessUrl("/dashboard", true))
                .logout(logout -> logout.logoutUrl("/logout").deleteCookies("JSESSIONID"))
                .sessionManagement(sess -> sess.sessionFixation().migrateSession());
        return http.build();
    }

    @Bean
    CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration c = new CorsConfiguration();
        c.setAllowedOrigins(List.of("http://localhost:3000")); // 프론트 도메인만
        c.setAllowedMethods(List.of("GET","POST","PUT","DELETE"));
        c.setAllowedHeaders(List.of("Authorization","Content-Type","X-CSRF-TOKEN"));
        c.setAllowCredentials(true);
        UrlBasedCorsConfigurationSource s = new UrlBasedCorsConfigurationSource();
        s.registerCorsConfiguration("/**", c);
        return s;
    }
}
