# Ch6. SQL 중심 개발의 한계와 JPA 소개

## 1. CRUD 무한 반복

지금까지 ch02~ch05에서 해온 일이다.

```text
회원 조회용 SQL 을 작성한다
주문 조회용 SQL 을 작성한다
...객체마다 비슷한 CRUD SQL 을 계속 작성한다
```

## 2. 필드 하나 바뀔 때마다 SQL 수정 지옥

Member에 phone 필드를 추가하면 이 모든 걸 고친다.

```text
insert into member(member_id, money) → insert into member(member_id, money, phone)
select 문과 RowMapper → 컬럼 하나 추가
update 문 → set 절 수정
```

쿼리가 몇 백 개면 몇 백 곳을 손으로 고친다. 실수하면 런타임에야 발견된다.

## 3. 패러다임 불일치

객체는 참조로 연관되고, 테이블은 외래 키로 연관된다.

| 객체 지향 | 관계형 DB | 문제 |
|---|---|---|
| member.getTeam() | SELECT join 쿼리 직접 작성 | 그래프 탐색마다 SQL 추가 |
| 상속(부모-자식 타입) | 슈퍼타입-서브타입 테이블 + JOIN | 저장/조회마다 SQL 여러 개 |
| 같은 객체를 두 번 꺼내면 동일 참조 | 쿼리 두 번이면 다른 인스턴스 | == 비교가 깨진다 |

## 4. ORM이란 무엇인가

Object-Relational Mapping. 객체와 테이블의 차이를 중간에서 매워준다.

```text
객체 ↔ 관계형 DB 사이의 패러다임 불일치를 해소한다
매핑 정보를 보고 필요한 SQL 을 생성해서 실행한다
ResultSet → 객체 매핑도 대신 해준다
```

## 5. JPA와 Hibernate, Spring Data JPA의 관계

```text
JPA: 자바 진영 ORM 표준 인터페이스(javax.persistence)
Hibernate: JPA 의 구현체. 이 프로젝트가 쓰는 것
Spring Data JPA: 리포지토리 보일러플레이트를 더 줄여주는 스프링 모듈. 내부에 JPA 를 사용한다
```

```text
Spring Data JPA (선택. 편의 계층)
  ↓
JPA 표준 (인터페이스)
  ↓
Hibernate (구현)
  ↓
JDBC (ch01~ch05 에서 배운 것)
```

JDBC에서 시작해 JdbcTemplate까지 왔다. 이제 SQL 작성과 객체 매핑을 JPA에 맡긴다.

## 6. 확인 방법

이론 챕터다. 실습은 ch07부터 시작한다.
