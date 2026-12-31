# Ch1. JDBC 이론과 환경 준비

## 1. JDBC가 왜 필요한가

데이터베이스마다 접속 방법, SQL 전달 방식, 결과 응답 방식이 다르다.
MySQL에 맞춰 개발하면 Oracle로 바꿀 때 서버 코드를 대부분 다시 작성해야 한다.

이 문제를 해결하기 위해 JDBC(Java Database Connectivity) 표준이 나왔다.
JDBC는 다음 세 가지를 표준 인터페이스로 정의한다.

- `java.sql.Connection`: 연결
- `java.sql.PreparedStatement`: SQL 전달
- `java.sql.ResultSet`: 결과 응답

개발자는 JDBC 인터페이스에만 의존한다. DB를 바꾸면 드라이버 라이브러리만 바꾼다.

## 2. JDBC 드라이버란 무엇인가

JDBC 인터페이스의 구현체다. 각 DB 벤더가 자기 DB에 맞게 구현해서 제공한다.

```
애플리케이션 → JDBC 표준 인터페이스 → JDBC 드라이버 구현체 → 실제 DB
```

H2 드라이버는 `com.h2.jdbc` 패키지 아래에 Connection, PreparedStatement의 구현체를 담고 있다.

## 3. H2 데이터베이스 설치, 실행, 웹 콘솔

- 설치: `brew install h2` 또는 https://h2database.com 에서 내려받는다.
- 실행: `java -cp h2*.jar org.h2.tools.Server`
- 웹 콘솔: 브라우저에서 `http://localhost:8082` 접속, JDBC URL에 `jdbc:h2:mem:test` 입력

이 프로젝트는 in-memory 모드(`jdbc:h2:mem:...`)를 쓴다. 서버 실행 없이 테스트 안에서 바로 DB가 뜬다.

## 4. Gradle 프로젝트 세팅

`build.gradle` 핵심 부분이다.

```gradle
java {
    toolchain {
        languageVersion = JavaLanguageVersion.of(17)  // 로컬 JDK 17
    }
}

dependencies {
    // JDBC 드라이버 (H2)
    runtimeOnly 'com.h2database:h2:2.2.224'

    // JUnit 6
    testImplementation platform('org.junit:junit-bom:6.0.1')
    testImplementation 'org.junit.jupiter:junit-jupiter'
}
```

## 5. 연결 확인 수도코드

드라이버가 클래스패스에 있으면 DriverManager가 자동으로 찾는다.

```text
Connection connection 을 얻는다
  - DriverManager.getConnection("jdbc:h2:mem:ch1", "sa", "")
연결이 null이 아니면 성공이다
연결을 닫는다
```

## 6. 확인 방법

`study.ch01.ConnectionCheckTest` 를 실행한다.

```bash
./gradlew test --tests "study.ch01.*"
```
