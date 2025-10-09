package com.gearfirst.user.api.auth.service.impl;

import com.gearfirst.user.api.admin.dto.InviteCreateRequest;
import com.gearfirst.user.api.auth.dto.request.InviteAcceptRequest;
import com.gearfirst.user.api.auth.dto.response.InviteResponse;
import com.gearfirst.user.api.auth.entity.User;
import com.gearfirst.user.api.auth.entity.WhitelistInvite;
import com.gearfirst.user.common.exception.BadRequestException;
import com.gearfirst.user.common.response.ErrorStatus;
import com.gearfirst.user.api.auth.repository.UserRepository;
import com.gearfirst.user.api.auth.repository.WhitelistInviteRepository;
import com.gearfirst.user.api.auth.service.AuthService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {
    private final WhitelistInviteRepository whitelistInviteRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public InviteResponse createInvite(InviteCreateRequest request) {
        String token = UUID.randomUUID().toString();
        Instant expiresAt = Instant.now().plusSeconds(48 * 3600);
        WhitelistInvite invite = new WhitelistInvite();
        invite.setEmail(request.getEmail());
        invite.setName(request.getName());
        invite.setRole("ROLE_" + request.getRole());
        invite.setPhone(request.getPhone());
        invite.setToken(token);
        invite.setExpiresAt(expiresAt);
        whitelistInviteRepository.save(invite);
        return new InviteResponse(token, request.getEmail(), expiresAt.toString());
    }

    @Override
    @Transactional
    public String acceptInvite(InviteAcceptRequest request) {
        WhitelistInvite invite = whitelistInviteRepository.findByToken(request.getToken())
                .orElseThrow(() -> new BadRequestException(ErrorStatus.INVALID_INVITE_TOKEN));
        if (invite.getUsedAt() != null) {
            throw new BadRequestException(ErrorStatus.INVITE_ALREADY_USED);
        }
        if (invite.getExpiresAt().isBefore(java.time.Instant.now())) {
            throw new BadRequestException(ErrorStatus.INVITE_EXPIRED);
        }
        // 이메일 중복 가입 방지
        if (userRepository.findByEmail(invite.getEmail()).isPresent()) {
            throw new BadRequestException(ErrorStatus.INVITE_EMAIL_DUPLICATE);
        }
        // 비밀번호 정책 검증(정규식: 8자 이상, 대/소/숫/특수문자 각 1개 이상)
        String password = request.getPassword();
        if (password == null || !password.matches("^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[!@#$%^&*()_+\\-=`~{}\\[\\]:;\"'<>,.?/]).{8,}$")) {
            throw new BadRequestException(ErrorStatus.INVITE_PASSWORD_POLICY);
        }
        // 사용자 생성
        User user = new User();
        user.setEmail(invite.getEmail());
        user.setName(invite.getName());
        user.setRole(invite.getRole());
        user.setPhone(invite.getPhone());
        user.setPasswordHash(passwordEncoder.encode(password));
        user.setEnabled(true);
        userRepository.save(user);
        // 초대 used_at 마킹
        invite.setUsedAt(java.time.Instant.now());
        whitelistInviteRepository.save(invite);
        return user.getEmail();
    }
}
