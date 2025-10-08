package com.gearfirst.user.api.admin;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;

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

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test-h2")
class InviteControllerTest {

    @Autowired
    MockMvc mockMvc;

    @MockBean
    JwtDecoder jwtDecoder;

    @Test
    @WithMockUser(roles = "ADMIN")
    @DisplayName("[RED] 초대 생성 성공: 201, token/email/expiresAt 반환")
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
        // given: 사전 초대 생성
        String inviteToken = "test-invite-token";
        // 실제 구현(GREEN)에서는 DB에 해당 토큰의 초대가 있어야 함
        // RED 단계에서는 우선 요청/응답 구조만 검증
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
                .andExpect(jsonPath("$.email").exists());
    }
}
