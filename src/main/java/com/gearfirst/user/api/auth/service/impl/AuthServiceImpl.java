package com.gearfirst.user.api.auth.service.impl;

import com.gearfirst.user.api.admin.dto.InviteCreateRequest;
import com.gearfirst.user.api.auth.dto.response.InviteResponse;
import com.gearfirst.user.api.auth.dto.response.LoginResponseDto;
import com.gearfirst.user.api.auth.entity.User;
import com.gearfirst.user.api.auth.repository.UserRepository;
import com.gearfirst.user.api.auth.service.AuthService;
import com.gearfirst.user.api.auth.util.JwtProvider;
import com.gearfirst.user.common.config.security.TokenBlacklistService;
import com.gearfirst.user.common.exception.BadRequestException;
import com.gearfirst.user.common.exception.UnAuthorizedException;
import com.gearfirst.user.common.response.ErrorStatus;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import lombok.AllArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@AllArgsConstructor
public class AuthServiceImpl implements AuthService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtProvider jwtProvider;
    private final TokenBlacklistService tokenBlacklistService;

    // 임시 Refresh Token 저장소 (운영 시 Redis/DB로 대체)
    private final Map<String, String> refreshTokenStore = new ConcurrentHashMap<>();

    @Override
    public InviteResponse createInvite(InviteCreateRequest request) {
        // Email duplicate check
        if (userRepository.findByEmail(request.getEmail()).isPresent()) {
            throw new BadRequestException(ErrorStatus.INVITE_EMAIL_DUPLICATE);
        }
        // Password policy validation (8+ with upper/lower/digit/special)
        String password = request.getPassword();
        if (password == null || !password.matches(
                "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[!@#$%^&*()_+\\-=`~{}\\[\\]:;\"'<>,.?/]).{8,}$")) {
            throw new BadRequestException(ErrorStatus.INVITE_PASSWORD_POLICY);
        }
        // Create user immediately (admin-provided password)
        User user = new User();
        user.setEmail(request.getEmail());
        user.setName(request.getName());
        user.setRole("ROLE_" + request.getRole());
        user.setPhone(request.getPhone());
        user.setPasswordHash(passwordEncoder.encode(password));
        user.setEnabled(true);
        userRepository.save(user);
        // No separate invite acceptance step anymore; keep response for backward compatibility
        return new InviteResponse(null, request.getEmail(), null);
    }


    @Override
    public LoginResponseDto loginWithJwt(String email, String password) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new BadRequestException(ErrorStatus.USER_NOT_FOUND));
        // 블랙리스트 사용자 차단
        if (tokenBlacklistService.isUserBlacklisted(user.getId())) {
            throw new UnAuthorizedException(ErrorStatus.USER_BLACKLISTED);
        }
        if (!passwordEncoder.matches(password, user.getPasswordHash())) {
            throw new BadRequestException(ErrorStatus.INVALID_PASSWORD);
        }
        String accessToken = jwtProvider.createAccessToken(user.getId(), user.getRole(), user.getEmail());
        String refreshToken = jwtProvider.createRefreshToken(user.getId(), user.getRole(), user.getEmail());
        refreshTokenStore.put(refreshToken, user.getEmail());
        tokenBlacklistService.storeToken(user.getId(), accessToken);
        tokenBlacklistService.storeToken(user.getId(), refreshToken);
        return new LoginResponseDto(accessToken, refreshToken, user.getEmail(), user.getName(), user.getRole());
    }

    @Override
    public Map<String, String> reissueToken(String refreshToken) {
        if (!jwtProvider.validateToken(refreshToken) || !refreshTokenStore.containsKey(refreshToken)) {
            throw new BadRequestException(ErrorStatus.INVALID_TOKEN);
        }
        // 블랙리스트된 Refresh 토큰은 거부
        if (tokenBlacklistService.isBlacklisted(refreshToken)) {
            throw new BadRequestException(ErrorStatus.INVALID_TOKEN);
        }
        String email = refreshTokenStore.get(refreshToken);
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new BadRequestException(ErrorStatus.USER_NOT_FOUND));
        // 블랙리스트 사용자 차단
        if (tokenBlacklistService.isUserBlacklisted(user.getId())) {
            throw new UnAuthorizedException(ErrorStatus.USER_BLACKLISTED);
        }
        String newAccessToken = jwtProvider.createAccessToken(user.getId(), user.getRole(), user.getEmail());
        tokenBlacklistService.storeToken(user.getId(), newAccessToken);
        Map<String, String> result = new HashMap<>();
        result.put("accessToken", newAccessToken);
        return result;
    }

    @Override
    public void logout(String accessToken, String refreshToken) {
        // 로그아웃도 블랙리스트 사용자에 대해 금지 요구사항 반영
        try {
            String tokenToCheck = accessToken != null ? accessToken : refreshToken;
            if (tokenToCheck != null && jwtProvider.validateToken(tokenToCheck)) {
                Long uid = jwtProvider.getId(tokenToCheck);
                if (uid != null && tokenBlacklistService.isUserBlacklisted(uid)) {
                    throw new UnAuthorizedException(ErrorStatus.USER_BLACKLISTED);
                }
            }
        } catch (Exception ignore) {
            // 토큰 파싱 실패 시 기존 로직 진행
        }
        if (accessToken != null && jwtProvider.validateToken(accessToken)) {
            tokenBlacklistService.blacklist(accessToken);
        }
        if (refreshToken != null && jwtProvider.validateToken(refreshToken)) {
            tokenBlacklistService.blacklist(refreshToken);
            refreshTokenStore.remove(refreshToken);
        }
    }
}
