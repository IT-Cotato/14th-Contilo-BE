package com.contilo.global.auth;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.contilo.support.IntegrationTestSupport;
import java.time.Duration;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.HttpHeaders;
import org.springframework.test.web.servlet.MockMvc;

@AutoConfigureMockMvc
class JwtAuthenticationFilterTest extends IntegrationTestSupport {

    // 아직 만든 API가 없지만 anyRequest().authenticated() 때문에 인증 검사는 동작함
    private static final String PROTECTED_PATH = "/api/v1/ping";

    @Autowired private MockMvc mockMvc;

    // 만료된 토큰을 만들려면 운영과 같은 비밀키가 필요함
    @Value("${app.jwt.secret}")
    private String secret;

    @Test
    @DisplayName("만료된 액세스 토큰은 AUTH_TOKEN_EXPIRED를 반환한다")
    void returnsTokenExpiredForExpiredToken() throws Exception {
        // 유효 기간을 음수로 줘서 이미 만료된 토큰을 만듦
        String expired =
                new JwtTokenProvider(secret, Duration.ofSeconds(-10), Duration.ofDays(14))
                        .createAccessToken(1L);

        mockMvc.perform(get(PROTECTED_PATH).header(HttpHeaders.AUTHORIZATION, "Bearer " + expired))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.code").value("AUTH_TOKEN_EXPIRED"));
    }

    @Test
    @DisplayName("서명이 다른 토큰은 UNAUTHORIZED를 반환한다")
    void returnsUnauthorizedForForgedToken() throws Exception {
        String forged =
                new JwtTokenProvider(
                                "another-secret-key-that-is-also-long-enough-ok",
                                Duration.ofMinutes(30),
                                Duration.ofDays(14))
                        .createAccessToken(1L);

        mockMvc.perform(get(PROTECTED_PATH).header(HttpHeaders.AUTHORIZATION, "Bearer " + forged))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.code").value("UNAUTHORIZED"));
    }

    @Test
    @DisplayName("토큰 없이 보호된 경로를 호출하면 401을 반환한다")
    void returnsUnauthorizedWithoutToken() throws Exception {
        mockMvc.perform(get(PROTECTED_PATH)).andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("공개 경로는 토큰 없이도 접근할 수 있다")
    void allowsPublicPathWithoutToken() throws Exception {
        mockMvc.perform(get("/actuator/health")).andExpect(status().isOk());
    }
}
