package com.contilo;

import com.contilo.support.IntegrationTestSupport;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class ContiloApplicationTests extends IntegrationTestSupport {

	@Test
	@DisplayName("애플리케이션 컨텍스트가 정상적으로 로드된다")
	void contextLoads() {
		org.junit.jupiter.api.Assertions.fail("CI 실패 검증용");
	}
}