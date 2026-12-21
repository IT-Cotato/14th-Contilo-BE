package com.contilo.support;

import com.contilo.TestcontainersConfiguration;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;

@SpringBootTest
@ActiveProfiles("test")                          // application-test.yaml 적용
@Import(TestcontainersConfiguration.class)       // PostgreSQL 18 컨테이너 자동 기동
public abstract class IntegrationTestSupport {
}