package com.stay.booking;

import java.util.TimeZone;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class StayBookingApplication {

	public static void main(String[] args) {
		// 숙박일(stay_date)은 숙소가 있는 한국 날짜 기준이다
		TimeZone.setDefault(TimeZone.getTimeZone("Asia/Seoul"));
		SpringApplication.run(StayBookingApplication.class, args);
	}

}
