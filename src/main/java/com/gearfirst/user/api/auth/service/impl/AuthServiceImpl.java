package com.gearfirst.user.api.auth.service.impl;

import com.gearfirst.user.api.admin.dto.InviteCreateRequest;
import com.gearfirst.user.api.auth.dto.request.InviteAcceptRequest;
import com.gearfirst.user.api.auth.dto.response.InviteResponse;
import com.gearfirst.user.api.auth.dto.response.LoginResponseDto;
import com.gearfirst.user.api.auth.entity.User;
import com.gearfirst.user.api.auth.entity.UserBlacklist;
import com.gearfirst.user.api.auth.entity.WhitelistInvite;
import com.gearfirst.user.api.auth.repository.UserBlacklistRepository;
import com.gearfirst.user.api.auth.repository.UserRepository;
import com.gearfirst.user.api.auth.repository.WhitelistInviteRepository;
import com.gearfirst.user.api.auth.service.AuthService;
import com.gearfirst.user.common.exception.BadRequestException;
import com.gearfirst.user.common.response.ErrorStatus;
import com.gearfirst.user.common.util.JwtUtil;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import java.time.Instant;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {
    private final WhitelistInviteRepository whitelistInviteRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    @Autowired
    private JwtUtil jwtUtil;
    @Autowired(required = false)
    private UserBlacklistRepository userBlacklistRepository;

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

    @Override
    public LoginResponseDto loginWithJwt(String email, String password) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new BadRequestException(ErrorStatus.AUTH_BAD_CREDENTIALS));
        if (!passwordEncoder.matches(password, user.getPasswordHash())) {
            throw new BadRequestException(ErrorStatus.AUTH_BAD_CREDENTIALS);
        }
        Map<String, Object> claims = new HashMap<>();
        claims.put("role", user.getRole());
        String accessToken = jwtUtil.generateAccessToken(email, claims);
        String refreshToken = jwtUtil.generateRefreshToken(email);
        return new LoginResponseDto(accessToken, refreshToken, user.getEmail(), user.getName(), user.getRole());
    }

    @Override
    public Map<String, String> reissueToken(String refreshToken) {
        try {
            Claims claims = jwtUtil.parseToken(refreshToken);
            String email = claims.getSubject();
            if (jwtUtil.isTokenExpired(refreshToken)) {
                throw new BadRequestException(ErrorStatus.TOKEN_EXPIRED);
            }
            // 블랙리스트 체크
            if (userBlacklistRepository != null && userBlacklistRepository.existsByToken(refreshToken)) {
                throw new BadRequestException(ErrorStatus.TOKEN_INVALID);
            }
            User user = userRepository.findByEmail(email)
                    .orElseThrow(() -> new BadRequestException(ErrorStatus.AUTH_BAD_CREDENTIALS));
            Map<String, Object> newClaims = new HashMap<>();
            newClaims.put("role", user.getRole());
            String newAccessToken = jwtUtil.generateAccessToken(email, newClaims);
            Map<String, String> result = new HashMap<>();
            result.put("accessToken", newAccessToken);
            return result;
        } catch (JwtException e) {
            throw new BadRequestException(ErrorStatus.TOKEN_INVALID);
        }
    }

    @Override
    public void logout(String accessToken, String refreshToken) {
        if (userBlacklistRepository != null) {
            if (accessToken != null) {
                userBlacklistRepository.save(new UserBlacklist(accessToken));
            }
            if (refreshToken != null) {
                userBlacklistRepository.save(new UserBlacklist(refreshToken));
            }
        }
    }
}
