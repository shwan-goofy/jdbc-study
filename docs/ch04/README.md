# Ch4. 트랜잭션 이해

## 1. 트랜잭션 ACID

- 원자성(Atomicity): 모두 반영되거나 모두 반영되지 않는다
- 일관성(Consistency): 트랜잭션 전후에 데이터 규칙이 깨지지 않는다
- 격리성(Isolation): 동시에 실행돼도 서로 간섭하지 않는다
- 지속성(Durability): 커밋하면 영구히 반영된다

## 2. 커밋/롤백, 자동 커밋/수동 커밋

```text
autocommit = true (기본): 쿼리마다 자동으로 커밋한다. 쿼리 하나가 곧 트랜잭션이다
setAutoCommit(false):     수동 커밋 모드. 이때부터 commit() 또는 rollback() 을 호출할 때까지가 하나의 트랜잭션이다
```

## 3. 계좌이체 예제로 롤백 경험하기

```text
transfer(from, to, amount) 를 만든다
  - con.setAutoCommit(false) 로 트랜잭션을 시작한다
  - executeUpdate(from, -amount)  출금
  - executeUpdate(to, amount)     입금
  - 모두 성공하면 con.commit() 한다
  - 중간에 예외가 나면 con.rollback() 한다
  - finally 에서 setAutoCommit(true) 로 원복한다
    (풀에 커넥션을 반납할 때 상태가 오염되지 않게)
```

트랜잭션이 없으면 출금만 남는다. 트랜잭션이 있으면 롤백으로 원상복구된다.

중요한 함정이 하나 있다. 출금과 입금이 같은 커넥션 안에서 실행돼야 롤백이 동작한다.
쿼리마다 새 커넥션을 받으면 트랜잭션이 분리되어 rollback이 무효가 된다.
트랜잭션 경계 안에서는 Connection 객체를 파라미터로 넘겨 같은 트랜잭션을 유지해야 한다.
이 "커넥션 파라미터 전달" 번거로움을 스프링 트랜잭션 매니저가 ThreadLocal로 해결한다.

## 4. 트랜잭션 매니저의 등장 배경

위 코드의 문제: JDBC 트랜잭션 코드가 서비스 계층에 노출되어 있다.
JPA를 쓰면 `entityManager.getTransaction()`으로 바뀌고, 코드를 다시 고쳐야 한다.

스프링이 `PlatformTransactionManager` 인터페이스로 추상화한다.

```text
PlatformTransactionManager
  - getTransaction()   트랜잭션 시작
  - commit()           커밋
  - rollback()         롤백
구현체: DataSourceTransactionManager(JDBC), JpaTransactionManager(JPA)
서비스 코드는 인터페이스에만 의존한다
```

이 프로젝트는 Spring 4.2.0을 쓰므로 `spring-tx` 모듈에 이 인터페이스가 있다.

## 5. 격리 수준과 데드락

격리 수준(낮은 것부터): READ UNCOMMITTED → READ COMMITTED → REPEATABLE READ → SERIALIZABLE

```text
격리 수준이 낮을수록 동시성은 좋지만 데이터 이상(dirty read 등)이 생긴다
H2 기본값은 READ COMMITTED 이다
두 트랜잭션이 서로 상대의 락을 기다리면 데드락이다
  - DB가 타임아웃 또는 한쪽을 희생(victim)으로 골라 해소한다
```

## 6. 확인 방법

```bash
./gradlew test --tests "study.ch04.*"
```
