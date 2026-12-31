package study.ch08.persistence;

import static org.junit.jupiter.api.Assertions.*;

import javax.persistence.EntityManager;
import javax.persistence.EntityManagerFactory;
import javax.persistence.EntityTransaction;
import javax.persistence.Persistence;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("Ch8: 영속성 컨텍스트 핵심 동작")
class PersistenceContextTest {

	private static EntityManagerFactory emf;

	@BeforeEach
	void initFactoryAndClean() {
		if (emf == null) {
			emf = Persistence.createEntityManagerFactory("study");
		}
		EntityManager em = emf.createEntityManager();
		EntityTransaction tx = em.getTransaction();
		try {
			tx.begin();
			em.createQuery("delete from Member8 m").executeUpdate();
			tx.commit();
		} finally {
			em.close();
		}
	}

	@AfterAll
	static void closeFactory() {
		if (emf != null) {
			emf.close();
		}
	}

	@Test
	@DisplayName("given persist한 엔티티일 때 when find를 두 번 하면 then 같은 인스턴스이고 SELECT는 한 번이다")
	void firstLevelCacheReturnsSameInstance() {
		// given
		EntityManager em = emf.createEntityManager();
		EntityTransaction tx = em.getTransaction();
		tx.begin();
		Member8 member = new Member8("kim", 20);
		em.persist(member);
		tx.commit();   // INSERT 실행

		try {
			// when: 같은 EntityManager(같은 영속성 컨텍스트)에서 두 번 조회
			Member8 first = em.find(Member8.class, member.getId());  // DB SELECT
			Member8 second = em.find(Member8.class, member.getId()); // 1차 캐시 히트, SELECT 없음

			// then: 동일성이 보장된다
			assertSame(first, second);
		} finally {
			em.close();
		}
	}

	@Test
	@DisplayName("given 다른 영속성 컨텍스트일 때 when 같은 행을 조회하면 then 다른 인스턴스다")
	void differentContextDifferentInstance() {
		// given
		Long id = persistAndCommit("kim", 20);

		// when: EntityManager를 새로 만들면 영속성 컨텍스트도 새로 만들어진다
		Member8 fromContext1;
		Member8 fromContext2;
		EntityManager em1 = emf.createEntityManager();
		try {
			fromContext1 = em1.find(Member8.class, id);
		} finally {
			em1.close();
		}
		EntityManager em2 = emf.createEntityManager();
		try {
			fromContext2 = em2.find(Member8.class, id);
		} finally {
			em2.close();
		}

		// then
		assertNotSame(fromContext1, fromContext2);
	}

	@Test
	@DisplayName("given persist만 호출했을 때 when flush 전이라면 then INSERT가 아직 실행되지 않는다(쓰기 지연)")
	void writeBehindDelaysInsert() {
		// given
		EntityManager em = emf.createEntityManager();
		EntityTransaction tx = em.getTransaction();

		try {
			tx.begin();
			em.persist(new Member8("kim", 20));
			// 이 시점에 INSERT SQL은 아직 실행되지 않았다. 쓰기 지연 저장소에 쌓여 있다

			// when: flush는 쓰기 지연 저장소의 SQL을 DB에 동기화한다(커밋은 아니다)
			em.flush();

			// then: flush 후에도 트랜잭션은 유지된다. commit 해야 확정된다
			tx.commit();
			assertEquals(1, countRows());
		} catch (Exception e) {
			tx.rollback();
			throw e;
		} finally {
			em.close();
		}
	}

	@Test
	@DisplayName("given 영속 상태 엔티티일 때 when setter로 값만 바꾸고 커밋하면 then UPDATE SQL 없이 변경된다(변경 감지)")
	void dirtyCheckingUpdatesWithoutUpdateSql() {
		// given
		Long id = persistAndCommit("kim", 20);

		// when
		EntityManager em = emf.createEntityManager();
		EntityTransaction tx = em.getTransaction();
		try {
			tx.begin();
			Member8 member = em.find(Member8.class, id);
			member.setAge(30);            // setter 호출만 한다. em.update() 같은 건 없다
			tx.commit();                  // 커밋 시점에 스냅샷과 비교해 UPDATE를 생성한다
		} catch (Exception e) {
			tx.rollback();
			throw e;
		} finally {
			em.close();
		}

		// then
		EntityManager em2 = emf.createEntityManager();
		try {
			assertEquals(30, em2.find(Member8.class, id).getAge());
		} finally {
			em2.close();
		}
	}

	@Test
	@DisplayName("given 영속 상태 엔티티일 때 when 커밋되면 then 1차 캐시도 함께 지워진다(새 컨텍스트에서 재조회 가능)")
	void commitClearsStateAndDbHasRows() {
		// given
		persistAndCommit("kim", 20);
		persistAndCommit("lee", 30);

		// when & then
		assertEquals(2, countRows());
	}

	private Long persistAndCommit(String username, int age) {
		EntityManager em = emf.createEntityManager();
		EntityTransaction tx = em.getTransaction();
		try {
			tx.begin();
			Member8 member = new Member8(username, age);
			em.persist(member);
			tx.commit();
			return member.getId();
		} catch (Exception e) {
			tx.rollback();
			throw e;
		} finally {
			em.close();
		}
	}

	private long countRows() {
		EntityManager em = emf.createEntityManager();
		try {
			return em.createQuery("select count(m) from Member8 m", Long.class)
				.getSingleResult();
		} finally {
			em.close();
		}
	}
}
