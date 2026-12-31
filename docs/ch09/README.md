# Ch9. 연관관계 매핑

## 1. 단방향 @ManyToOne, @JoinColumn

회원(N)과 팀(1). FK는 항상 다(N) 쪽 테이블에 있다.

```text
@ManyToOne
private Team9 team;

매핑 결과
  - member 테이블에 team_id(FK) 컬럼이 생긴다
  - @ManyToOne 의 기본 fetch 타입은 EAGER 다
```

## 2. 양방향 연관관계와 연관관계의 주인

팀에서도 회원 목록을 보고 싶으면 리스트를 추가한다.

```text
@OneToMany(mappedBy = "team")
private List<Member9> members = new ArrayList<>();
```

두 객체 중 FK를 관리하는 쪽이 연관관계의 주인이다.

```text
주인:   Member9.team. FK 를 읽고 쓴다. DB 를 변경한다
거울:   Team9.members. mappedBy 로 주인을 가리킨다. 읽기 전용이다
```

## 3. 양방향 매핑 규칙: mappedBy, 순수 객체 상태의 동기화

함정이 하나 있다. 주인만 세팅하면 DB의 FK는 저장되지만
메모리의 순수 객체 상태는 동기화되지 않는다.

```text
member.setTeam(team) 만 호출하면
  - DB: FK 저장된다
  - 메모리: team.getMembers() 는 여전히 비어 있다
같은 트랜잭션에서 team.getMembers() 를 탐색하면 잘못된 결과를 본다
```

해법: 양쪽을 한 번에 세팅하는 연관관계 편의 메서드를 쓴다.

## 4. 연관관계 편의 메서드

```text
changeTeam(Team9 team) 을 만든다
  - this.team = team            주인 쪽 세팅
  - team.getMembers().add(this) 반대편도 함께 세팅
연관관계 설정은 이 메서드 한 군데로 모은다
```

## 5. 이 챕터의 한계

팀의 회원 목록을 조회할 때 어떤 일이 벌어지는지 봐야 한다.
회원 100명을 조회하고 각각 getTeam()을 부르면 쿼리가 폭발한다. → ch10 N+1

## 6. 확인 방법

```bash
./gradlew test --tests "study.ch09.*"
```
