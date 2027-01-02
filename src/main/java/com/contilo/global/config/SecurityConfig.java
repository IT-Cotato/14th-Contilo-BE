package com.contilo.global.config;

import com.contilo.global.auth.CustomAccessDeniedHandler;
import com.contilo.global.auth.CustomAuthenticationEntryPoint;
import com.contilo.global.auth.JwtAuthenticationFilter;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

@Configuration
@EnableWebSecurity
@RequiredArgsConstructor
public class SecurityConfig {

    private final CustomAuthenticationEntryPoint authenticationEntryPoint;
    private final CustomAccessDeniedHandler accessDeniedHandler;
    private final JwtAuthenticationFilter jwtAuthenticationFilter;

    // 인증 없이 열어둘 경로
    private static final String[] PUBLIC_PATHS = {
        "/swagger-ui/**",
        "/swagger-ui.html",
        "/v3/api-docs/**",
        "/actuator/health",
        "/api/v1/auth/**"
    };

    // yaml의 app.cors.allowed-origins 값을 주입받음. 쉼표로 구분하면 여러 개 가능함
    @Value("${app.cors.allowed-origins}")
    private String[] allowedOrigins;

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http.cors(Customizer.withDefaults()) // 아래 corsConfigurationSource 빈을 사용함
                .csrf(AbstractHttpConfigurer::disable) // JWT 방식이라 CSRF 토큰 불필요
                .httpBasic(AbstractHttpConfigurer::disable) // 기본 로그인 창 끔
                .formLogin(AbstractHttpConfigurer::disable)
                .sessionManagement(
                        session ->
                                session.sessionCreationPolicy(
                                        SessionCreationPolicy.STATELESS)) // 세션 안 씀
                .authorizeHttpRequests(
                        auth ->
                                auth.requestMatchers(PUBLIC_PATHS)
                                        .permitAll()
                                        .anyRequest()
                                        .authenticated())
                .exceptionHandling(
                        handler ->
                                handler.authenticationEntryPoint(authenticationEntryPoint) // 401
                                        .accessDeniedHandler(accessDeniedHandler)) // 403
                // 아이디·비밀번호 인증 필터보다 먼저 실행해 토큰으로 인증을 끝냄
                .addFilterBefore(
                        jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    // CORS 허용 규칙. 브라우저가 다른 출처의 API를 부를 수 있는 조건을 정함
    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration config = new CorsConfiguration();

        // 허용할 프론트 주소. 로컬은 localhost:3000, 배포는 환경변수 값을 사용함
        config.setAllowedOrigins(List.of(allowedOrigins));

        config.setAllowedMethods(List.of("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"));
        config.setAllowedHeaders(List.of("*"));

        // Refresh 토큰 쿠키를 주고받으려면 필수임. true면 allowedOrigins에 *를 쓸 수 없음
        config.setAllowCredentials(true);

        // 사전 요청(preflight) 결과를 1시간 재사용해 요청 수를 줄임
        config.setMaxAge(3600L);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", config); // 모든 경로에 같은 규칙 적용
        return source;
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder(); // 비밀번호 해시 저장용
    }
}
