package com.gearfirst.user.api.auth.service.impl;

import com.gearfirst.user.api.admin.dto.InviteCreateRequest;
import com.gearfirst.user.api.auth.dto.request.InviteAcceptRequest;
import com.gearfirst.user.api.auth.entity.User;
import com.gearfirst.user.api.auth.entity.WhitelistInvite;
import com.gearfirst.user.api.auth.repository.UserRepository;
import com.gearfirst.user.api.auth.repository.WhitelistInviteRepository;
import com.gearfirst.user.common.exception.BadRequestException;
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
}
