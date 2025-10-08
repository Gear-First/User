package com.gearfirst.user.api.auth.service;

import com.gearfirst.user.api.admin.dto.InviteCreateRequest;
import com.gearfirst.user.api.auth.dto.response.InviteResponse;

public interface AuthService {
    InviteResponse createInvite(InviteCreateRequest request);
}
