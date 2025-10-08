package com.gearfirst.user.api.auth.service.impl;

import com.gearfirst.user.api.admin.dto.InviteCreateRequest;
import com.gearfirst.user.api.auth.dto.response.InviteResponse;
import com.gearfirst.user.api.auth.entity.WhitelistInvite;
import com.gearfirst.user.api.auth.repository.WhitelistInviteRepository;
import com.gearfirst.user.api.auth.service.AuthService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {
    private final WhitelistInviteRepository whitelistInviteRepository;

    @Override
    public InviteResponse createInvite(InviteCreateRequest request) {
        String token = UUID.randomUUID().toString();
        Instant expiresAt = Instant.now().plusSeconds(48 * 3600);
        WhitelistInvite invite = new WhitelistInvite();
        invite.setEmail(request.getEmail());
        invite.setName(request.getName());
        invite.setRole("ROLE_" + request.getRole());
        invite.setPhone(request.getPhone());
        invite.setToken(token);
        invite.setExpiresAt(expiresAt);
        whitelistInviteRepository.save(invite);
        return new InviteResponse(token, request.getEmail(), expiresAt.toString());
    }
}
