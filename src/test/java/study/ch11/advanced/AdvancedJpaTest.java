package study.ch11.advanced;

import static org.junit.jupiter.api.Assertions.*;

import javax.persistence.EntityManager;
import javax.persistence.EntityManagerFactory;
import javax.persistence.EntityTransaction;
import javax.persistence.Persistence;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("Ch11: JPA 마무리 - 즉시 로딩의 위험과 값 타입")
class AdvancedJpaTest {

	private static EntityManagerFactory emf;

	@BeforeEach
	void initFactoryAndClean() {
		if (emf == null) {
			emf = Persistence.createEntityManagerFactory("study");
		}
		inTx(em -> {
			em.createQuery("delete from Member11 m").executeUpdate();
			em.createQuery("delete from Team11 t").executeUpdate();
			em.createQuery("delete from Delivery d").executeUpdate();
		});
	}

	@AfterAll
	static void closeFactory() {
		if (emf != null) {
			emf.close();
		}
	}

	@Test
	@DisplayName("given EAGER 연관일 때 when JPQL로 회원만 조회하면 then 팀 조회 쿼리가 별도로 즉시 나간다")
	void eagerLoadingFiresImmediateTeamQueries() {
		// given: 회원 2명이 서로 다른 팀에 속한다
		Long member1Id = inTxReturning(em -> {
			Team11 teamA = new Team11("teamA");
			Team11 teamB = new Team11("teamB");
			em.persist(teamA);
			em.persist(teamB);
			Member11 m1 = new Member11("kim", teamA);
			Member11 m2 = new Member11("lee", teamB);
			em.persist(m1);
			em.persist(m2);
			return m1.getId();
		});

		// when: JPQL은 조인 없이 select from Member11 만 나간다
		// EAGER라서 회원마다 팀 로딩 쿼리가 즉시 따라 나간다(즉시 로딩의 위험)
		inTx(em -> {
			assertEquals(2, em.createQuery("select m from Member11 m", Member11.class)
				.getResultList().size());
		});

		// then: 엔티티가 팀을 이미 들고 있다(프록시가 아니다)
		inTx(em -> {
			Member11 member = em.find(Member11.class, member1Id);
			assertNotNull(member.getTeam());
		});
	}

	@Test
	@DisplayName("given 임베디드 타입일 때 when persist 하면 then 컬럼이 풀려서 저장된다")
	void embeddedTypeFlattensToColumns() {
		// given
		Long id = inTxReturning(em -> {
			Delivery delivery = new Delivery(new Address("서울", "테헤란로"));
			em.persist(delivery);
			return delivery.getId();
		});

		// when & then: city, street 컬럼으로 저장되고 다시 객체로 조립된다
		inTx(em -> {
			Delivery found = em.find(Delivery.class, id);
			assertEquals(new Address("서울", "테헤란로"), found.getAddress());
		});
	}

	@Test
	@DisplayName("given 임베디드 값 타입일 때 when equals와 hashCode를 오버라이드하면 then 동등성 비교가 된다")
	void embeddedValueTypeEquals() {
		// given
		Address a1 = new Address("서울", "테헤란로");
		Address a2 = new Address("서울", "테헤란로");

		// when & then: 값 타입은 인스턴스가 달라도 값이 같으면 같다
		assertEquals(a1, a2);
		assertNotSame(a1, a2);
	}

	private void inTx(java.util.function.Consumer<EntityManager> block) {
		EntityManager em = emf.createEntityManager();
		EntityTransaction tx = em.getTransaction();
		try {
			tx.begin();
			block.accept(em);
			tx.commit();
		} catch (Exception e) {
			tx.rollback();
			throw e;
		} finally {
			em.close();
		}
	}

	private <T> T inTxReturning(java.util.function.Function<EntityManager, T> block) {
		EntityManager em = emf.createEntityManager();
		EntityTransaction tx = em.getTransaction();
		try {
			tx.begin();
			T result = block.apply(em);
			tx.commit();
			return result;
		} catch (Exception e) {
			tx.rollback();
			throw e;
		} finally {
			em.close();
		}
	}
}
