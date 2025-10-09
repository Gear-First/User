package com.gearfirst.user.api.auth;

import com.gearfirst.user.api.auth.dto.request.InviteAcceptRequest;
import com.gearfirst.user.api.auth.service.AuthService;
import com.gearfirst.user.common.response.ApiResponse;
import com.gearfirst.user.common.response.SuccessStatus;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/invites")
@RequiredArgsConstructor
public class InvitePublicController {
    private final AuthService authService;

    @PostMapping("/accept")
    public ResponseEntity<ApiResponse<Map<String, String>>> acceptInvite(@RequestBody InviteAcceptRequest request) {
        String email = authService.acceptInvite(request);
        Map<String, String> response = new HashMap<>();
        response.put("email", email);
        return ApiResponse.success(SuccessStatus.INVITE_CREATED, response);
    }
}
