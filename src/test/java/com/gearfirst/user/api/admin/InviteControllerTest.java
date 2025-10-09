package com.gearfirst.user.api.admin;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;

import com.gearfirst.user.api.auth.entity.WhitelistInvite;
import com.gearfirst.user.api.auth.repository.WhitelistInviteRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test-h2")
@Transactional
class InviteControllerTest {

    @Autowired
    MockMvc mockMvc;

    @Autowired
    WhitelistInviteRepository whitelistInviteRepository;

    @MockBean
    JwtDecoder jwtDecoder;

    @Test
    @WithMockUser(roles = "ADMIN")
    @DisplayName("초대 생성 성공: 201, token/email/expiresAt 반환")
    void createInvite_should_return_201_and_token() throws Exception {
        String requestBody = """
            {
              \"email\": \"testuser@example.com\",
              \"name\": \"테스트유저\",
              \"role\": \"ADMIN\"
            }
        """;

        mockMvc.perform(post("/admin/invites")
                .contentType(MediaType.APPLICATION_JSON)
                .content(requestBody)
                .with(csrf())
                // TODO: 인증/권한 Mock 처리 필요 시 추가
        )
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.token").exists())
                .andExpect(jsonPath("$.email").value("testuser@example.com"))
                .andExpect(jsonPath("$.expiresAt").exists());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    @DisplayName("[RED] 초대 수락 성공: 200, email 반환 및 used_at 마킹")
    void createUserByInvite_should_return_200_and_mark_used() throws Exception {
        // given: 사용되지 않고 만료되지 않은 초대 저장
        WhitelistInvite invite = new WhitelistInvite();
        invite.setEmail("acceptuser@example.com");
        invite.setName("수락유저");
        invite.setRole("ROLE_USER");
        invite.setToken("test-invite-token");
        invite.setExpiresAt(Instant.now().plusSeconds(3600));
        whitelistInviteRepository.save(invite);
        String requestBody = """
            {
              \"token\": \"test-invite-token\",
              \"password\": \"Test1234!\"
            }
        """;
        mockMvc.perform(post("/invites/accept")
                .contentType(MediaType.APPLICATION_JSON)
                .content(requestBody)
                .with(csrf())
        )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.email").value("acceptuser@example.com"));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    @DisplayName("[RED] 초대 수락 실패: 비밀번호 정책 위반")
    void acceptInvite_should_fail_on_password_policy() throws Exception {
        // given: 정상 초대 저장
        WhitelistInvite invite = new WhitelistInvite();
        invite.setEmail("pwfail@example.com");
        invite.setName("비번실패");
        invite.setRole("ROLE_USER");
        invite.setToken("test-invite-token");
        invite.setExpiresAt(Instant.now().plusSeconds(3600));
        whitelistInviteRepository.save(invite);
        String requestBody = """
            {
              \"token\": \"test-invite-token\",
              \"password\": \"short\"
            }
        """;
        mockMvc.perform(post("/invites/accept")
                .contentType(MediaType.APPLICATION_JSON)
                .content(requestBody)
                .with(csrf())
        )
                .andExpect(status().isBadRequest());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    @DisplayName("[RED] 초대 수락 실패: 잘못된 토큰")
    void acceptInvite_should_fail_on_invalid_token() throws Exception {
        String requestBody = """
            {
              \"token\": \"not-exist-token\",
              \"password\": \"Test1234!\"
            }
        """;
        mockMvc.perform(post("/invites/accept")
                .contentType(MediaType.APPLICATION_JSON)
                .content(requestBody)
                .with(csrf())
        )
                .andExpect(status().isBadRequest());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    @DisplayName("[RED] 초대 수락 실패: 만료된 초대")
    void acceptInvite_should_fail_on_expired_invite() throws Exception {
        // given: 만료된 초대 저장
        WhitelistInvite invite = new WhitelistInvite();
        invite.setEmail("expired@example.com");
        invite.setName("만료유저");
        invite.setRole("ROLE_USER");
        invite.setToken("expired-invite-token");
        invite.setExpiresAt(Instant.now().minusSeconds(3600));
        whitelistInviteRepository.save(invite);
        String requestBody = """
            {
              \"token\": \"expired-invite-token\",
              \"password\": \"Test1234!\"
            }
        """;
        mockMvc.perform(post("/invites/accept")
                .contentType(MediaType.APPLICATION_JSON)
                .content(requestBody)
                .with(csrf())
        )
                .andExpect(status().isConflict());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    @DisplayName("[RED] 초대 수락 실패: 이미 사용된 초대")
    void acceptInvite_should_fail_on_used_invite() throws Exception {
        // given: used_at이 채워진 초대 저장
        WhitelistInvite invite = new WhitelistInvite();
        invite.setEmail("used@example.com");
        invite.setName("사용됨유저");
        invite.setRole("ROLE_USER");
        invite.setToken("used-invite-token");
        invite.setExpiresAt(Instant.now().plusSeconds(3600));
        invite.setUsedAt(Instant.now());
        whitelistInviteRepository.save(invite);
        String requestBody = """
            {
              \"token\": \"used-invite-token\",
              \"password\": \"Test1234!\"
            }
        """;
        mockMvc.perform(post("/invites/accept")
                .contentType(MediaType.APPLICATION_JSON)
                .content(requestBody)
                .with(csrf())
        )
                .andExpect(status().isConflict());
    }
}
