package com.gearfirst.user.api.admin.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class InviteCreateRequest {
    private String email;
    private String name;
    private String role;
    private String phone;
}
