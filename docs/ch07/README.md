# Ch7. JPA 시작하기

## 1. persistence.xml 설정

위치는 클래스패스 루트의 META-INF/persistence.xml 이다.

```text
persistence-unit name="study" 로 정의한다
  - JDBC 드라이버, URL, 사용자명을 지정한다
  - hibernate.dialect: 어떤 DB 문법을 쓸지 알려준다(H2Dialect)
  - hibernate.hbm2ddl.auto=create: 실행 시 테이블을 새로 만든다(학습용)
  - 엔티티 클래스를 <class> 로 나열한다(Java SE 환경 필수)
```

## 2. EntityManagerFactory, EntityManager

```text
EntityManagerFactory 를 만든다
  - Persistence.createEntityManagerFactory("study")
  - 애플리케이션 전체에서 하나만 만들고 공유한다(비용이 크다)
EntityManager 를 만든다
  - emf.createEntityManager()
  - 요청마다 만들고 쓰고 버린다. 스레드 간 절대 공유하지 않는다
```

EntityManager 내부에 영속성 컨텍스트가 있다. ch08에서 자세히 다룬다.

## 3. 객체와 테이블 매핑

```text
@Entity: JPA 가 관리하는 객체다
@Table(name="member_ch7"): 매핑할 테이블을 지정한다
@Id: 기본 키다
@GeneratedValue(IDENTITY): DB 가 ID 를 자동 생성한다(H2 AUTO_INCREMENT)
@Column: 컬럼과 필드를 연결한다. nullable 등 속성을 준다
기본 생성자: JPA 가 리플렉션으로 객체를 만들므로 반드시 필요하다
```

## 4. CRUD

```text
저장
  - tx.begin() 으로 트랜잭션을 시작한다
  - em.persist(member)
  - tx.commit() 시점에 INSERT 가 실행된다
조회
  - em.find(Member7.class, id)  PK 로 하나 조회한다
수정
  - em.find() 로 꺼낸 뒤 setter 로 값을 바꾸고 commit 한다
  - UPDATE SQL 을 직접 날리지 않는다(변경 감지, ch08)
삭제
  - em.remove(member)
```

데이터 변경(insert, update, delete)은 반드시 트랜잭션 안에서 해야 한다. 조회는 밖에서도 된다.

## 5. JPQL

전체 조회처럼 조건이 복잡하면 JPQL을 쓴다.

```text
em.createQuery("select m from Member7 m", Member7.class)
  - 테이블이 아니라 엔티티 객체를 대상으로 하는 객체지향 SQL 이다
  - from 뒤는 테이블명이 아니라 @Entity 클래스 이름이다
  - 결과는 ResultSet 매핑 없이 바로 List<Member7> 다
```

ch02의 RowMapper 반복이 사라졌다.

## 6. 확인 방법

```bash
./gradlew test --tests "study.ch07.*"
```
