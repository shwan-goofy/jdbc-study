package study.ch02.jdbcbasic;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Ch2: 순수 JDBC로 CRUD를 직접 구현한다.
 * <p>
 * 한계를 미리 기억해둔다.
 * <ul>
 *   <li>Connection을 매번 새로 맺는다(비용 큼) → ch03에서 커넥션 풀로 해결</li>
 *   <li>SQLException(체크 예외)이 메서드 시그니처에 노출 → ch05에서 런타임 예외로 해결</li>
 *   <li>try/catch/finally 자원 정리가 반복 → ch05에서 JdbcTemplate으로 해결</li>
 * </ul>
 */
public class MemberRepositoryV0 {

	private static final String URL = "jdbc:h2:mem:ch2;DB_CLOSE_DELAY=-1";

	public Connection getConnection() throws SQLException {
		return DriverManager.getConnection(URL, "sa", "");
	}

	public void createTable() throws SQLException {
		String sql = "create table if not exists member (" +
			"member_id varchar(10) primary key, " +
			"money int not null)";
		try (Connection con = getConnection();
			 PreparedStatement pstmt = con.prepareStatement(sql)) {
			pstmt.executeUpdate();
		}
	}

	public void save(Member member) throws SQLException {
		String sql = "insert into member(member_id, money) values(?, ?)";
		try (Connection con = getConnection();
			 PreparedStatement pstmt = con.prepareStatement(sql)) {
			pstmt.setString(1, member.getMemberId());
			pstmt.setInt(2, member.getMoney());
			pstmt.executeUpdate();
		}
	}

	public Member findById(String memberId) throws SQLException {
		String sql = "select member_id, money from member where member_id = ?";
		try (Connection con = getConnection();
			 PreparedStatement pstmt = con.prepareStatement(sql)) {
			pstmt.setString(1, memberId);
			try (ResultSet rs = pstmt.executeQuery()) {
				if (rs.next()) {
					return mapToMember(rs);
				}
				throw new IllegalStateException("member not found: " + memberId);
			}
		}
	}

	public List<Member> findAll() throws SQLException {
		String sql = "select member_id, money from member";
		try (Connection con = getConnection();
			 PreparedStatement pstmt = con.prepareStatement(sql);
			 ResultSet rs = pstmt.executeQuery()) {
			List<Member> members = new ArrayList<>();
			while (rs.next()) {
				members.add(mapToMember(rs));
			}
			return members;
		}
	}

	public void update(String memberId, int money) throws SQLException {
		String sql = "update member set money = ? where member_id = ?";
		try (Connection con = getConnection();
			 PreparedStatement pstmt = con.prepareStatement(sql)) {
			pstmt.setInt(1, money);
			pstmt.setString(2, memberId);
			pstmt.executeUpdate();
		}
	}

	public void delete(String memberId) throws SQLException {
		String sql = "delete from member where member_id = ?";
		try (Connection con = getConnection();
			 PreparedStatement pstmt = con.prepareStatement(sql)) {
			pstmt.setString(1, memberId);
			pstmt.executeUpdate();
		}
	}

	private Member mapToMember(ResultSet rs) throws SQLException {
		return new Member(
			rs.getString("member_id"),
			rs.getInt("money")
		);
	}
}
