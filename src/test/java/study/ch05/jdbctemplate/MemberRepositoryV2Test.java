package study.ch05.jdbctemplate;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.DriverManagerDataSource;

import study.ch02.jdbcbasic.Member;

@DisplayName("Ch5: JdbcTemplate으로 반복 제거와 예외 번역")
class MemberRepositoryV2Test {

	private MemberRepositoryV2 repository;
	private JdbcTemplate cleanupTemplate;

	@BeforeEach
	void setUp() {
		DriverManagerDataSource dataSource = new DriverManagerDataSource(
			"jdbc:h2:mem:ch5;DB_CLOSE_DELAY=-1", "sa", "");
		repository = new MemberRepositoryV2(dataSource);
		repository.createTable();
		// 같은 JVM 안에서 이전 테스트가 남긴 데이터를 지운다(DB_CLOSE_DELAY=-1 이므로 DB가 살아있다)
		cleanupTemplate = new JdbcTemplate(dataSource);
		cleanupTemplate.update("delete from member");
	}

	@Test
	@DisplayName("given 빈 테이블일 때 when save와 findById 하면 then SQLException 없이 동작한다")
	void crudWithoutSQLException() {
		// given
		repository.save(new Member("memberA", 10000));

		// when
		Member found = repository.findById("memberA");

		// then: 메서드에 throws SQLException이 없다. JdbcTemplate이 번역했다
		assertEquals(10000, found.getMoney());
	}

	@Test
	@DisplayName("given PK 중복 insert일 때 when save 하면 then 기술 종속 예외가 DataAccessException으로 번역된다")
	void translatesToDataAccessException() {
		// given
		repository.save(new Member("memberA", 10000));

		// when & then: H2의 JdbcSQLIntegrityConstraintViolationException이
		// 스프링의 DuplicateKeyException(DataAccessException 하위)으로 번역됐다
		assertThrows(DuplicateKeyException.class,
			() -> repository.save(new Member("memberA", 5000)));
	}

	@Test
	@DisplayName("given 여러 회원일 때 when findAll 하면 then RowMapper가 전체를 매핑한다")
	void findAllUsesRowMapper() {
		// given
		repository.save(new Member("memberA", 10000));
		repository.save(new Member("memberB", 20000));

		// when
		int size = repository.findAll().size();

		// then
		assertEquals(2, size);
	}
}
