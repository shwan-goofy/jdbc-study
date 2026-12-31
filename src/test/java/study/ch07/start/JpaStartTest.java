package study.ch07.start;

import static org.junit.jupiter.api.Assertions.*;

import java.util.List;

import javax.persistence.EntityManager;
import javax.persistence.EntityTransaction;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("Ch7: JPA 시작하기 - CRUD")
class JpaStartTest {

	@AfterAll
	static void closeFactory() {
		JpaMain.emf().close();
	}

	@BeforeEach
	void cleanTable() {
		EntityManager em = JpaMain.emf().createEntityManager();
		EntityTransaction tx = em.getTransaction();
		try {
			tx.begin();
			em.createQuery("delete from Member7 m").executeUpdate();
			tx.commit();
		} finally {
			em.close();
		}
	}

	@Test
	@DisplayName("given 새 회원일 때 when persist 하면 then ID가 생성되고 조회된다")
	void persistGeneratesId() {
		// when
		Long id = JpaMain.save("kim", 20);

		// then
		Member7 found = JpaMain.find(id);
		assertNotNull(found.getId());
		assertEquals("kim", found.getUsername());
		assertEquals(20, found.getAge());
	}

	@Test
	@DisplayName("given 영속된 회원일 때 when 필드만 바꾸고 커밋하면 then UPDATE 없이 값이 변경된다")
	void updateWithoutUpdateSql() {
		// given
		Long id = JpaMain.save("kim", 20);

		// when
		JpaMain.update(id, 21);

		// then
		assertEquals(21, JpaMain.find(id).getAge());
	}

	@Test
	@DisplayName("given 회원 여러 명일 때 when JPQL로 조회하면 then 엔티티 대상 쿼리로 전체를 얻는다")
	void jpqlQueriesEntities() {
		// given
		JpaMain.save("kim", 20);
		JpaMain.save("lee", 30);

		// when: JPQL은 from Member7(엔티티)을 대상으로 한다. 테이블명이 아니다
		List<Member7> all = JpaMain.findAllByJpql();

		// then
		assertEquals(2, all.size());
	}

	@Test
	@DisplayName("given 영속된 회원일 때 when remove 하면 then 삭제된다")
	void removeDeletes() {
		// given
		Long id = JpaMain.save("kim", 20);

		// when
		JpaMain.remove(id);

		// then
		assertThrows(Exception.class, () -> JpaMain.find(id).getUsername());
	}
}
