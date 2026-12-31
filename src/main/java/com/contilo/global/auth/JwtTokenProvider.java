package com.contilo.global.auth;

import com.contilo.global.error.AuthErrorCode;
import com.contilo.global.error.BusinessException;
import com.contilo.global.error.GlobalErrorCode;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.Instant;
import java.util.Date;

@Component
public class JwtTokenProvider {

    // 토큰 종류를 구분하는 클레임 이름. 리프레시 토큰을 API 호출에 쓰는 것을 막기 위함
    private static final String CLAIM_TYPE = "type";
    private static final String TYPE_ACCESS = "access";
    private static final String TYPE_REFRESH = "refresh";

    private final SecretKey key;
    private final Duration accessTokenValidity;
    private final Duration refreshTokenValidity;

    // 생성자 주입이라 테스트에서 Spring 없이 직접 만들 수 있음
    public JwtTokenProvider(
            @Value("${app.jwt.secret}") String secret,
            @Value("${app.jwt.access-token-validity}") Duration accessTokenValidity,
            @Value("${app.jwt.refresh-token-validity}") Duration refreshTokenValidity) {

        // 문자열 비밀키를 HMAC 서명용 키로 변환함. 32바이트 미만이면 여기서 예외가 남
        this.key = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
        this.accessTokenValidity = accessTokenValidity;
        this.refreshTokenValidity = refreshTokenValidity;
    }

    // 액세스 토큰 발급. 모든 API 요청에 붙여 보내는 토큰임
    public String createAccessToken(Long memberId) {
        return createToken(memberId, TYPE_ACCESS, accessTokenValidity);
    }

    // 리프레시 토큰 발급. 재발급에만 사용함
    public String createRefreshToken(Long memberId) {
        return createToken(memberId, TYPE_REFRESH, refreshTokenValidity);
    }

    private String createToken(Long memberId, String type, Duration validity) {
        Instant now = Instant.now();

        return Jwts.builder()
                .subject(String.valueOf(memberId))     // 토큰 주인. 꺼낼 때 memberId로 되돌림
                .claim(CLAIM_TYPE, type)               // access / refresh 구분
                .issuedAt(Date.from(now))              // 발급 시각
                .expiration(Date.from(now.plus(validity)))
                .signWith(key)                          // 서명. 위조를 막음
                .compact();                             // 최종 문자열로 변환
    }

    // 액세스 토큰을 검증하고 memberId를 꺼냄
    public Long parseAccessToken(String token) {
        return parseAndGetMemberId(token, TYPE_ACCESS);
    }

    // 리프레시 토큰을 검증하고 memberId를 꺼냄
    public Long parseRefreshToken(String token) {
        return parseAndGetMemberId(token, TYPE_REFRESH);
    }

    private Long parseAndGetMemberId(String token, String expectedType) {
        Claims claims = parseClaims(token, expectedType);
        return Long.valueOf(claims.getSubject());
    }

    private Claims parseClaims(String token, String expectedType) {
        try {
            Claims claims = Jwts.parser()
                    .verifyWith(key)                 // 서명이 우리 키로 만들어진 것인지 확인함
                    .build()
                    .parseSignedClaims(token)        // 만료됐으면 여기서 예외가 남
                    .getPayload();

            // 리프레시 토큰을 액세스 토큰 자리에 넣는 등의 오용을 막음
            if (!expectedType.equals(claims.get(CLAIM_TYPE, String.class))) {
                throw new BusinessException(GlobalErrorCode.UNAUTHORIZED);
            }

            return claims;

        } catch (ExpiredJwtException e) {
            // 만료만 따로 구분함. 프론트가 이 코드일 때만 재발급을 시도함
            if (TYPE_REFRESH.equals(expectedType)) {
                throw new BusinessException(AuthErrorCode.AUTH_REFRESH_INVALID);
            }
            throw new BusinessException(AuthErrorCode.AUTH_TOKEN_EXPIRED);

        } catch (JwtException | IllegalArgumentException e) {
            // 서명 불일치, 형식 오류, 빈 문자열 등
            throw new BusinessException(GlobalErrorCode.UNAUTHORIZED);
        }
    }
}