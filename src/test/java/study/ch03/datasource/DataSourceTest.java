package study.ch03.datasource;

import static org.junit.jupiter.api.Assertions.*;

import java.sql.Connection;
import java.sql.SQLException;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.jdbc.datasource.DriverManagerDataSource;

import com.zaxxer.hikari.HikariDataSource;

@DisplayName("Ch3: DataSource와 커넥션 풀")
class DataSourceTest {

	@Test
	@DisplayName("given DriverManagerDataSource일 때 when 매번 연결을 얻으면 then Connection 클래스가 매번 다르다")
	void driverManagerCreatesNewConnectionEachTime() throws SQLException {
		// given
		DriverManagerDataSource dataSource = new DriverManagerDataSource(
			"jdbc:h2:mem:ch3;DB_CLOSE_DELAY=-1", "sa", "");
		dataSource.setDriverClassName("org.h2.Driver");

		// when
		Connection con1 = dataSource.getConnection();
		Connection con2 = dataSource.getConnection();

		// then: 풀이 없으므로 매번 새 커넥션을 만든다
		assertNotSame(con1, con2);
		assertEquals("org.h2.jdbc.JdbcConnection", con1.getClass().getName());

		con1.close();
		con2.close();
	}

	@Test
	@DisplayName("given HikariDataSource일 때 when 연결을 얻고 반납하면 then 같은 커넥션을 재사용한다")
	void hikariPoolReusesConnection() throws SQLException, InterruptedException {
		// given
		try (HikariDataSource dataSource = new HikariDataSource()) {
			dataSource.setJdbcUrl("jdbc:h2:mem:ch3pool;DB_CLOSE_DELAY=-1");
			dataSource.setUsername("sa");
			dataSource.setMaximumPoolSize(2);

			// when: 두 개를 모두 빌리고 반납한 뒤 다시 빌린다
			Connection con1 = dataSource.getConnection();
			Connection con2 = dataSource.getConnection();
			Class<?> con1Class = con1.getClass();
			con1.close();
			con2.close();
			Connection con3 = dataSource.getConnection();

			// then: 풀에서 돌려받은 커넥션이므로 같은 프록시 객체다
			assertSame(con1Class, con3.getClass());
			con3.close();
		}
	}

	@Test
	@DisplayName("given DataSource 표준에 의존하는 리포지토리일 때 when 구현체를 바꿔도 then 동작이 같다")
	void repositoryIsIndependentOfDataSourceImpl() throws SQLException {
		// given: 구현체만 바꿔 끼운다. 리포지토리 코드는 그대로다.
		DriverManagerDataSource ds1 = new DriverManagerDataSource(
			"jdbc:h2:mem:ch3repo1;DB_CLOSE_DELAY=-1", "sa", "");
		HikariDataSource ds2 = new HikariDataSource();
		ds2.setJdbcUrl("jdbc:h2:mem:ch3repo2;DB_CLOSE_DELAY=-1");
		ds2.setUsername("sa");

		MemberRepositoryV1 repoWithDs1 = new MemberRepositoryV1(ds1);
		MemberRepositoryV1 repoWithDs2 = new MemberRepositoryV1(ds2);
		repoWithDs1.createTable();
		repoWithDs2.createTable();

		// when: 서로 다른 DB(메모리 이름 다름)에 각각 저장한다
		repoWithDs1.save("memberA", 10000);
		repoWithDs2.save("memberB", 20000);

		// then: 구현체가 달라도 같은 결과를 낸다
		assertEquals(10000, repoWithDs1.findMoney("memberA"));
		assertEquals(20000, repoWithDs2.findMoney("memberB"));
		ds2.close();
	}
}
