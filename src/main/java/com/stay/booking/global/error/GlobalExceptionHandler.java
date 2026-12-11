package com.stay.booking.global.error;

import java.util.List;
import java.util.Map;

import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

import lombok.extern.slf4j.Slf4j;

/**
 * 모든 에러를 RFC 9457 ProblemDetail 형식으로 응답한다.
 * 추가 필드: code(ErrorCode), errors(필드 검증 실패 목록)
 */
@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler extends ResponseEntityExceptionHandler {

	@ExceptionHandler(BusinessException.class)
	public ProblemDetail handleBusiness(BusinessException e) {
		ErrorCode code = e.getErrorCode();
		log.info("business exception: code={}, message={}", code.getCode(), e.getMessage());
		return problem(code, e.getMessage());
	}

	@ExceptionHandler(Exception.class)
	public ProblemDetail handleUnexpected(Exception e) {
		log.error("unexpected exception", e);
		return problem(ErrorCode.INTERNAL_ERROR, ErrorCode.INTERNAL_ERROR.getMessage());
	}

	@Override
	protected ResponseEntity<Object> handleMethodArgumentNotValid(MethodArgumentNotValidException ex,
			HttpHeaders headers, HttpStatusCode status, WebRequest request) {
		ProblemDetail body = problem(ErrorCode.INVALID_INPUT, ErrorCode.INVALID_INPUT.getMessage());
		List<Map<String, String>> errors = ex.getBindingResult().getFieldErrors().stream()
			.map(f -> Map.of("field", f.getField(), "reason", String.valueOf(f.getDefaultMessage())))
			.toList();
		body.setProperty("errors", errors);
		return ResponseEntity.status(ErrorCode.INVALID_INPUT.getStatus()).body(body);
	}

	private static ProblemDetail problem(ErrorCode code, String detail) {
		ProblemDetail body = ProblemDetail.forStatusAndDetail(code.getStatus(), detail);
		body.setTitle(code.name());
		body.setProperty("code", code.getCode());
		return body;
	}

}
