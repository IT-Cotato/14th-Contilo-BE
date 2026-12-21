package com.contilo.global.logging;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.UUID;

@Slf4j
@Component
@Order(Ordered.HIGHEST_PRECEDENCE)     // 가장 먼저 실행돼야 모든 로그에 traceId가 찍힘
public class TraceIdFilter extends OncePerRequestFilter {

    private static final String TRACE_ID = "traceId";

    // 로그를 남길 필요 없는 경로
    private static final String[] SKIP_PATHS = {
            "/swagger-ui", "/v3/api-docs", "/actuator", "/favicon.ico"
    };

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {

        MDC.put(TRACE_ID, UUID.randomUUID().toString().substring(0, 8));
        long startedAt = System.currentTimeMillis();

        try {
            filterChain.doFilter(request, response);
        } finally {
            if (shouldLog(request.getRequestURI())) {
                long took = System.currentTimeMillis() - startedAt;
                log.info("{} {} -> {} ({}ms)",
                        request.getMethod(),
                        request.getRequestURI(),
                        response.getStatus(),
                        took);
            }
            MDC.clear();    // 스레드 재사용 시 값이 남지 않도록 반드시 정리함
        }
    }

    private boolean shouldLog(String uri) {
        for (String skip : SKIP_PATHS) {
            if (uri.startsWith(skip)) {
                return false;
            }
        }
        return true;
    }
}