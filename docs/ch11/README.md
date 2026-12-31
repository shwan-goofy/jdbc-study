# Ch11. JPA 마무리

## 1. @OneToMany, @OneToOne, 다대다의 문제점

```text
@OneToMany(일대다 단방향)
  - FK가 member 테이블에 있는데 매핑은 team 에만 있다
  - team 을 저장해도 member UPDATE 쿼리가 추가로 나간다. 실무에서 쓰지 않는다
@OneToOne
  - 주인이 아닌 쪽은 지연 로딩해도 즉시 로딩으로 동작한다(프록시 한계)
다대다(@ManyToMany)
  - 연결 테이블에 추가 컬럼을 못 넣는다
  - 연결 엔티티(예: MemberProduct)를 만들어 일대다+다대일로 풀어야 한다
```

## 2. 값 타입, 임베디드 타입

```text
값 타입: int, String 처럼 정의자가 정의해서 인스턴스를 공유하지 않는 타입
임베디드 타입: @Embeddable 로 여러 기본 값을 하나의 의미 있는 묶음으로 표현한다
  - @Embedded 로 사용한다
  - 테이블에는 컬럼으로 풀려서 저장된다(city, street)
  - equals/hashCode 를 오버라이드해 동등성 비교를 제공한다
값 타입은 불변으로 설계하고 절대 공유하지 않는다
```

## 3. 즉시 로딩(EAGER)이 위험한 이유 → 실무는 LAZY

```text
@ManyToOne 의 fetch 기본값은 EAGER 이다
JPQL 로 회원만 조회해도 회원마다 팀 로딩 쿼리가 즉시 따라 나간다
예상 못한 시점에 조인이 발생해 성능이 예측 불가능해진다
결론: 모든 연관관계에 fetch = FetchType.LAZY 를 명시한다
필요할 때만 페치 조인이나 @EntityGraph 로 함께 조회한다(ch10)
```

## 4. JPA 사용 시 주의점 정리

- 엔티티에는 기본 생성자가 필요하다
- 데이터 변경은 반드시 트랜잭션 안에서 한다
- EntityManager는 스레드 간 공유하지 않는다
- 즉시 로딩을 쓰지 않는다(LAZY + 페치 조인)
- 양방향 연관관계는 연관관계 편의 메서드로 한 번에 세팅한다(ch09)
- N+1을 항상 의심한다. 통계로 쿼리 수를 확인한다(ch10)
- 다대다는 연결 엔티티로 푼다
- 값 타입은 불변으로 만든다

## 5. 확인 방법

```bash
./gradlew test --tests "study.ch11.*"
```
