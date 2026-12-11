# stay-booking

숙박 예약·결제·정산 플랫폼 (포트폴리오 프로젝트)

## 기술 스택
Java 17, Spring Boot 4.1, Spring Data JPA + QueryDSL 7 (OpenFeign 포크), MySQL 8.4, Flyway,
Testcontainers, Actuator + Prometheus + Grafana, GitHub Actions

## 실행 방법
사전 준비: JDK 17, Docker Desktop 실행

```bash
docker compose up -d          # MySQL(3306), Prometheus(9090), Grafana(3000, admin/admin)
./gradlew bootRun             # local 프로필로 실행 (localhost:8080)
```

- 헬스 체크: http://localhost:8080/actuator/health
- 지표: http://localhost:8080/actuator/prometheus

Docker 컨테이너 없이 실행하려면 `src/test/.../TestStayBookingApplication`을 실행합니다.
Testcontainers가 MySQL을 띄워 연결합니다. (Docker 자체는 필요)

## 테스트
```bash
./gradlew test                # 전체 (Testcontainers 사용, Docker 필요)
./gradlew test --tests '*GlobalExceptionHandlerTest'   # Docker 없이 도는 슬라이스 테스트
```

## 패키지 구조
```
com.stay.booking
├── global
│   ├── config     Clock, JPA Auditing, QueryDSL
│   ├── entity     BaseTimeEntity (created_at, updated_at)
│   └── error      ErrorCode, BusinessException, GlobalExceptionHandler (ProblemDetail)
└── (도메인 패키지는 기능별로 추가: accommodation, inventory, reservation, payment, settlement ...)
```

## 규칙
- **현재 시각은 주입받은 `Clock`으로만 얻는다.** `LocalDateTime.now()`를 직접 부르지 않는다.
  가예약 만료, 환불 기준일, 노쇼 판정을 테스트에서 시간을 고정해 검증하기 위해서다.
- **스키마는 Flyway로만 바꾼다.** `src/main/resources/db/migration/V{번호}__{설명}.sql`.
  `ddl-auto: validate`라서 엔티티와 스키마가 다르면 기동이 실패한다.
- **금액은 원 단위 `long`**, 숙박일은 `LocalDate`(한국 날짜, 그날 밤 숙박)로 다룬다.
- 에러는 `BusinessException(ErrorCode)`로 던진다. 응답은 ProblemDetail 형식에 `code` 필드가 붙는다.
- PR은 `.github/pull_request_template.md`에 맞춰 AI에 맡긴 범위, 직접 결정한 것, 검증을 적는다.

## 문서
- `docs/adr/` 설계 결정 기록 (`0000-template.md` 복사해서 사용)
- `docs/ai-mistakes.md` AI가 틀린 사례
- `docs/unknowns.md` 아직 이해하지 못한 코드
