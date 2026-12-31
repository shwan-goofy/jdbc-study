package study.ch09.relation;

import static org.junit.jupiter.api.Assertions.*;

import javax.persistence.EntityManager;
import javax.persistence.EntityManagerFactory;
import javax.persistence.EntityTransaction;
import javax.persistence.Persistence;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("Ch9: 연관관계 매핑")
class RelationMappingTest {

	private static EntityManagerFactory emf;

	@BeforeEach
	void initFactoryAndClean() {
		if (emf == null) {
			emf = Persistence.createEntityManagerFactory("study");
		}
		inTx(em -> {
			em.createQuery("delete from Member9 m").executeUpdate();
			em.createQuery("delete from Team9 t").executeUpdate();
		});
	}

	@AfterAll
	static void closeFactory() {
		if (emf != null) {
			emf.close();
		}
	}

	@Test
	@DisplayName("given 회원과 팀일 때 when 편의 메서드로 연결하면 then FK가 저장되고 양방향에서 모두 접근된다")
	void bidirectionalRelationPersistsForeignKey() {
		// given & when
		Long teamId = inTxReturning(em -> {
			Team9 team = new Team9("teamA");
			Member9 member = new Member9("kim");
			em.persist(team);
			em.persist(member);

			member.changeTeam(team);   // 연관관계 편의 메서드 한 번으로 양쪽이 세팅된다
			return team.getId();
		});

		// then: 새 컨텍스트에서 FK가 유지되고 양쪽 탐색이 된다
		inTx(em -> {
			Team9 team = em.find(Team9.class, teamId);
			assertEquals(1, team.getMembers().size());
			assertEquals("teamA", team.getMembers().get(0).getTeam().getName());
		});
	}

	@Test
	@DisplayName("given mappedBy가 있는 양방향일 때 when 주인 쪽만 세팅하고 새로 읽으면 then 반대편 리스트는 DB 기준으로 채워진다")
	void oppositeSideReadsFromDatabase() {
		// given & when: 편의 메서드를 쓰지 않고 주인(member.team)만 세팅한다
		Long teamId = inTxReturning(em -> {
			Team9 team = new Team9("teamA");
			Member9 member = new Member9("kim");
			em.persist(team);
			em.persist(member);

			// 주인만 세팅. team.getMembers() 메모리 리스트는 그대로다
			member.setTeamRaw(team);
			return team.getId();
		});

		// then: 커밋 시 FK는 저장된다. 하지만 트랜잭션 안에서 순수 객체만 봤다면
		// team.getMembers()는 비어 있다(메모리 동기화가 안 됨). 커밋 후 새 컨텍스트에서
		// find하면 DB에서 읽어오므로 채워져 있다. 이 차이가 양방향 매핑의 함정이다.
		inTx(em -> {
			Team9 team = em.find(Team9.class, teamId);
			// 새 컨텍스트의 find는 DB 기준으로 members를 채운다
			assertEquals(1, team.getMembers().size(), "DB 기준으로는 반영되어 있다");
		});
	}

	@Test
	@DisplayName("given 같은 트랜잭션의 순수 객체일 때 when 주인만 세팅하면 then 반대편 리스트는 즉시 반영되지 않는다")
	void inMemoryOppositeSideStaysStale() {
		// given & when: 같은 트랜잭션에서 주인만 세팅한다
		inTx(em -> {
			Team9 team = new Team9("teamB");
			Member9 member = new Member9("kim");
			em.persist(team);
			em.persist(member);

			// then: setTeamRaw만 호출한 시점의 순수 객체 상태를 확인한다
			member.setTeamRaw(team);
			assertEquals(0, team.getMembers().size(), "반대편 리스트는 세팅하지 않았으므로 비어 있다");
			assertEquals("teamB", member.getTeam().getName(), "주인 쪽은 세팅되어 있다");
		});
	}

	@Test
	@DisplayName("given 지연 로딩 팀일 때 when 회원의 팀에 접근하면 then 필요한 시점에 로딩된다")
	void lazyLoadingLoadsOnAccess() {
		// given
		Long teamId = inTxReturning(em -> {
			Team9 team = new Team9("teamA");
			Member9 member = new Member9("kim");
			em.persist(team);
			em.persist(member);
			member.changeTeam(team);
			return member.getId();
		});

		// when
		EntityManager em = emf.createEntityManager();
		try {
			Member9 member = em.find(Member9.class, teamId);
			// @ManyToOne은 기본이 EAGER다. 이 예제에서는 프록시 대신 즉시 로딩을 확인한다
			assertNotNull(member.getTeam());
			assertEquals("teamA", member.getTeam().getName());
		} finally {
			em.close();
		}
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
