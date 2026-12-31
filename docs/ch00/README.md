# Ch00. HTTP부터 공공 API 호출까지

서울시 대기환경 API를 `curl`로 확인하고, 같은 요청을 Java로 옮깁니다. 응답에서 초미세먼지 값을 읽어 **조회한 지역 중** 가장 높은 곳을 출력합니다. 중간에 요청이 실패하면 어느 단계에서 멈췄고 다시 보내도 되는지 판단합니다.

**준비:** `curl`, JDK 17(`java`, `jshell`), 인터넷. 서울시 공개 키 `sample`을 쓰므로 발급은 필요 없습니다. 셸 명령은 macOS·Linux 기준이고, Gradle 명령은 프로젝트 루트에서 실행합니다.

**수업 순서(80분):** HTTP 10분 → `curl` 15분 → `HttpClient` 10분 → timeout·재시도 15분 → JSON 변환 10분 → JUnit 10분 → 계층 설계 10분.

**처음 던질 질문:** “서울시 API를 다른 API나 DB로 바꿔도 초미세먼지 최고값을 구하는 규칙은 그대로일까요?” 답은 코드를 실행해 본 뒤 마지막 절에서 확인합니다.

## 1. HTTP: 요청과 응답의 약속

HTTP는 클라이언트와 서버가 **무엇을 요청했고 어떤 응답을 받았는지** 표현하는 규칙입니다. 서울시 API는 그 위에 주소, 조회 범위, 결과 코드, 데이터 필드를 정합니다. 같은 API를 브라우저, `curl`, Java에서 호출할 수 있는 이유입니다.

| 메시지 | 구성 | 이번 실습 |
|---|---|---|
| 요청 | 메서드, 주소, 헤더, 필요하면 본문 | `GET`으로 조회. 시작·끝 번호는 URL 경로에 넣고 본문은 보내지 않음 |
| 응답 | 상태 코드, 헤더, 필요하면 본문 | HTTP `200`과 `Content-Type`을 확인한 뒤 JSON 또는 XML 본문을 읽음 |

- **메서드:** `GET`은 조회입니다. `POST`는 서버에 처리를 요청합니다. 주문처럼 서버 상태를 바꾸는 `POST`는 같은 요청을 다시 보내기 전에 중복 실행 위험을 확인해야 합니다.
- **헤더:** 요청의 `Accept`는 원하는 응답 형식이고, 응답의 `Content-Type`은 서버가 보낸 본문의 형식입니다. 원하는 형식과 받은 형식이 같다고 가정하지 않습니다.
- **상태 코드:** `2xx`는 HTTP 성공, `3xx`는 리다이렉트 등 추가 처리, `4xx`는 요청 관련 오류, `5xx`는 서버가 처리하지 못한 경우입니다. HTTP 응답을 아예 받지 못했다면 상태 코드는 없습니다. `200`이어도 서비스 자체의 결과 코드는 오류일 수 있습니다.

## 2. 문서를 읽고 `curl`에서 한 번에 한 값만 바꾸기

[서울시 공식 API 문서](https://data.seoul.go.kr/dataList/openApiView.do?infId=OA-1200&srvType=A)에서 `서버/키/응답형식/서비스/시작번호/끝번호/` 순서를 확인합니다. 조회 범위는 `?key=value`가 아니라 URL 경로에 들어갑니다. 이 명령은 `-X GET`을 쓰지 않아도 `GET`을 보냅니다.

```bash
base='http://openapi.seoul.go.kr:8088/sample/json/ListAirQualityByDistrictService'
curl -sS -i --max-time 10 "$base/1/5/"
curl -sS -i --max-time 10 "$base/1/3/"
curl -sS -i --max-time 10 "$base/1/6/"
```

| 주소 끝 | HTTP 상태 · 응답 형식 | 본문에서 확인할 것 |
|---|---|---|
| `/1/5/` | `200` · JSON | `RESULT.CODE`는 `INFO-000`, `row`는 5건 |
| `/1/3/` | `200` · JSON | `RESULT.CODE`는 `INFO-000`, `row`는 3건 |
| `/1/6/` | `200` · XML | `<CODE>ERROR-335</CODE>`: 공개 키는 인덱스 1~5만 허용 |

`list_total_count`는 전체 건수이고, 이번에 받은 건수는 `row`의 길이입니다. `row`에서 측정소 이름 `MSRSTN_NM`과 초미세먼지 농도 `FPM`(µg/m³)을 찾습니다. URL에 `json`이 들어 있어도 실패 응답은 XML입니다. 실제 응답의 `Content-Type`을 먼저 봅니다.

### 시연: 요청 헤더와 응답 헤더, 셸 종료 코드 읽기

같은 셸에서 실행합니다. `-v`의 `>`는 보낸 요청, `<`는 받은 상태 줄과 헤더입니다. 두 번째 명령은 XML 오류 본문과 HTTP 상태를 출력하고, 마지막 줄에서 `curl`의 종료 코드가 `0`인지 확인합니다.

```bash
curl -sS -v -o /dev/null --connect-timeout 3 --max-time 10 "$base/1/5/"
curl -sS -f --max-time 10 -w '\nHTTP %{http_code} | %{content_type}\n' "$base/1/6/"
printf 'curl 종료 코드: %s\n' "$?"
```

| 옵션 | 뜻 |
|---|---|
| `-i` | 응답 상태 줄·헤더·본문을 함께 표시. 대문자 `-I`는 `HEAD` 요청이라 이 실험과 다름 |
| `-sS` (`--silent --show-error`) | 진행 표시는 숨기고 `curl` 오류 메시지는 표시 |
| `-v` (`--verbose`) | 연결 정보와 요청·응답 헤더를 표준 오류에 표시. 실제 인증 키가 든 출력은 공유하지 않음 |
| `-o /dev/null` | 본문 제거. 본문을 저장하려면 `/dev/null` 대신 파일명 사용 |
| `-w` (`--write-out`) | 전송 뒤 HTTP 상태·응답 형식 등을 지정한 포맷으로 표시 |
| `--connect-timeout 3` / `--max-time 10` | connection timeout 3초 / 한 번의 전송 전체 최대 10초 |
| `-f` (`--fail`) | HTTP 4xx·5xx를 보통 실패로 처리. HTTP 200의 본문 오류는 감지하지 않음 |

## 3. Java `HttpClient`로 같은 요청 재현하기

`HttpClient`는 JDK의 범용 HTTP 클라이언트입니다. 서울시의 경로 규칙과 결과 코드는 모릅니다. 먼저 JSON 라이브러리 없이 `curl`과 같은 상태·헤더·본문을 받을 수 있는지 확인합니다.

| 객체 | 담당 | 예제에서 쓸 메서드 |
|---|---|---|
| `HttpClient` | 연결 관리·공통 설정·요청 전송 | `connectTimeout()`, `send()` |
| `HttpRequest` | 요청 한 건의 주소·메서드·헤더 | `newBuilder(URI)`, `timeout()`, `GET()` |
| `BodyHandler` | 본문을 받을 방식 결정 | `BodyHandlers.ofString()` |
| `HttpResponse<String>` | 받은 상태·헤더·본문 제공 | `statusCode()`, `headers()`, `body()` |

JDK 17의 `jshell`에 붙여 넣습니다. 농도나 시각이 아니라 상태, 형식, 본문 구조를 `curl`과 비교합니다.

```java
import java.net.URI;
import java.net.http.*;
import java.time.Duration;
var uri = URI.create("http://openapi.seoul.go.kr:8088/sample/json/ListAirQualityByDistrictService/1/5/");
var client = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(10)).build();
var request = HttpRequest.newBuilder(uri).timeout(Duration.ofSeconds(10)).GET().build();
var response = client.send(request, HttpResponse.BodyHandlers.ofString());
System.out.println(response.statusCode());
System.out.println(response.headers().firstValue("Content-Type"));
System.out.println(response.body());
```

`send()`는 호출한 스레드가 응답을 기다리는 동기 방식입니다. `sendAsync()`는 나중에 결과를 받을 `CompletableFuture`를 바로 돌려줍니다. 응답 한 건을 순서대로 보는 이번 실습은 `send()`로 충분합니다. 실제 코드에서는 요청마다 새 클라이언트를 만들지 않고 같은 설정의 `HttpClient`를 재사용합니다. `ofString()`은 JSON과 XML을 모두 문자열로 받을 뿐, 상태 코드나 본문을 판정하지 않습니다.

## 4. 어디서 기다리는가: connection timeout, request timeout, read timeout

**Timeout은 기다리기를 멈춘 시점이지, 원인을 알려 주는 진단 결과가 아닙니다.** 새 연결을 맺는 중인지, 응답 헤더를 기다리는 중인지, 응답 데이터를 읽는 중인지부터 나눕니다.

```mermaid
sequenceDiagram
    participant C as 클라이언트
    participant S as 서버
    C->>S: 새 연결 수립
    C->>S: GET 요청
    S-->>C: 응답 상태와 헤더
    S-->>C: 본문 데이터
```

| 제한 | 언제 문제가 되나 | JDK 17에서 보는 방법 |
|---|---|---|
| **connection timeout** | 새 연결을 제한 시간 안에 맺지 못함 | `HttpClient.Builder.connectTimeout()` → `HttpConnectTimeoutException`. 기존 연결을 재사용하면 적용되지 않음 |
| **request timeout** | 요청을 시작한 뒤 제한 시간 안에 응답 헤더를 받지 못함 | JDK 17 `HttpRequest.Builder.timeout()` → `HttpTimeoutException`. 연결 시간도 포함하며, `HttpConnectTimeoutException`은 이 예외의 하위 타입 |
| **read timeout** | 읽기 중 반환할 데이터가 제한 시간 동안 들어오지 않음 | 예: `URLConnection.setReadTimeout()` → `SocketTimeoutException`. 응답 헤더나 본문을 읽을 때 모두 발생할 수 있음 |

**구분할 점:** 연결이 즉시 거절되는 `ConnectException`은 connection timeout이 아닙니다. HTTP `504`는 클라이언트가 던진 예외가 아니라 게이트웨이가 보낸 **HTTP 응답**입니다. JDK 17 `HttpClient`의 request timeout은 응답 헤더까지만 적용됩니다. 본문 완료까지 제한하는 `curl --max-time`과 다르며, `HttpClient`에는 별도의 read timeout 옵션이 없습니다. connection timeout과 request timeout을 각각 10초로 설정해도 순서대로 10초씩 기다리는 것이 아닙니다.

### read timeout은 패킷 단위가 아니다

여기서 ‘다음 데이터’는 Java의 `read()`가 돌려줄 **바이트**입니다. TCP는 패킷 경계가 아니라 순서대로 이어진 바이트 스트림을 제공합니다. 아래 실습에서 `O`를 읽고 `K`를 기다린다고 해서 두 글자가 별도 패킷에 담겼다는 뜻은 아닙니다. 첫 바이트를 읽었더라도 다음 읽기에서 500ms 동안 받을 데이터가 없으면 read timeout이 납니다. 반대로 읽을 데이터가 계속 제때 도착하면 본문 전체를 받는 데 500ms보다 오래 걸려도 됩니다.

### 시연: 로컬 서버에서 헤더 지연과 본문 지연 비교

`jshell`에서 임시 로컬 서버를 열고 지연 위치만 바꿉니다. 첫 번째는 응답 헤더를 늦게 보내 request timeout(300ms)을 재현합니다. 두 번째는 `200 OK`와 `O`를 먼저 보내고 `K`를 늦게 보내 read timeout(500ms)을 재현합니다.

```java
import com.sun.net.httpserver.HttpServer;
import java.net.*;
import java.net.http.*;
import java.time.Duration;
import java.util.concurrent.Executors;
var server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
var workers = Executors.newFixedThreadPool(2);
server.setExecutor(workers);
server.createContext("/slow-headers", exchange -> {
    try (exchange) {
        Thread.sleep(1500);
        exchange.sendResponseHeaders(204, -1);
    } catch (InterruptedException e) {
        Thread.currentThread().interrupt();
    }
});
server.createContext("/slow-body", exchange -> {
    try (exchange) {
        exchange.sendResponseHeaders(200, 2);
        exchange.getResponseBody().write('O');
        exchange.getResponseBody().flush();
        Thread.sleep(1500);
        exchange.getResponseBody().write('K');
    } catch (InterruptedException e) {
        Thread.currentThread().interrupt();
    }
});
server.start();
var local = "http://127.0.0.1:" + server.getAddress().getPort();
try {
    var slow = HttpRequest.newBuilder(URI.create(local + "/slow-headers"))
            .timeout(Duration.ofMillis(300)).GET().build();
    try {
        HttpClient.newHttpClient().send(slow, HttpResponse.BodyHandlers.ofString());
        throw new AssertionError("request timeout이 발생해야 합니다");
    } catch (HttpConnectTimeoutException e) {
        throw new AssertionError("연결이 아니라 응답 헤더에서 지연돼야 합니다", e);
    } catch (HttpTimeoutException e) {
        System.out.println("헤더 대기: " + e.getClass().getSimpleName());
    }
    var connection = (HttpURLConnection) URI.create(local + "/slow-body").toURL().openConnection();
    connection.setConnectTimeout(1000);
    connection.setReadTimeout(500);
    try {
        System.out.println("받은 HTTP 상태: " + connection.getResponseCode());
        try (var body = connection.getInputStream()) {
            System.out.println("첫 바이트: " + (char) body.read());
            try {
                body.read();
                throw new AssertionError("본문을 읽다가 read timeout이 발생해야 합니다");
            } catch (SocketTimeoutException e) {
                System.out.println("본문 읽기: " + e.getClass().getSimpleName());
            }
        }
    } finally {
        connection.disconnect();
    }
} finally {
    server.stop(0);
    workers.shutdownNow();
}
```

### 어디부터 확인할까: 서버, 중간 경로, 클라이언트

**서버가 요청을 받았고 응답 헤더를 늦게 보냈다면 서버부터 봅니다.** 요청이 처리 대기열에 있었는지, DB나 외부 API를 기다렸는지 확인합니다. 하지만 request timeout 예외만으로는 서버가 요청을 받았는지 알 수 없습니다. read timeout도 마찬가지입니다. `200 OK`를 받았어도 본문 전송이 어디서 늦어졌는지는 따로 확인해야 합니다.

| 확인한 사실 | 먼저 볼 곳 |
|---|---|
| 서버가 요청을 받았지만 헤더 또는 본문 전송이 늦음 | 서버 처리 시간, DB·외부 API 대기 시간 |
| 서버는 제때 보냈는데 클라이언트가 늦게 받음 | 프록시가 데이터를 모아 두는지, 네트워크에서 유실과 재전송이 있었는지 |
| 같은 요청이 특정 클라이언트 호스트에서만 실패함 | 그 호스트의 timeout 설정과 네트워크 상태. 같은 설정으로 다른 호스트의 결과와 비교 |

가능하면 같은 요청의 **서버 수신·전송 시각**과 **클라이언트의 응답 수신·timeout 시각**을 비교합니다. 위 실습에서는 서버 코드가 직접 지연을 만들기 때문에 원인을 알고 시작하지만, 실제 서비스에서는 예외 이름만 보고 서버 문제라고 단정하지 않습니다.

### 다음 판단: 이 요청을 다시 보내도 되는가?

**재시도(Retry)**는 실패 후 요청을 다시 보내는 일입니다. Timeout이 났다고 해서 서버가 처리하지 않았다는 뜻은 아닙니다. **멱등성**은 같은 요청을 여러 번 보내도 서버에 의도한 효과가 한 번 보냈을 때와 같다는 뜻입니다. 응답 본문까지 같다는 뜻은 아닙니다. 같은 `GET`을 다시 해도 실시간 농도는 바뀔 수 있습니다.

| 상황 | 판단 |
|---|---|
| `GET` 중 일시적인 timeout, `502`·`503`·`504` | 다시 보내도 되는 조회이고 남은 시간이 있으면 제한적으로 재시도 |
| `429` 또는 `Retry-After`가 있는 `503` | 즉시 다시 보내지 않음. 서버가 준 대기 시간이 전체 예산을 넘으면 종료 |
| 잘못된 인증 키, XML `ERROR-335`, 필드 매핑 실패 | 같은 요청을 재시도하지 않음. 키·조회 범위·응답 계약부터 확인 |
| 주문 `POST`에서 request timeout 발생 | 주문이 이미 처리됐을 수 있음. 자동 재시도보다 주문 상태 확인이 먼저. 서버가 중복 방지 키를 지원하면 그 계약을 따름 |

설계 순서는 **다시 보낼 조건 → 시도 횟수 → 시도당 제한 → 전체 제한**입니다. 예를 들어 전체 3초 안에 조회해야 한다면 1회당 최대 1초, 최초 포함 최대 2회로 정합니다. 재시도 전 간격을 두고 여러 요청이 한꺼번에 몰리지 않도록 작은 무작위 지연을 더합니다. 대기나 다음 시도가 남은 시간 안에 들어오지 않으면 멈춥니다. Ch00의 Java 예제에는 **애플리케이션 재시도 정책을 추가하지 않습니다.** 먼저 실패 원인을 보이게 두고, 이 절의 판단을 별도로 연습합니다.

## 5. 확인한 응답을 Java 객체로 바꾸기

[SeoulAirQualityClient.java](../../src/main/java/study/ch00/publicapi/SeoulAirQualityClient.java)는 `getAirQuality()`에서 통신하고 `decode()`에서 응답을 해석합니다. 이 순서로 작성하면 어느 단계가 실패했는지 바로 찾을 수 있습니다.

1. **HTTP 상태와 형식을 확인합니다.** `200`이 아니거나 `Content-Type`이 JSON이 아니면 본문을 JSON으로 읽지 않습니다.
2. **서비스 결과를 확인합니다.** Jackson의 `ObjectMapper.readTree()`로 `JsonNode`를 만들고, 서비스 이름 아래 `RESULT.CODE`가 `INFO-000`인지 확인합니다.
3. **필요한 필드만 옮깁니다.** `row`에서 이름과 `FPM`을 꺼냅니다. `"56"`은 JSON 문자열이고 `56`은 숫자입니다. `FPM`을 `int`로 변환한 뒤 [AirQualityDemo.java](../../src/main/java/study/ch00/publicapi/AirQualityDemo.java)에서 가장 큰 값을 찾습니다. 문자열 순서로는 `"9"`가 `"100"`보다 크게 정렬됩니다.

### ObjectMapper, 직렬화·역직렬화, Gson

**직렬화**는 Java 객체를 저장하거나 보낼 수 있는 형식으로 바꾸는 일입니다. **역직렬화**는 그 형식의 데이터를 Java 값으로 읽는 일입니다. `HttpClient`는 본문을 `String`으로 받아 오고, **`ObjectMapper`**는 그 문자열을 JSON 트리나 지정한 Java 타입으로 읽고 JSON으로 다시 씁니다. 통신과 변환은 서로 다른 일입니다.

| 할 일 | Jackson `ObjectMapper` | Gson `Gson` |
|---|---|---|
| JSON → Java 객체 | `readValue(json, JacksonRow.class)` | `fromJson(json, GsonRow.class)` |
| Java 객체 → JSON | `writeValueAsString(row)` | `toJson(row)` |
| JSON 키와 Java 이름 연결 | `@JsonProperty("MSRSTN_NM")` | `@SerializedName("MSRSTN_NM")` |

[JsonMappingTest.java](../../src/test/java/study/ch00/publicapi/JsonMappingTest.java)는 서울시 응답의 행 하나를 떼어 `readTree()`와 `readValue()`를 비교합니다. 전자는 키와 타입을 직접 살피기 좋고, 후자는 정해진 `record`로 한 번에 읽습니다. 테스트에서는 두 라이브러리가 서로 만든 JSON을 읽고, 필드 순서가 아닌 키·값·타입을 비교합니다. 테스트용 `record`에 없는 `CAI_GRD`가 오면 기본 설정의 Jackson은 실패하고 Gson은 무시합니다. Jackson도 해당 읽기에 한해 `FAIL_ON_UNKNOWN_PROPERTIES`를 끌 수 있습니다. Gson은 비교 테스트에만 쓰고 실제 클라이언트는 Jackson만 씁니다.

## 6. JUnit으로 검증하고 학생이 바꿔 보기

```bash
./gradlew runCh00
./gradlew test --tests 'study.ch00.publicapi.JsonMappingTest'
./gradlew test --tests 'study.ch00.*'
SEOUL_API_LIVE=1 ./gradlew test --tests 'study.ch00.*'
```

- [단위 테스트](../../src/test/java/study/ch00/publicapi/SeoulAirQualityClientTest.java): 네트워크 없이 숫자 비교, XML 오류, JSON 결과 코드 오류를 재현합니다.
- [실제 API 연동 테스트](../../src/test/java/study/ch00/publicapi/SeoulAirQualityLiveTest.java): `SEOUL_API_LIVE=1`일 때만 서울시 서버에 5건·3건·6건 요청을 보냅니다. 바뀌는 농도나 측정소 순서는 테스트에 고정하지 않습니다.
- **학생 과제:** `curl`로 3건이 오는 것을 확인한 뒤 `AirQualityDemo`의 `getAirQuality(5)`를 `getAirQuality(3)`으로 바꿔 봅니다. 6건 요청이 재시도 대상이 아닌 이유도 설명합니다.

**SDK(Software Development Kit)**는 특정 서비스나 플랫폼을 쓰기 위한 개발 도구 모음입니다. `getAirQuality(5)`는 주소 조합과 응답 해석을 감싼 실습용 클라이언트이지 공식 SDK는 아닙니다. 이 함수를 써도 조회 범위, 실패의 의미, 재시도 조건은 호출하는 사람이 알아야 합니다.

## 7. 계층 설계: 최고값 규칙은 HTTP를 몰라도 된다

계층은 **무엇이 바뀌는 이유가 다른지** 보고 나눕니다. 수업 초반에는 질문만 던지고, 이 설명은 실습 뒤에 합니다. 실제로 URL과 오류 형식을 바꿔 본 다음이라 어떤 코드가 함께 바뀌어야 하는지 판단할 수 있습니다.

| 계층 | 맡는 일 | 이 실습에서 찾을 곳 |
|---|---|---|
| 표현 | 사용자에게 결과 출력 | `AirQualityDemo.main()`의 `printf` |
| 애플리케이션 | 조회 → 최고값 계산 → 결과 전달 순서 조율 | `AirQualityDemo.main()`의 호출 흐름 |
| 도메인 | 측정값을 숫자로 비교해 가장 높은 측정 결과 선택 | `AirQualityDemo.highestFineDust()` |
| 인프라 | 서울시 주소 조합, HTTP 요청, timeout 설정, 응답 검증 및 값 변환 | `SeoulAirQualityClient.getAirQuality()`와 `decode()` |

HTTP 상태·`ERROR-335`·`MSRSTN_NM`은 서울시 API와 통신할 때 필요한 정보입니다. 반면 **측정소와 농도, 농도 비교 규칙**은 데이터를 어디서 얻었는지와 관계없습니다. 서울시 API를 JDBC 조회로 바꾸면 인프라 코드가 바뀝니다. `int` 농도를 비교하는 규칙은 그대로입니다. 반대로 요구가 ‘최고값’에서 ‘기준치 초과 목록’으로 바뀌면 도메인 규칙이 바뀝니다.

지금은 책임을 구분해 볼 수 있도록 한 패키지에 두었습니다. `main()`에는 출력과 흐름 조율이 함께 있고, `Reading`도 아직 API 클라이언트 안에 있습니다. 데이터 출처를 두 번째로 추가해야 한다면, 그때 `Reading`과 비교 규칙을 HTTP와 무관한 타입으로 꺼냅니다. 애플리케이션은 ‘측정값 조회’ 인터페이스에만 의존하고, HTTP 구현과 JDBC 구현이 각각 이를 구현하게 합니다. 도메인에는 HTTP 상태·Jackson 애너테이션·SQL이 들어가지 않습니다. 이 작은 실습에서는 패키지나 인터페이스를 미리 늘리지 않습니다.

**마무리 질문:** “API 대신 DB에서 읽도록 바꾸면 무엇을 수정하고, 어떤 테스트는 그대로 둘 수 있나요?” HTTP 연동 테스트와 JDBC 연동 테스트는 달라져도, 측정값 `9`와 `100`을 주면 `100`을 골라야 한다는 규칙은 같습니다. [Ch02 JDBC 실습](../ch02/README.md)에서 외부 응답의 `row` 대신 DB의 `ResultSet`을 Java 객체로 바꾸는 흐름과 비교해 봅니다.

**참고:** [HTTP 의미와 멱등성](https://www.rfc-editor.org/rfc/rfc9110.html#section-9.2.2) · [curl 옵션](https://curl.se/docs/manpage.html#OPTIONS) · [JDK 17 HttpClient](https://docs.oracle.com/en/java/javase/17/docs/api/java.net.http/java/net/http/HttpClient.html) · [OpenJDK request timeout 적용 범위](https://bugs.openjdk.org/browse/JDK-8208693) · [URLConnection read timeout](https://docs.oracle.com/en/java/javase/17/docs/api/java.base/java/net/URLConnection.html#setReadTimeout(int)) · [Jackson Databind](https://github.com/FasterXML/jackson-databind) · [Gson 가이드](https://google.github.io/gson/UserGuide.html)
