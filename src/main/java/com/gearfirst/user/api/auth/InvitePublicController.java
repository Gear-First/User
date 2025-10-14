package com.gearfirst.user.api.auth;

import com.gearfirst.user.api.auth.dto.request.InviteAcceptRequest;
import com.gearfirst.user.api.auth.service.AuthService;
import com.gearfirst.user.common.response.ApiResponse;
import com.gearfirst.user.common.response.SuccessStatus;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponses;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/invites")
@RequiredArgsConstructor
public class InvitePublicController {
    private final AuthService authService;

    @Operation(summary = "초대 수락 및 계정 활성화", description = "초대 토큰과 비밀번호로 계정을 활성화합니다.")
    @ApiResponses({
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "201", description = "초대 수락 및 계정 활성화 성공"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "잘못된 요청 또는 정책 위반"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "409", description = "중복/만료/이미 사용된 초대")
    })
    @PostMapping("/accept")
    public ResponseEntity<ApiResponse<Map<String, String>>> acceptInvite(@RequestBody InviteAcceptRequest request) {
        String email = authService.acceptInvite(request);
        Map<String, String> response = new HashMap<>();
        response.put("email", email);
        // 200 OK로 반환
        return ApiResponse.success(SuccessStatus.ACCEPT_SUCCESS, response);
    }
}
