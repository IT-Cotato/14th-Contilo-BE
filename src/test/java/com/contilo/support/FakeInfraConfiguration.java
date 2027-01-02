package com.contilo.support;

import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;

// 외부 API 가짜 구현을 모아 등록하는 자리.
// 인스타·LLM·메일도 같은 패턴으로 여기에 @Bean을 추가하면 됨
@TestConfiguration
public class FakeInfraConfiguration {

    // 반환 타입을 FakeFileStorage로 둬서 테스트가 markUploaded()까지 쓸 수 있게 함
    @Bean
    public FakeFileStorage fileStorage() {
        return new FakeFileStorage();
    }
}
