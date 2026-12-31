package study.ch10.nplusone;

import static org.junit.jupiter.api.Assertions.*;

import javax.persistence.EntityManagerFactory;
import javax.persistence.Persistence;

import org.hibernate.SessionFactory;
import org.hibernate.stat.Statistics;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("Ch10: N+1 문제와 해결")
class NPlusOneTest {

	private static EntityManagerFactory emf;
	private static NPlusOneExamples examples;

	@BeforeAll
	static void init() {
		emf = Persistence.createEntityManagerFactory("study");
		examples = new NPlusOneExamples(emf);
	}

	@AfterAll
	static void close() {
		if (emf != null) {
			emf.close();
		}
	}

	@BeforeEach
	void seedAndResetStats() {
		// given
		examples.seed();
		statistics().clear();
	}

	@Test
	@DisplayName("given LAZY 연관일 때 when findAll 후 getTeam 하면 then 쿼리가 1+N번 실행된다")
	void nPlusOneOccurs() {
		// when: 회원 3명, 팀 2개. findAll 1번 + 팀 조회 2번
		examples.triggerNPlusOne();

		// then
		assertTrue(statistics().getPrepareStatementCount() >= 3,
			"1+N 쿼리가 나와야 한다. 실제: " + statistics().getPrepareStatementCount());
	}

	@Test
	@DisplayName("given 페치 조인일 때 when findAll 하면 then 쿼리가 1번이다")
	void fetchJoinSolvesNPlusOne() {
		// when
		examples.findAllWithFetchJoin();

		// then
		assertEquals(1, statistics().getPrepareStatementCount());
	}

	@Test
	@DisplayName("given @EntityGraph일 때 when findAll 하면 then 쿼리가 1번이다")
	void entityGraphSolvesNPlusOne() {
		// when
		examples.findAllWithEntityGraph();

		// then
		assertEquals(1, statistics().getPrepareStatementCount());
	}

	@Test
	@DisplayName("given 페치 조인 결과일 때 when 팀에 접근하면 then 추가 쿼리가 없다")
	void fetchJoinEagerlyLoadsTeam() {
		// when
		var members = examples.findAllWithFetchJoin();
		long before = statistics().getPrepareStatementCount();
		for (var member : members) {
			assertNotNull(member.getTeam().getName());   // 프록시 초기화 쿼리가 나가지 않는다
		}

		// then
		assertEquals(before, statistics().getPrepareStatementCount());
	}

	private org.hibernate.stat.Statistics statistics() {
		SessionFactory sf = emf.unwrap(SessionFactory.class);
		return sf.getStatistics();
	}
}
