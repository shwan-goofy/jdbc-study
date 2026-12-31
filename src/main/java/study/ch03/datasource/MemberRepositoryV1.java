package study.ch03.datasource;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import javax.sql.DataSource;

/**
 * Ch3: DataSource 표준 인터페이스에만 의존하는 리포지토리다.
 * DriverManager를 직접 쓰지 않는다. 풀(DriverManagerDataSource vs HikariDataSource)이
 * 바뀌어도 이 코드는 한 줄도 고치지 않는다.
 */
public class MemberRepositoryV1 {

	private final DataSource dataSource;

	public MemberRepositoryV1(DataSource dataSource) {
		this.dataSource = dataSource;
	}

	public void createTable() throws SQLException {
		String sql = "create table if not exists member (" +
			"member_id varchar(10) primary key, " +
			"money int not null)";
		try (Connection con = dataSource.getConnection();
			 PreparedStatement pstmt = con.prepareStatement(sql)) {
			pstmt.executeUpdate();
		}
	}

	public void save(String memberId, int money) throws SQLException {
		String sql = "insert into member(member_id, money) values(?, ?)";
		try (Connection con = dataSource.getConnection();
			 PreparedStatement pstmt = con.prepareStatement(sql)) {
			pstmt.setString(1, memberId);
			pstmt.setInt(2, money);
			pstmt.executeUpdate();
		}
	}

	public int findMoney(String memberId) throws SQLException {
		String sql = "select money from member where member_id = ?";
		try (Connection con = dataSource.getConnection();
			 PreparedStatement pstmt = con.prepareStatement(sql)) {
			pstmt.setString(1, memberId);
			try (ResultSet rs = pstmt.executeQuery()) {
				rs.next();
				return rs.getInt("money");
			}
		}
	}
}
