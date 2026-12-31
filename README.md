# JDBC → JPA → JVM 스터디

김영한 커리큘럼(스프링 DB 1편 → JPA 기본편)을 따르는 실습 프로젝트다.

## 환경

| 구성 | 버전 |
|---|---|
| JDK | 17 (로컬 기준 17.0.16) |
| Gradle | 9.4.1 (wrapper) |
| Spring Framework | 4.2.0.RELEASE |
| Hibernate | 5.6.15.Final |
| JUnit | 6.0.1 (given-when-then) |
| DB | H2 in-memory |

## 실행

```bash
./gradlew test          # 전체 챕터 테스트 실행
./gradlew test --tests "study.ch02.*"   # 특정 챕터만 실행
```

## 챕터 구성

### 준비 실습

| 챕터 | 패키지 | 주제 |
|---|---|---|
| [Ch00](docs/ch00/README.md) | `study.ch00.publicapi` | 공공 API 호출, JSON 응답 읽기, JUnit 검증 |

### Part 1. JDBC 기초 — "직접 다뤄보기"

| 챕터 | 패키지 | 주제 |
|---|---|---|
| Ch1 | docs/ch01 | JDBC 이론과 환경 준비 |
| Ch2 | study.ch02.jdbcbasic | JDBC로 직접 DB 다루기 |
| Ch3 | study.ch03.datasource | ConnectionPool과 DataSource |
| Ch4 | study.ch04.transaction | 트랜잭션 이해 |
| Ch5 | study.ch05.exception | 예외 처리와 JDBC 반복 문제 해결 |

### Part 2. JPA — "왜 이게 나왔는지부터"

| 챕터 | 패키지 | 주제 |
|---|---|---|
| Ch6 | docs/ch06 | SQL 중심 개발의 한계와 JPA 소개 |
| Ch7 | study.ch07.start | JPA 시작하기 |
| Ch8 | study.ch08.persistence | 영속성 컨텍스트 (핵심) |
| Ch9 | study.ch09.relation | 연관관계 매핑 |
| Ch10 | study.ch10.nplusone | N+1 문제와 해결 |
| Ch11 | study.ch11.advanced | JPA 마무리 |

### Part 3. JVM (부록)

| 챕터 | 패키지 | 주제 |
|---|---|---|
| Ch12 | docs/ch12 | JVM 기초 |

## 학습 원칙

1. 코드는 이전 챕터의 한계를 다음 챕터가 해결하는 식으로 발전한다.
   순수 JDBC(ch02) → DataSource/커넥션 풀(ch03) → 트랜잭션(ch04) → JdbcTemplate/예외 번역(ch05) → JPA(ch07~).
2. 각 챕터의 `docs/` 아래 README.md가 이론 → 예제 코드 순서 → 수도코드를 설명한다.
3. 모든 예제는 JUnit 6 테스트로 given-when-then 형태로 검증한다.
