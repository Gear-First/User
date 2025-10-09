package com.gearfirst.user.api.auth.service.impl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.gearfirst.user.api.auth.dto.request.InviteAcceptRequest;
import com.gearfirst.user.api.auth.dto.response.LoginResponseDto;
import com.gearfirst.user.api.auth.entity.User;
import com.gearfirst.user.api.auth.entity.WhitelistInvite;
import com.gearfirst.user.api.auth.repository.UserRepository;
import com.gearfirst.user.api.auth.repository.WhitelistInviteRepository;
import com.gearfirst.user.api.auth.util.JwtProvider;
import com.gearfirst.user.common.config.security.TokenBlacklistService;
import com.gearfirst.user.common.exception.BadRequestException;
import java.time.Instant;
import java.util.Map;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.security.crypto.password.PasswordEncoder;

class AuthServiceImplTest {
    @Mock
    WhitelistInviteRepository whitelistInviteRepository;
    @Mock
    UserRepository userRepository;
    @Mock
    PasswordEncoder passwordEncoder;
    @Mock
    JwtProvider jwtProvider;
    @Mock
    TokenBlacklistService tokenBlacklistService;
    @InjectMocks
    AuthServiceImpl authService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    @DisplayName("정상 초대 수락: 유저 생성 및 usedAt 마킹")
    void acceptInvite_success() {
        WhitelistInvite invite = new WhitelistInvite();
        invite.setEmail("test@example.com");
        invite.setName("테스터");
        invite.setRole("ROLE_USER");
        invite.setToken("token-123");
        invite.setExpiresAt(Instant.now().plusSeconds(3600));
        when(whitelistInviteRepository.findByToken("token-123")).thenReturn(Optional.of(invite));
        when(passwordEncoder.encode(any())).thenReturn("ENCODED");
        when(userRepository.save(any(User.class))).thenAnswer(i -> i.getArgument(0));

        InviteAcceptRequest req = new InviteAcceptRequest("token-123", "Test1234!");
        String email = authService.acceptInvite(req);

        assertThat(email).isEqualTo("test@example.com");
        assertThat(invite.getUsedAt()).isNotNull();
        verify(userRepository).save(any(User.class));
        verify(whitelistInviteRepository).save(invite);
    }

    @Test
    @DisplayName("이미 사용된 초대 토큰 예외")
    void acceptInvite_alreadyUsed() {
        WhitelistInvite invite = new WhitelistInvite();
        invite.setEmail("test@example.com");
        invite.setToken("token-123");
        invite.setExpiresAt(Instant.now().plusSeconds(3600));
        invite.setUsedAt(Instant.now());
        when(whitelistInviteRepository.findByToken("token-123")).thenReturn(Optional.of(invite));
        InviteAcceptRequest req = new InviteAcceptRequest("token-123", "Test1234!");
        assertThatThrownBy(() -> authService.acceptInvite(req))
                .isInstanceOf(BadRequestException.class);
    }

    @Test
    @DisplayName("만료된 초대 토큰 예외")
    void acceptInvite_expired() {
        WhitelistInvite invite = new WhitelistInvite();
        invite.setEmail("test@example.com");
        invite.setToken("token-123");
        invite.setExpiresAt(Instant.now().minusSeconds(10));
        when(whitelistInviteRepository.findByToken("token-123")).thenReturn(Optional.of(invite));
        InviteAcceptRequest req = new InviteAcceptRequest("token-123", "Test1234!");
        assertThatThrownBy(() -> authService.acceptInvite(req))
                .isInstanceOf(BadRequestException.class);
    }

    @Test
    @DisplayName("이미 가입된 이메일 예외")
    void acceptInvite_emailDuplicate() {
        WhitelistInvite invite = new WhitelistInvite();
        invite.setEmail("test@example.com");
        invite.setToken("token-123");
        invite.setExpiresAt(Instant.now().plusSeconds(3600));
        when(whitelistInviteRepository.findByToken("token-123")).thenReturn(Optional.of(invite));
        when(userRepository.findByEmail("test@example.com")).thenReturn(Optional.of(new User()));
        InviteAcceptRequest req = new InviteAcceptRequest("token-123", "Test1234!");
        assertThatThrownBy(() -> authService.acceptInvite(req))
                .isInstanceOf(BadRequestException.class);
    }

    @Test
    @DisplayName("비밀번호 정책 위반 예외")
    void acceptInvite_passwordPolicy() {
        WhitelistInvite invite = new WhitelistInvite();
        invite.setEmail("test@example.com");
        invite.setToken("token-123");
        invite.setExpiresAt(Instant.now().plusSeconds(3600));
        when(whitelistInviteRepository.findByToken("token-123")).thenReturn(Optional.of(invite));
        when(userRepository.findByEmail("test@example.com")).thenReturn(Optional.empty());
        InviteAcceptRequest req = new InviteAcceptRequest("token-123", "weak");
        assertThatThrownBy(() -> authService.acceptInvite(req))
                .isInstanceOf(BadRequestException.class);
    }

    @Test
    @DisplayName("정상 로그인: JWT 발급 및 토큰 저장")
    void loginWithJwt_success() {
        User user = new User();
        user.setId(1L);
        user.setEmail("test@example.com");
        user.setName("테스터");
        user.setRole("ROLE_USER");
        user.setPasswordHash("ENCODED");
        when(userRepository.findByEmail("test@example.com")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("pw1234", "ENCODED")).thenReturn(true);
        when(jwtProvider.createAccessToken(1L, "ROLE_USER", "test@example.com")).thenReturn("access-token");
        when(jwtProvider.createRefreshToken(1L, "ROLE_USER", "test@example.com")).thenReturn("refresh-token");

        LoginResponseDto dto = authService.loginWithJwt("test@example.com", "pw1234");
        assertThat(dto.getAccessToken()).isEqualTo("access-token");
        assertThat(dto.getRefreshToken()).isEqualTo("refresh-token");
        verify(tokenBlacklistService).storeToken(1L, "access-token");
        verify(tokenBlacklistService).storeToken(1L, "refresh-token");
    }

    @Test
    @DisplayName("로그인 실패: 비밀번호 불일치")
    void loginWithJwt_fail_invalidPassword() {
        User user = new User();
        user.setId(1L);
        user.setEmail("test@example.com");
        user.setPasswordHash("ENCODED");
        when(userRepository.findByEmail("test@example.com")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("wrong", "ENCODED")).thenReturn(false);
        assertThatThrownBy(() -> authService.loginWithJwt("test@example.com", "wrong"))
                .isInstanceOf(BadRequestException.class);
    }

    @Test
    @DisplayName("정상 토큰 재발급")
    void reissueToken_success() {
        User user = new User();
        user.setId(1L);
        user.setEmail("test@example.com");
        user.setRole("ROLE_USER");
        when(jwtProvider.validateToken("refresh-token")).thenReturn(true);
        // refreshTokenStore 접근 대신, userRepository.findByEmail이 반환되도록 Mock 처리
        when(userRepository.findByEmail("test@example.com")).thenReturn(Optional.of(user));
        when(jwtProvider.createAccessToken(1L, "ROLE_USER", "test@example.com")).thenReturn("new-access-token");
        // refreshTokenStore에 값을 넣는 대신, 내부적으로 refreshTokenStore.containsKey와 get이 동작하도록 spy로 감싸거나, 생성자/팩토리로 주입하는 구조로 개선 필요
        // 여기서는 간단히 리플렉션으로 private 필드에 값 주입
        try {
            java.lang.reflect.Field field = authService.getClass().getDeclaredField("refreshTokenStore");
            field.setAccessible(true);
            Map<String, String> store = (Map<String, String>) field.get(authService);
            store.put("refresh-token", "test@example.com");
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        Map<String, String> result = authService.reissueToken("refresh-token");
        assertThat(result.get("accessToken")).isEqualTo("new-access-token");
        verify(tokenBlacklistService).storeToken(1L, "new-access-token");
    }

    @Test
    @DisplayName("토큰 재발급 실패: 유효하지 않은 토큰")
    void reissueToken_fail_invalid() {
        when(jwtProvider.validateToken("bad-token")).thenReturn(false);
        assertThatThrownBy(() -> authService.reissueToken("bad-token"))
                .isInstanceOf(BadRequestException.class);
    }
}
