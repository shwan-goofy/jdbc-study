package study.ch02.jdbcbasic;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("Ch2: 순수 JDBC CRUD")
class MemberRepositoryV0Test {

	private MemberRepositoryV0 repository;

	@BeforeEach
	void setUp() throws Exception {
		repository = new MemberRepositoryV0();
		repository.createTable();
	}

	@AfterEach
	void tearDown() throws Exception {
		for (Member member : repository.findAll()) {
			repository.delete(member.getMemberId());
		}
	}

	@Test
	@DisplayName("given 회원 데이터가 있을 때 when findById 하면 then 컬럼이 매핑된 Member를 반환한다")
	void findByIdMapsResultSet() throws Exception {
		// given
		repository.save(new Member("memberA", 10000));

		// when
		Member found = repository.findById("memberA");

		// then
		assertEquals("memberA", found.getMemberId());
		assertEquals(10000, found.getMoney());
	}

	@Test
	@DisplayName("given 회원 여러 명일 때 when findAll 하면 then 커서를 순회해 전체를 반환한다")
	void findAllTraversesCursor() throws Exception {
		// given
		repository.save(new Member("memberA", 10000));
		repository.save(new Member("memberB", 20000));

		// when
		int size = repository.findAll().size();

		// then
		assertEquals(2, size);
	}

	@Test
	@DisplayName("given 저장된 회원일 때 when update 하면 then money가 변경된다")
	void updateChangesMoney() throws Exception {
		// given
		repository.save(new Member("memberA", 10000));

		// when
		repository.update("memberA", 20000);

		// then
		assertEquals(20000, repository.findById("memberA").getMoney());
	}

	@Test
	@DisplayName("given 저장된 회원일 때 when delete 하면 then 조회 시 예외가 발생한다")
	void deleteRemovesMember() throws Exception {
		// given
		repository.save(new Member("memberA", 10000));

		// when
		repository.delete("memberA");

		// then
		assertThrows(IllegalStateException.class, () -> repository.findById("memberA"));
	}
}
