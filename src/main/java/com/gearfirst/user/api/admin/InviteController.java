package com.gearfirst.user.api.admin;

import com.gearfirst.user.api.admin.dto.InviteCreateRequest;
import com.gearfirst.user.api.auth.dto.response.InviteResponse;
import com.gearfirst.user.api.auth.service.AuthService;
import com.gearfirst.user.common.response.ApiResponse;
import com.gearfirst.user.common.response.SuccessStatus;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping({"/api/v1/admin/invites"})
@RequiredArgsConstructor
public class InviteController {
    private final AuthService authService;

    @Operation(summary = "관리자 초대 생성", description = "관리자가 신규 사용자를 초대합니다.")
    @ApiResponses({
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "초대 생성 성공"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "잘못된 요청 또는 중복 초대")
    })
    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping
    public ResponseEntity<ApiResponse<InviteResponse>> createInvite(@RequestBody InviteCreateRequest request) {
        InviteResponse response = authService.createInvite(request);
        return ApiResponse.success(SuccessStatus.INVITE_CREATED, response);
    }
}
