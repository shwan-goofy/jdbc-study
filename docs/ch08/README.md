# Ch8. 영속성 컨텍스트 (핵심)

## 1. 영속성 컨텍스트란

엔티티를 영구 저장하는 환경이다. EntityManager 하나당 하나씩 있다.

```text
비영속(new):    객체만 만든 상태. JPA 가 전혀 관리하지 않는다
영속(managed):  em.persist() 또는 em.find() 이후. 영속성 컨텍스트가 관리한다
준영속(detached): em.detach() 또는 컨텍스트 종료. 관리가 끊긴다
삭제(removed):  em.remove() 이후. 커밋 시 DELETE 된다
```

## 2. 1차 캐시와 스냅샷

영속성 컨텍스트 내부에 두 가지가 있다.

```text
1차 캐시: @Id → 엔티티 인스턴스 맵
스냅샷:   1차 캐시에 올라온 시점의 값을 복사해둔다(나중에 비교용)
```

## 3. em.persist(): 즉시 INSERT가 아닌 이유 — 쓰기 지연

```text
em.persist(member) 를 호출한다
  - 엔티티를 1차 캐시에 넣는다
  - 생성된 INSERT SQL 을 쓰기 지연 저장소에 모아둔다
tx.commit() 시점에
  1. flush: 쓰기 지연 저장소의 SQL 을 DB 에 동기화한다
  2. 커밋:   트랜잭션을 확정한다
```

SQL을 모아두면 같은 트랜잭션의 INSERT 여러 개를 배치로 보낼 수 있다.

## 4. em.find(): 1차 캐시부터 DB까지의 조회 흐름

```text
em.find(Member8.class, id)
  1. 1차 캐시에서 찾는다 → 있으면 DB 를 안 가고 그 인스턴스를 반환한다
  2. 없으면 DB SELECT 를 실행한다
  3. 결과를 1차 캐시에 올리고(스냅샷도 저장) 반환한다
```

같은 영속성 컨텍스트에서 두 번 find 하면 같은 인스턴스다(동일성 보장).
다른 EntityManager면 다른 인스턴스다. 스코프가 다르기 때문이다.

## 5. 변경 감지(Dirty Checking)

UPDATE SQL을 직접 쓰는 API는 JPA에 없다.

```text
tx.begin()
member = em.find(Member8.class, id)   1차 캐시에 엔티티 + 스냅샷이 있다
member.setAge(30)                     값만 바꾼다
tx.commit()
  - flush 시점에 1차 캐시의 엔티티와 스냅샷을 필드 단위로 비교한다
  - 달라진 게 있으면 UPDATE SQL 을 자동 생성해서 쓰기 지연 저장소에 넣는다
```

## 6. 플러시(flush)와 커밋 시점의 일

```text
flush = 영속성 컨텍스트의 변경 내용을 DB 에 동기화하는 것
  - 변경 감지 실행 → UPDATE SQL 생성
  - 쓰기 지연 저장소의 SQL 을 DB 로 보낸다
  - 단, 트랜잭션을 커밋하는 건 아니다
em.flush() 로 직접 호출할 수 있다
commit() 과 JPQL 쿼리 실행 전에 자동으로 호출된다
```

JPQL 실행 전에 자동 flush가 일어나는 이유: 모아둔 INSERT가 쿼리 결과에 반영돼야 하기 때문이다.

## 7. 확인 방법

```bash
./gradlew test --tests "study.ch08.*"
```
