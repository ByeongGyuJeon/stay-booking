package com.stay.booking.global.error;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;

/** Docker 없이 실행되는 슬라이스 테스트: 에러 응답 형식 확인 */
@WebMvcTest(controllers = GlobalExceptionHandlerTest.TestController.class)
@Import(GlobalExceptionHandlerTest.TestController.class)
class GlobalExceptionHandlerTest {

	@Autowired
	MockMvc mockMvc;

	@Test
	void 비즈니스_예외는_에러코드와_상태로_응답한다() throws Exception {
		mockMvc.perform(get("/test/conflict"))
			.andExpect(status().isConflict())
			.andExpect(jsonPath("$.code").value("C003"))
			.andExpect(jsonPath("$.title").value("CONFLICT"));
	}

	@Test
	void 검증_실패는_필드별_사유를_담아_400으로_응답한다() throws Exception {
		mockMvc.perform(post("/test/validate")
				.contentType(MediaType.APPLICATION_JSON)
				.content("{\"name\":\"\",\"guests\":0}"))
			.andExpect(status().isBadRequest())
			.andExpect(jsonPath("$.code").value("C001"))
			.andExpect(jsonPath("$.errors.length()").value(2));
	}

	@Test
	void 예상하지_못한_예외는_내부_정보_없이_500으로_응답한다() throws Exception {
		mockMvc.perform(get("/test/boom"))
			.andExpect(status().isInternalServerError())
			.andExpect(jsonPath("$.code").value("C999"))
			.andExpect(jsonPath("$.detail").value(ErrorCode.INTERNAL_ERROR.getMessage()));
	}

	@RestController
	static class TestController {

		@GetMapping("/test/conflict")
		void conflict() {
			throw new BusinessException(ErrorCode.CONFLICT);
		}

		@GetMapping("/test/boom")
		void boom() {
			throw new IllegalStateException("secret internal detail");
		}

		@PostMapping("/test/validate")
		void validate(@Valid @RequestBody Request request) {
		}

		record Request(@NotBlank String name, @Min(1) int guests) {
		}

	}

}
