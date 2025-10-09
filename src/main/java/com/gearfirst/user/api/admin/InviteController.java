package com.gearfirst.user.api.admin;

import com.gearfirst.user.api.admin.dto.InviteCreateRequest;
import com.gearfirst.user.api.auth.dto.response.InviteResponse;
import com.gearfirst.user.api.auth.service.AuthService;
import com.gearfirst.user.common.response.ApiResponse;
import com.gearfirst.user.common.response.SuccessStatus;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/admin/invites")
@RequiredArgsConstructor
public class InviteController {
    private final AuthService authService;

    @PostMapping
    public ResponseEntity<ApiResponse<InviteResponse>> createInvite(@RequestBody InviteCreateRequest request) {
        InviteResponse response = authService.createInvite(request);
        return ApiResponse.success(SuccessStatus.INVITE_CREATED, response);
    }

}
