package com.contilo.global.error;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.contilo.global.auth.JwtTokenProvider;
import com.contilo.support.IntegrationTestSupport;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.bind.annotation.*;

@AutoConfigureMockMvc
@Import(GlobalExceptionHandlerTest.ExceptionTestController.class) // 아래 테스트용 컨트롤러를 빈으로 등록함
class GlobalExceptionHandlerTest extends IntegrationTestSupport {

    private static final Long MEMBER_ID = 1L;

    @Autowired private MockMvc mockMvc;
    @Autowired private JwtTokenProvider jwtTokenProvider;

    // 모든 경로가 인증을 요구하므로 요청마다 붙일 토큰을 만듦
    private String bearer() {
        return "Bearer " + jwtTokenProvider.createAccessToken(MEMBER_ID);
    }

    @Test
    @DisplayName("없는 주소는 404 NOT_FOUND를 반환한다")
    void notFound() throws Exception {
        mockMvc.perform(get("/api/v1/does-not-exist").header("Authorization", bearer()))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("NOT_FOUND"));
    }

    @Test
    @DisplayName("POST만 있는 주소에 GET을 보내면 405를 반환한다")
    void methodNotAllowed() throws Exception {
        mockMvc.perform(get("/api/v1/test/items").header("Authorization", bearer()))
                .andExpect(status().isMethodNotAllowed())
                .andExpect(jsonPath("$.code").value("METHOD_NOT_ALLOWED"));
    }

    @Test
    @DisplayName("깨진 JSON은 400 INVALID_INPUT을 반환한다")
    void unreadableBody() throws Exception {
        mockMvc.perform(
                        post("/api/v1/test/items")
                                .header("Authorization", bearer())
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("{\"name\": ")) // 중괄호가 닫히지 않은 본문임
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("INVALID_INPUT"));
    }

    @Test
    @DisplayName("숫자 자리에 글자가 오면 400과 함께 필드명을 알려준다")
    void typeMismatch() throws Exception {
        mockMvc.perform(
                        get("/api/v1/test/items/abc") // Long 자리에 글자를 넣음
                                .header("Authorization", bearer()))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("INVALID_INPUT"))
                .andExpect(jsonPath("$.errors[0].field").value("id"));
    }

    @Test
    @DisplayName("필수 쿼리 파라미터가 빠지면 400과 함께 필드명을 알려준다")
    void missingParameter() throws Exception {
        mockMvc.perform(
                        get("/api/v1/test/search") // keyword를 빼고 호출함
                                .header("Authorization", bearer()))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("INVALID_INPUT"))
                .andExpect(jsonPath("$.errors[0].field").value("keyword"));
    }

    // 예외를 터뜨릴 엔드포인트만 모아 둔 테스트 전용 컨트롤러.
    // 테스트 소스에만 있으므로 운영 코드에는 영향이 없음
    @RestController
    static class ExceptionTestController {

        @GetMapping("/api/v1/test/items/{id}")
        String getItem(@PathVariable Long id) {
            return "ok";
        }

        @PostMapping("/api/v1/test/items")
        String createItem(@RequestBody TestRequest request) {
            return "ok";
        }

        @GetMapping("/api/v1/test/search")
        String search(@RequestParam String keyword) {
            return "ok";
        }

        record TestRequest(String name) {}
    }
}
