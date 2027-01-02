package com.contilo.global.auth;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.contilo.global.error.AuthErrorCode;
import com.contilo.global.error.BusinessException;
import com.contilo.global.error.GlobalErrorCode;
import java.time.Duration;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class JwtTokenProviderTest {

    // HS256은 32바이트 이상이어야 하므로 충분히 긴 문자열을 씀
    private static final String SECRET = "test-secret-key-for-unit-test-only-must-be-long-enough";
    private static final Long MEMBER_ID = 1L;

    private final JwtTokenProvider provider =
            new JwtTokenProvider(SECRET, Duration.ofMinutes(30), Duration.ofDays(14));

    @Test
    @DisplayName("액세스 토큰을 발급하고 파싱하면 회원 ID가 나온다")
    void createAndParseAccessToken() {
        String token = provider.createAccessToken(MEMBER_ID);

        assertThat(provider.parseAccessToken(token)).isEqualTo(MEMBER_ID);
    }

    @Test
    @DisplayName("리프레시 토큰을 발급하고 파싱하면 회원 ID가 나온다")
    void createAndParseRefreshToken() {
        String token = provider.createRefreshToken(MEMBER_ID);

        assertThat(provider.parseRefreshToken(token)).isEqualTo(MEMBER_ID);
    }

    @Test
    @DisplayName("리프레시 토큰을 액세스 토큰 자리에 쓰면 거부한다")
    void rejectsRefreshTokenUsedAsAccessToken() {
        String refreshToken = provider.createRefreshToken(MEMBER_ID);

        assertThatThrownBy(() -> provider.parseAccessToken(refreshToken))
                .isInstanceOf(BusinessException.class)
                .extracting("errorCode")
                .isEqualTo(GlobalErrorCode.UNAUTHORIZED);
    }

    @Test
    @DisplayName("만료된 액세스 토큰은 AUTH_TOKEN_EXPIRED로 구분한다")
    void expiredAccessTokenHasOwnCode() {
        // 유효 기간을 음수로 줘서 발급하자마자 만료된 토큰을 만듦
        JwtTokenProvider expiredProvider =
                new JwtTokenProvider(SECRET, Duration.ofSeconds(-10), Duration.ofDays(14));
        String token = expiredProvider.createAccessToken(MEMBER_ID);

        assertThatThrownBy(() -> provider.parseAccessToken(token))
                .isInstanceOf(BusinessException.class)
                .extracting("errorCode")
                .isEqualTo(AuthErrorCode.AUTH_TOKEN_EXPIRED);
    }

    @Test
    @DisplayName("만료된 리프레시 토큰은 AUTH_REFRESH_INVALID로 구분한다")
    void expiredRefreshTokenHasOwnCode() {
        JwtTokenProvider expiredProvider =
                new JwtTokenProvider(SECRET, Duration.ofMinutes(30), Duration.ofSeconds(-10));
        String token = expiredProvider.createRefreshToken(MEMBER_ID);

        assertThatThrownBy(() -> provider.parseRefreshToken(token))
                .isInstanceOf(BusinessException.class)
                .extracting("errorCode")
                .isEqualTo(AuthErrorCode.AUTH_REFRESH_INVALID);
    }

    @Test
    @DisplayName("다른 키로 서명된 토큰은 거부한다")
    void rejectsTokenSignedWithDifferentKey() {
        JwtTokenProvider attacker =
                new JwtTokenProvider(
                        "another-secret-key-that-is-also-long-enough-to-use",
                        Duration.ofMinutes(30),
                        Duration.ofDays(14));
        String forged = attacker.createAccessToken(MEMBER_ID);

        assertThatThrownBy(() -> provider.parseAccessToken(forged))
                .isInstanceOf(BusinessException.class)
                .extracting("errorCode")
                .isEqualTo(GlobalErrorCode.UNAUTHORIZED);
    }

    @Test
    @DisplayName("형식이 깨진 문자열은 거부한다")
    void rejectsMalformedToken() {
        assertThatThrownBy(() -> provider.parseAccessToken("이건토큰이아님"))
                .isInstanceOf(BusinessException.class)
                .extracting("errorCode")
                .isEqualTo(GlobalErrorCode.UNAUTHORIZED);
    }
}
