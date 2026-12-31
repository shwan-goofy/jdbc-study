# Ch3. ConnectionPool과 DataSource

## 1. 매번 커넥션을 새로 맺으면 생기는 비용

DB 커넥션은 TCP 위에서 만들어진다.

```text
TCP 3-way handshake → 인증 → 세션 생성 → 쿼리 실행 → 종료
```

이 과정에 수십 ms가 걸린다. 요청마다 이걸 반복하면 응답 속도와 DB 부하가 모두 나빠진다.

## 2. 커넥션 풀 개념

```text
애플리케이션 시작 시 커넥션을 미리 만들어 풀에 보관한다
요청이 오면 풀에서 빌려 쓴다
사용이 끝나면 종료하지 않고 풀에 반납한다
```

이 프로젝트에서 쓰는 HikariCP가 사실상 표준이다.

## 3. DataSource 표준 인터페이스

Connection 획득 방법을 추상화한 javax.sql.DataSource 이다.

```text
DataSource 인터페이스에만 의존한다
  - getConnection() 하나가 전부다
구현체를 바꿔도 리포지토리 코드는 고치지 않는다
  - DriverManagerDataSource: 풀 없음. 매번 새 커넥션(학습/테스트용)
  - HikariDataSource: 커넥션 풀(실무용)
```

## 4. HikariCP 적용

```text
HikariDataSource 를 만든다
  - setJdbcUrl, setUsername, setMaximumPoolSize
dataSource.getConnection() 을 호출한다
  - 풀에 여유가 있으면 즉시 커넥션을 준다
  - 없으면 maxLifetime 안에서 대기한다
con.close() 를 호출한다
  - 진짜 닫는 게 아니라 풀에 반납한다
```

## 5. 이 챕터의 한계

커넥션 획득은 해결했다. 하지만 쿼리 하나가 실패했을 때
이미 실행된 쿼리가 그대로 남는 문제가 있다. → ch04 트랜잭션

## 6. 확인 방법

```bash
./gradlew test --tests "study.ch03.*"
```
