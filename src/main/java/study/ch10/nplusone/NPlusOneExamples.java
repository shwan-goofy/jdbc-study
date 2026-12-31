package study.ch10.nplusone;

import java.util.List;

import javax.persistence.EntityManager;
import javax.persistence.EntityManagerFactory;

/**
 * Ch10: N+1 발생과 해법을 비교한다.
 * <p>
 * 쿼리 횟수는 Hibernate 통계(Statistics)로 센다.
 */
public class NPlusOneExamples {

	private final EntityManagerFactory emf;

	public NPlusOneExamples(EntityManagerFactory emf) {
		this.emf = emf;
	}

	public void seed() {
		inTx(em -> {
			Team10 teamA = new Team10("teamA");
			Team10 teamB = new Team10("teamB");
			em.persist(teamA);
			em.persist(teamB);
			em.persist(new Member10("kim", teamA));
			em.persist(new Member10("lee", teamA));
			em.persist(new Member10("park", teamB));
		});
	}

	/** N+1이 발생하는 코드. findAll 1번 + 팀 로딩 N번 = 1+N번 쿼리다. */
	public void triggerNPlusOne() {
		inTx(em -> {
			List<Member10> members = em.createQuery("select m from Member10 m", Member10.class)
				.getResultList();   // 1번: select member 전체
			for (Member10 member : members) {
				member.getTeam().getName();   // 팀마다 select 1번씩(LAZY 프록시 초기화)
			}
		});
	}

	/** 해법 1: 페치 조인. 쿼리 1번으로 끝낸다. */
	public List<Member10> findAllWithFetchJoin() {
		return inTxReturning(em ->
			em.createQuery(
					"select m from Member10 m join fetch m.team", Member10.class)
				.getResultList());
	}

	/** 해법 2: @EntityGraph. 쿼리 1번, JPQL을 고치지 않는다. */
	public List<Member10> findAllWithEntityGraph() {
		return inTxReturning(em -> {
			javax.persistence.EntityGraph<Member10> graph =
				em.createEntityGraph(Member10.class);
			graph.addAttributeNodes("team");
			return em.createQuery("select m from Member10 m", Member10.class)
				.setHint("javax.persistence.fetchgraph", graph)
				.getResultList();
		});
	}

	private void inTx(java.util.function.Consumer<EntityManager> block) {
		EntityManager em = emf.createEntityManager();
		javax.persistence.EntityTransaction tx = em.getTransaction();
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
		javax.persistence.EntityTransaction tx = em.getTransaction();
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
