# Ch10. N+1 문제와 해결

## 1. N+1이 언제 발생하는가

```text
@ManyToOne(fetch = FetchType.LAZY) 로 설정한다
findAll 로 회원 전체를 조회한다          → 쿼리 1번
루프에서 member.getTeam() 을 호출한다    → 회원마다 팀 조회 쿼리 1번씩
회원이 100명이면 쿼리가 총 1+100번 나간다
```

JPQL은 SQL로 번역될 때 조인을 넣어주지 않는다. select from Member10 만 실행하고
팀은 LAZY 프록시로 둔다. 프록시를 건드리는 순간 쿼리가 하나씩 더 나간다.

EAGER여도 안심하면 안 된다. JPQL은 N+1을 여전히 유발한다(조인이 자동으로 안 붙는다).

## 2. 1+N을 쿼리로 확인하는 방법

```text
hibernate.generate_statistics=true 로 설정한다
SessionFactory.getStatistics().getPrepareStatementCount() 로 센다
1+N이면 준비된 문 개수가 1+N 이다
```

## 3. 해법 1: 페치 조인(JOIN FETCH)

```text
select m from Member10 m join fetch m.team

조인 대상 엔티티를 SELECT 절에 함께 가져온다
쿼리 1번으로 회원과 팀이 모두 로딩된다
이후 getTeam() 은 프록시 초기화 없이 즉시 값을 꺼낸다
```

## 4. 해법 2: @EntityGraph

```text
EntityGraph<Member10> graph = em.createEntityGraph(Member10.class)
graph.addAttributeNodes("team")
em.createQuery("select m from Member10 m")
  .setHint("javax.persistence.fetchgraph", graph)

JPQL 을 고치지 않고 힌트로 페치 전략을 바꾼다
스프링 데이터 JPA 에서는 메서드에 @EntityGraph 를 붙인다
```

## 5. Batch Size로 IN 쿼리 줄이기

페치 조인이 어려운 상황(페이징 등)에서는 로딩을 모아서 실행한다.

```text
hibernate.default_batch_fetch_size=100

프록시 초기화 쿼리가 where id in (?, ?, ...) 100개까지 모아서 나간다
1+N → 1 + ceil(N/100) 으로 줄어든다
```

## 6. 확인 방법

```bash
./gradlew test --tests "study.ch10.*"
```
