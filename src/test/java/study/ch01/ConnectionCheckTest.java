package study.ch01;

import static org.junit.jupiter.api.Assertions.*;

import java.sql.Connection;
import java.sql.DriverManager;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("Ch1: JDBC 드라이버와 H2 연결 확인")
class ConnectionCheckTest {

	@Test
	@DisplayName("given H2 드라이버가 클래스패스에 있을 때 when DriverManager로 연결하면 then 연결이 유효하다")
	void connectH2WithDriverManager() throws Exception {
		// given
		String url = "jdbc:h2:mem:ch1;DB_CLOSE_DELAY=-1";

		// when
		try (Connection connection = DriverManager.getConnection(url, "sa", "")) {

			// then
			assertNotNull(connection);
			assertFalse(connection.isClosed());
		}
	}
}
