package com.contilo.global.config;

import java.time.OffsetDateTime;
import java.util.Optional;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.auditing.DateTimeProvider;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

@Configuration
@EnableJpaAuditing(
        dateTimeProviderRef = "offsetDateTimeProvider") // @CreatedDate, @LastModifiedDate 동작시킴
public class JpaAuditingConfig {

    // 기본 제공자는 LocalDateTime을 만들어 OffsetDateTime 필드에 넣지 못하므로 직접 등록
    @Bean
    public DateTimeProvider offsetDateTimeProvider() {
        return () -> Optional.of(OffsetDateTime.now());
    }
}
