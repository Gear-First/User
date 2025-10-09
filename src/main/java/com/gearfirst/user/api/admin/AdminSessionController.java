package com.gearfirst.user.api.admin;

import com.gearfirst.user.common.config.security.TokenBlacklistService;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/admin/users")
public class AdminSessionController {
    private final TokenBlacklistService tokenBlacklistService;

    public AdminSessionController(TokenBlacklistService tokenBlacklistService) {
        this.tokenBlacklistService = tokenBlacklistService;
    }

    // 임시: 전체 토큰 목록 반환 (실제 운영 시 사용자별 관리 필요)
    @GetMapping("/{id}/sessions")
    public ResponseEntity<List<String>> getUserSessions(@PathVariable Long id) {
        // 사용자별 토큰만 반환
        return ResponseEntity.ok(tokenBlacklistService.getTokensByUser(id));
    }

    @PostMapping("/{id}/revoke-session")
    public ResponseEntity<Void> revokeUserSessions(@PathVariable Long id) {
        // 해당 사용자의 토큰만 블랙리스트 처리
        tokenBlacklistService.blacklistAllForUser(id);
        return ResponseEntity.ok().build();
    }
}
