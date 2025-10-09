package com.gearfirst.user.api.auth;

import com.gearfirst.user.api.auth.dto.request.InviteAcceptRequest;
import com.gearfirst.user.api.auth.dto.response.LoginResponseDto;
import com.gearfirst.user.api.auth.entity.User;
import com.gearfirst.user.api.auth.repository.UserRepository;
import com.gearfirst.user.api.auth.repository.WhitelistInviteRepository;
import com.gearfirst.user.api.admin.dto.InviteCreateRequest;
import com.gearfirst.user.api.auth.util.JwtProvider;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.*;
import org.springframework.beans.factory.annotation.Value;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@Transactional
class IntegrationAuthFlowTest {
    @Autowired
    UserRepository userRepository;
    @Autowired
    com.gearfirst.user.api.auth.service.AuthService authService;
    @Autowired
    WhitelistInviteRepository whitelistInviteRepository;
    @Autowired
    TestRestTemplate restTemplate;
    @Value("${jwt.secret}")
    String jwtSecret;
    @Autowired
    private JwtProvider jwtProvider;

    @Test
    @DisplayName("통합: 초대 수락 후 로그인 및 토큰 재발급")
    void inviteAccept_login_reissueToken_flow() {
        // 1. 초대장 생성 및 저장
        com.gearfirst.user.api.auth.entity.WhitelistInvite invite = new com.gearfirst.user.api.auth.entity.WhitelistInvite();
        invite.setEmail("test@example.com");
        invite.setName("테스터");
        invite.setRole("ROLE_USER");
        invite.setToken("token-123");
        invite.setExpiresAt(java.time.Instant.now().plusSeconds(3600));
        whitelistInviteRepository.save(invite); // 변경된 부분

        // 2. 초대 수락
        InviteAcceptRequest req = new InviteAcceptRequest("token-123", "Test1234!");
        String email = authService.acceptInvite(req);
        assertThat(email).isEqualTo("test@example.com");

        // 3. 로그인
        LoginResponseDto login = authService.loginWithJwt("test@example.com", "Test1234!");
        assertThat(login.getAccessToken()).isNotBlank();
        assertThat(login.getRefreshToken()).isNotBlank();

        // 4. 토큰 재발급
        java.util.Map<String, String> reissued = authService.reissueToken(login.getRefreshToken());
        assertThat(reissued.get("accessToken")).isNotBlank();
    }

    @Test
    @DisplayName("ADMIN/USER 권한별 초대장 생성 인가 테스트")
    void adminInviteAuthorizationTest() {
        // ADMIN 계정 DB 저장 (ID 자동 할당)
        User admin = new User();
        admin.setEmail("admin@example.com");
        admin.setName("관리자");
        admin.setRole("ROLE_ADMIN");
        admin.setPasswordHash("dummy");
        admin.setStatus("ACTIVE");
        admin.setEnabled(true);
        admin.setDeletedAt(null);
        User savedAdmin = userRepository.save(admin);
        // 1. ADMIN 계정 JWT 생성 (실제 DB에 저장된 ID, email 사용)
        String adminToken = jwtProvider.createAccessToken(savedAdmin.getId(), "ROLE_ADMIN", savedAdmin.getEmail());
        // 2. USER 계정 JWT 생성 (임의 email 사용)
        String userToken = jwtProvider.createAccessToken(2L, "ROLE_USER", "user@example.com");
        // 3. 요청 본문
        InviteCreateRequest req = new InviteCreateRequest();
        req.setEmail("newuser@example.com");
        req.setName("신규유저");
        req.setRole("USER");
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        // ADMIN 권한 요청
        headers.setBearerAuth(adminToken);
        HttpEntity<InviteCreateRequest> adminRequest = new HttpEntity<>(req, headers);
        ResponseEntity<String> adminResponse = restTemplate.postForEntity("/api/v1/admin/invites", adminRequest, String.class);
        assertThat(adminResponse.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        // USER 권한 요청
        headers.setBearerAuth(userToken);
        HttpEntity<InviteCreateRequest> userRequest = new HttpEntity<>(req, headers);
        ResponseEntity<String> userResponse = restTemplate.postForEntity("/api/v1/admin/invites", userRequest, String.class);
        assertThat(userResponse.getStatusCode()).isEqualTo(HttpStatus.FORBIDDEN);
    }

    @Test
    @DisplayName("유효하지 않은 토큰으로 ADMIN API 접근 시 401 반환")
    void invalidToken_adminApi_unauthorized() {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setBearerAuth("invalid.jwt.token");
        InviteCreateRequest req = new InviteCreateRequest();
        req.setEmail("fail1@example.com");
        req.setName("실패케이스");
        req.setRole("USER");
        HttpEntity<InviteCreateRequest> request = new HttpEntity<>(req, headers);
        ResponseEntity<String> response = restTemplate.postForEntity("/api/v1/admin/invites", request, String.class);
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.UNAUTHORIZED);
    }

    @Test
    @DisplayName("토큰 없이 ADMIN API 접근 시 401 반환")
    void noToken_adminApi_unauthorized() {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        InviteCreateRequest req = new InviteCreateRequest();
        req.setEmail("fail2@example.com");
        req.setName("실패케이스");
        req.setRole("USER");
        HttpEntity<InviteCreateRequest> request = new HttpEntity<>(req, headers);
        ResponseEntity<String> response = restTemplate.postForEntity("/api/v1/admin/invites", request, String.class);
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.UNAUTHORIZED);
    }

    @Test
    @DisplayName("만료된 초대 토큰으로 수락 시 400/410 반환")
    void expiredInviteTokenTest() {
        com.gearfirst.user.api.auth.entity.WhitelistInvite invite = new com.gearfirst.user.api.auth.entity.WhitelistInvite();
        invite.setEmail("expired@example.com");
        invite.setName("만료유저");
        invite.setRole("ROLE_USER");
        invite.setToken("expired-token");
        invite.setExpiresAt(java.time.Instant.now().minusSeconds(3600));
        whitelistInviteRepository.save(invite);
        InviteAcceptRequest req = new InviteAcceptRequest("expired-token", "Test1234!");
        try {
            authService.acceptInvite(req);
            assertThat(false).as("예외가 발생해야 함").isTrue();
        } catch (Exception e) {
            String msg = e.getMessage();
            assertThat(msg.contains("만료") || msg.contains("expire")).isTrue();
        }
    }

    @Test
    @DisplayName("이미 사용된 초대 토큰으로 수락 시 400/409 반환")
    void alreadyUsedInviteTokenTest() {
        com.gearfirst.user.api.auth.entity.WhitelistInvite invite = new com.gearfirst.user.api.auth.entity.WhitelistInvite();
        invite.setEmail("used@example.com");
        invite.setName("사용됨유저");
        invite.setRole("ROLE_USER");
        invite.setToken("used-token");
        invite.setExpiresAt(java.time.Instant.now().plusSeconds(3600));
        invite.setUsedAt(java.time.Instant.now());
        whitelistInviteRepository.save(invite);
        InviteAcceptRequest req = new InviteAcceptRequest("used-token", "Test1234!");
        try {
            authService.acceptInvite(req);
            assertThat(false).as("예외가 발생해야 함").isTrue();
        } catch (Exception e) {
            String msg = e.getMessage();
            assertThat(msg.contains("사용") || msg.contains("used")).isTrue();
        }
    }

    @Test
    @DisplayName("비밀번호 정책 위반(짧은 비밀번호)으로 초대 수락 시 400 반환")
    void passwordPolicyViolationTest() {
        com.gearfirst.user.api.auth.entity.WhitelistInvite invite = new com.gearfirst.user.api.auth.entity.WhitelistInvite();
        invite.setEmail("pwfail@example.com");
        invite.setName("비번실패");
        invite.setRole("ROLE_USER");
        invite.setToken("pwfail-token");
        invite.setExpiresAt(java.time.Instant.now().plusSeconds(3600));
        whitelistInviteRepository.save(invite);
        InviteAcceptRequest req = new InviteAcceptRequest("pwfail-token", "123");
        try {
            authService.acceptInvite(req);
            assertThat(false).as("예외가 발생해야 함").isTrue();
        } catch (Exception e) {
            String msg = e.getMessage();
            assertThat(msg.contains("비밀번호") || msg.contains("password")).isTrue();
        }
    }

    @Test
    @DisplayName("유효하지 않은 refresh token으로 재발급 시 401/400 반환")
    void invalidRefreshTokenTest() {
        try {
            authService.reissueToken("invalid-refresh-token");
            assertThat(false).as("예외가 발생해야 함").isTrue();
        } catch (Exception e) {
            String msg = e.getMessage();
            assertThat(msg.contains("refresh") || msg.contains("유효") || msg.contains("invalid")).isTrue();
        }
    }
}
