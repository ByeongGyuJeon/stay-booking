package com.stay.booking.global.config;

import java.time.Clock;
import java.time.ZoneId;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * 현재 시각은 반드시 이 Clock으로 얻는다 (LocalDateTime.now() 직접 호출 금지).
 * 가예약 만료, 환불 기준일, 노쇼 판정을 테스트에서 시간을 고정해 검증하기 위함.
 */
@Configuration(proxyBeanMethods = false)
public class ClockConfig {

	public static final ZoneId ZONE = ZoneId.of("Asia/Seoul");

	@Bean
	public Clock clock() {
		return Clock.system(ZONE);
	}

}
