package com.gearfirst.user.api.auth.controller;

import com.gearfirst.user.api.auth.dto.response.LoginResponseDto;
import com.gearfirst.user.api.auth.service.AuthService;
import com.gearfirst.user.common.response.ApiResponse;
import com.gearfirst.user.common.response.SuccessStatus;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
public class AuthController {
    private final AuthService authService;

    @io.swagger.v3.oas.annotations.Operation(summary = "JWT 로그인", description = "이메일/비밀번호로 로그인하여 Access/Refresh 토큰을 발급합니다.")
    @ApiResponses({
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "로그인 성공, 토큰 반환"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "인증 실패")
    })
    @PostMapping("/login")
    public ResponseEntity<ApiResponse<LoginResponseDto>> login(@RequestParam String email, @RequestParam String password) {
        LoginResponseDto loginResponseDto = authService.loginWithJwt(email, password);
        return ApiResponse.success(SuccessStatus.LOGIN_SUCCESS, loginResponseDto);
    }

    @io.swagger.v3.oas.annotations.Operation(summary = "Access 토큰 재발급", description = "Refresh 토큰으로 Access 토큰을 재발급합니다.")
    @ApiResponses({
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "재발급 성공"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "토큰 만료/위조/블랙리스트")
    })
    @PostMapping("/reissue")
    public ResponseEntity<ApiResponse<Map<String, String>>> reissue(@RequestParam String refreshToken) {
        Map<String, String> result = authService.reissueToken(refreshToken);
        return ApiResponse.success(SuccessStatus.SEND_TOKEN_REISSUE_SUCCESS, result);
    }

    @io.swagger.v3.oas.annotations.Operation(summary = "로그아웃", description = "Access/Refresh 토큰을 블랙리스트 처리하여 로그아웃합니다.")
    @ApiResponses({
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "로그아웃 성공")
    })
    @PostMapping("/logout")
    public ResponseEntity<ApiResponse<Void>> logout(@RequestParam(required = false) String accessToken, @RequestParam(required = false) String refreshToken) {
        authService.logout(accessToken, refreshToken);
        return ApiResponse.success_only(SuccessStatus.LOGOUT_SUCCESS);
    }
}
