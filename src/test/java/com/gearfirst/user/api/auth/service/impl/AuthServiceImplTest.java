package com.gearfirst.user.api.auth.service.impl;

import com.gearfirst.user.api.admin.dto.InviteCreateRequest;
import com.gearfirst.user.api.auth.dto.request.InviteAcceptRequest;
import com.gearfirst.user.api.auth.entity.User;
import com.gearfirst.user.api.auth.entity.WhitelistInvite;
import com.gearfirst.user.api.auth.repository.UserRepository;
import com.gearfirst.user.api.auth.repository.WhitelistInviteRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.Instant;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class AuthServiceImplTest {
    @Mock
    WhitelistInviteRepository whitelistInviteRepository;
    @Mock
    UserRepository userRepository;
    @Mock
    PasswordEncoder passwordEncoder;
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
    @DisplayName("만료된 초대: 예외 발생")
    void acceptInvite_expired() {
        WhitelistInvite invite = new WhitelistInvite();
        invite.setToken("expired");
        invite.setExpiresAt(Instant.now().minusSeconds(10));
        when(whitelistInviteRepository.findByToken("expired")).thenReturn(Optional.of(invite));
        InviteAcceptRequest req = new InviteAcceptRequest("expired", "Test1234!");
        assertThatThrownBy(() -> authService.acceptInvite(req))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("expired");
    }

    @Test
    @DisplayName("이미 사용된 초대: 예외 발생")
    void acceptInvite_used() {
        WhitelistInvite invite = new WhitelistInvite();
        invite.setToken("used");
        invite.setExpiresAt(Instant.now().plusSeconds(3600));
        invite.setUsedAt(Instant.now());
        when(whitelistInviteRepository.findByToken("used")).thenReturn(Optional.of(invite));
        InviteAcceptRequest req = new InviteAcceptRequest("used", "Test1234!");
        assertThatThrownBy(() -> authService.acceptInvite(req))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("used");
    }

    @Test
    @DisplayName("잘못된 토큰: 예외 발생")
    void acceptInvite_invalidToken() {
        when(whitelistInviteRepository.findByToken("notfound")).thenReturn(Optional.empty());
        InviteAcceptRequest req = new InviteAcceptRequest("notfound", "Test1234!");
        assertThatThrownBy(() -> authService.acceptInvite(req))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Invalid invite token");
    }

    @Test
    @DisplayName("비밀번호 정책 위반: 예외 발생")
    void acceptInvite_passwordPolicy() {
        WhitelistInvite invite = new WhitelistInvite();
        invite.setToken("pwfail");
        invite.setExpiresAt(Instant.now().plusSeconds(3600));
        when(whitelistInviteRepository.findByToken("pwfail")).thenReturn(Optional.of(invite));
        InviteAcceptRequest req = new InviteAcceptRequest("pwfail", "short");
        assertThatThrownBy(() -> authService.acceptInvite(req))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Password policy");
    }
}
