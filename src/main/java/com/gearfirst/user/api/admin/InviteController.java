package com.gearfirst.user.api.admin;

import com.gearfirst.user.api.admin.dto.InviteCreateRequest;
import com.gearfirst.user.api.auth.dto.request.InviteAcceptRequest;
import com.gearfirst.user.api.auth.dto.response.InviteResponse;
import com.gearfirst.user.api.auth.service.AuthService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/admin/invites")
@RequiredArgsConstructor
public class InviteController {
    private final AuthService authService;

    @PostMapping
    public ResponseEntity<InviteResponse> createInvite(@RequestBody InviteCreateRequest request) {
        InviteResponse response = authService.createInvite(request);
        return ResponseEntity.status(201).body(response);
    }

    @PostMapping("/accept")
    public ResponseEntity<Map<String, String>> acceptInvite(@RequestBody InviteAcceptRequest request) {
        String email = authService.acceptInvite(request);
        Map<String, String> response = new HashMap<>();
        response.put("email", email);
        return ResponseEntity.ok(response);
    }
}
