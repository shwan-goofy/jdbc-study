# Ch5. 예외 처리와 JDBC 반복 문제 해결

## 1. 체크 예외 vs 언체크 예외

```text
체크 예외(Exception 상속)
  - 컴파일러가 catch 또는 throws 를 강제한다
  - 복구 가능성이 있을 때 쓴다
언체크 예외(RuntimeException 상속)
  - 선언하지 않아도 된다
  - 복구 불가능한 시스템 예외에 쓴다
```

## 2. SQLException을 서비스 계층이 왜 몰라야 하는가

SQLException은 체크 예외다. 서비스가 throws SQLException을 선언하면
서비스 계층이 JDBC 기술에 종속된다. JDBC에서 JPA로 바꾸면 서비스 코드를 전부 고쳐야 한다.

해법: 리포지토리가 런타임 예외로 전환한다.

```text
catch (SQLException e) {
    throw new MyDbException(e);   // 원인을 cause 로 보존한다
}
```

## 3. 데이터 접근 예외 계층화, DataAccessException과 번역

기술마다 예외가 다르다. H2의 중복 키 예외와 MySQL의 중복 키 예외 클래스가 다르다.
스프링이 `DataAccessException` 계층으로 통일해서 번역해준다.

```text
H2 JdbcSQLIntegrityConstraintViolationException
  → 스프링 DuplicateKeyException (DataAccessException 의 하위)
서비스는 DuplicateKeyException 만 알면 된다. DB가 바뀌어도 그대로다
```

## 4. JdbcTemplate으로 반복 제거

ch02의 MemberRepositoryV0과 비교한다.

```text
JdbcTemplate 을 만든다
  - new JdbcTemplate(dataSource)
저장
  - jdbcTemplate.update(sql, 파라미터...)
조회
  - jdbcTemplate.query(sql, rowMapper, 파라미터...)
  - RowMapper 가 ResultSet 을 객체로 매핑한다
```

사라진 것: Connection 획득, try/catch/finally 자원 정리, throws SQLException.
남은 것: SQL과 파라미터 바인딩, RowMapper.

## 5. 확인 방법

```bash
./gradlew test --tests "study.ch05.*"
```
