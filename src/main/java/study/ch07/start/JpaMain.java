package study.ch07.start;

import java.util.List;

import javax.persistence.EntityManager;
import javax.persistence.EntityManagerFactory;
import javax.persistence.EntityTransaction;
import javax.persistence.Persistence;

/**
 * Ch7: JPA의 최소 CRUD 흐름이다.
 * <p>
 * EntityManagerFactory는 애플리케이션 전체에서 하나만 만들고 공유한다.
 * EntityManager는 요청(스레드)마다 만들고 쓰고 버린다. 스레드 간 공유하지 않는다.
 * 데이터 변경은 반드시 트랜잭션 안에서 해야 한다.
 */
public class JpaMain {

	private static final EntityManagerFactory emf =
		Persistence.createEntityManagerFactory("study");

	public static EntityManagerFactory emf() {
		return emf;
	}

	public static void main(String[] args) {
		try {
			Long savedId = save("kim", 20);
			Member7 found = find(savedId);
			update(savedId, 21);
			List<Member7> all = findAllByJpql();
			remove(savedId);
			System.out.println("saved=" + savedId + ", found=" + found + ", all=" + all.size());
		} finally {
			emf.close();
		}
	}

	public static Long save(String username, int age) {
		EntityManager em = emf.createEntityManager();
		EntityTransaction tx = em.getTransaction();
		try {
			tx.begin();
			Member7 member = new Member7(username, age);
			em.persist(member);          // 영속화. 이 시점엔 INSERT가 날아가지 않는다(ch08)
			tx.commit();                 // 커밋 시점에 flush 되며 INSERT가 실행된다
			return member.getId();
		} catch (Exception e) {
			tx.rollback();
			throw e;
		} finally {
			em.close();
		}
	}

	public static Member7 find(Long id) {
		EntityManager em = emf.createEntityManager();
		try {
			return em.find(Member7.class, id);   // SELECT는 트랜잭션 밖에서도 가능하다
		} finally {
			em.close();
		}
	}

	public static void update(Long id, int newAge) {
		EntityManager em = emf.createEntityManager();
		EntityTransaction tx = em.getTransaction();
		try {
			tx.begin();
			Member7 member = em.find(Member7.class, id);
			member.setAge(newAge);       // UPDATE SQL을 직접 날리지 않는다. 변경 감지(ch08)
			tx.commit();
		} catch (Exception e) {
			tx.rollback();
			throw e;
		} finally {
			em.close();
		}
	}

	public static List<Member7> findAllByJpql() {
		EntityManager em = emf.createEntityManager();
		try {
			// JPQL: 테이블이 아니라 엔티티 객체를 대상으로 하는 객체지향 쿼리
			return em.createQuery("select m from Member7 m", Member7.class)
				.getResultList();
		} finally {
			em.close();
		}
	}

	public static void remove(Long id) {
		EntityManager em = emf.createEntityManager();
		EntityTransaction tx = em.getTransaction();
		try {
			tx.begin();
			Member7 member = em.find(Member7.class, id);
			em.remove(member);
			tx.commit();
		} catch (Exception e) {
			tx.rollback();
			throw e;
		} finally {
			em.close();
		}
	}
}
