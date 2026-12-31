# Ch2. JDBC로 직접 DB 다루기

## 1. Connection 획득: DriverManager

JDBC가 제공하는 인터페이스이다. 실제 동작은 H2 드라이버가 담당한다.

```text
DriverManager.getConnection(url, user, password) 로 Connection 을 얻는다
  - 클래스패스의 JDBC 드라이버를 자동으로 인식한다
```

## 2. 등록(C): PreparedStatement와 파라미터 바인딩

```text
SQL 을 준비한다
  - insert into member(member_id, money) values(?, ?)
prepareStatement(sql) 로 PreparedStatement 를 얻는다
파라미터를 바인딩한다
  - setString(1, memberId), setInt(2, money)
executeUpdate() 를 호출한다
  - 데이터 변경은 executeUpdate 를 쓴다
```

파라미터 바인딩을 쓰면 SQL Injection을 막는다. 문자열 연결로 SQL을 만들지 않는다.

## 3. 조회(R): ResultSet과 커서 이동

```text
executeQuery() 를 호출해 ResultSet 을 얻는다
rs.next() 로 커서를 다음 행으로 이동한다
  - 최초 커서는 데이터가 없는 곳을 가리킨다
  - 다음 행이 있으면 true 를 반환한다
rs.getString("member_id"), rs.getInt("money") 로 컬럼 값을 꺼낸다
```

## 4. ResultSet 매핑

컬럼 값을 Member 객체로 옮긴다.

```text
mapToMember(ResultSet rs) 를 만든다
  - memberId = rs.getString("member_id")
  - money = rs.getInt("money")
Member 객체를 만들어 반환한다
```

이 매핑 코드가 모든 조회마다 반복된다. JPA가 이걸 대신 해주는 것이다(ch07).

## 5. 리소스 정리: try-with-resources

Connection, PreparedStatement, ResultSet은 외부 자원이다. 닫지 않으면 커넥션이 고갈된다.
finally에서 닫는 코드는 반복되고 실수하기 쉽다. try-with-resources가 자동으로 닫아준다.

```text
try (Connection con = getConnection();
     PreparedStatement pstmt = con.prepareStatement(sql)) {
    pstmt.executeUpdate();
}
// 선언의 역순으로 자동으로 close 된다
```

## 6. 이 챕터의 한계

- Connection을 쿼리마다 새로 맺는다 → ch03 커넥션 풀
- SQLException이 모든 메서드에 노출된다 → ch05 예외 번역
- CRUD SQL이 계속 반복된다 → ch05 JdbcTemplate

## 7. 확인 방법

```bash
./gradlew test --tests "study.ch02.*"
```
