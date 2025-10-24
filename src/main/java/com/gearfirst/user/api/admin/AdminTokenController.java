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
/**
 * Admin token management endpoints: list tokens for a user and revoke them.
 * Uses TokenBlacklistService; no server-side HTTP sessions are used.
 */
public class AdminTokenController {
    private final TokenBlacklistService tokenBlacklistService;

    public AdminTokenController(TokenBlacklistService tokenBlacklistService) {
        this.tokenBlacklistService = tokenBlacklistService;
    }

    // 임시: 전체 토큰 목록 반환 (실제 운영 시 사용자별 관리 필요)
    @GetMapping("/{id}/tokens")
    public ResponseEntity<List<String>> getUserTokens(@PathVariable Long id) {
        // 사용자별 토큰만 반환
        return ResponseEntity.ok(tokenBlacklistService.getTokensByUser(id));
    }

    @PostMapping("/{id}/revoke-tokens")
    public ResponseEntity<Void> revokeUserTokens(@PathVariable Long id) {
        // 해당 사용자의 토큰만 블랙리스트 처리
        tokenBlacklistService.blacklistAllForUser(id);
        return ResponseEntity.ok().build();
    }
}
