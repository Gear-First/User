package com.gearfirst.user.api.auth.service;

import com.gearfirst.user.api.admin.dto.InviteCreateRequest;
import com.gearfirst.user.api.auth.dto.request.InviteAcceptRequest;
import com.gearfirst.user.api.auth.dto.response.InviteResponse;
import com.gearfirst.user.api.auth.dto.response.LoginResponseDto;

import java.util.Map;

public interface AuthService {
    InviteResponse createInvite(InviteCreateRequest request);
    String acceptInvite(InviteAcceptRequest request);

    /**
     * JWT 기반 로그인: 이메일/비밀번호로 인증 후 Access/Refresh 토큰 발급
     */
    LoginResponseDto loginWithJwt(String email, String password);

    /**
     * Refresh 토큰으로 Access 토큰 재발급
     */
    Map<String, String> reissueToken(String refreshToken);

    /**
     * 로그아웃: 토큰 블랙리스트 처리
     */
    void logout(String accessToken, String refreshToken);
}
