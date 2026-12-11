package com.stay.booking.global.error;

import org.springframework.http.HttpStatus;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

/**
 * 공통 에러 코드. 도메인 에러(재고 부족, 환불 불가 등)는 기능을 만들 때 추가한다.
 */
@Getter
@RequiredArgsConstructor
public enum ErrorCode {

	INVALID_INPUT(HttpStatus.BAD_REQUEST, "C001", "잘못된 입력입니다."),
	NOT_FOUND(HttpStatus.NOT_FOUND, "C002", "대상을 찾을 수 없습니다."),
	CONFLICT(HttpStatus.CONFLICT, "C003", "현재 상태에서 처리할 수 없는 요청입니다."),
	INTERNAL_ERROR(HttpStatus.INTERNAL_SERVER_ERROR, "C999", "서버 오류가 발생했습니다.");

	private final HttpStatus status;
	private final String code;
	private final String message;

}
