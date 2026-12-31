package study.ch04.transaction;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import javax.sql.DataSource;

/**
 * Ch4: 계좌이체 예제로 트랜잭션을 경험한다.
 * <p>
 * transferWithoutTransaction: 이체 중 예외가 나면 A의 돈만 빠져나간다(데이터 정합성 깨짐).
 * transferWithTransaction:   예외가 나면 rollback 되어 원상복구된다.
 */
public class AccountTransferService {

	private final DataSource dataSource;

	public AccountTransferService(DataSource dataSource) {
		this.dataSource = dataSource;
	}

	public void createTable() throws SQLException {
		String sql = "create table if not exists account (" +
			"account_id varchar(10) primary key, " +
			"balance int not null)";
		try (Connection con = dataSource.getConnection();
			 PreparedStatement pstmt = con.prepareStatement(sql)) {
			pstmt.executeUpdate();
		}
	}

	public void seed(String accountId, int balance) throws SQLException {
		try (Connection con = dataSource.getConnection();
			 PreparedStatement pstmt = con.prepareStatement(
				 "merge into account(account_id, balance) key(account_id) values(?, ?)")) {
			pstmt.setString(1, accountId);
			pstmt.setInt(2, balance);
			pstmt.executeUpdate();
		}
	}

	public int balance(String accountId) throws SQLException {
		try (Connection con = dataSource.getConnection();
			 PreparedStatement pstmt = con.prepareStatement(
				 "select balance from account where account_id = ?")) {
			pstmt.setString(1, accountId);
			try (ResultSet rs = pstmt.executeQuery()) {
				rs.next();
				return rs.getInt("balance");
			}
		}
	}

	/**
	 * 트랜잭션이 없는 이체. 돈을 빼는 UPDATE 뒤에 예외가 나면 문제가 생긴다.
	 */
	public void transferWithoutTransaction(String from, String to, int amount, boolean failAfterWithdraw)
		throws SQLException {

		executeUpdate(from, -amount);
		if (failAfterWithdraw) {
			throw new IllegalStateException("이체 중 시스템 장애 발생");
		}
		executeUpdate(to, amount);
	}

	/**
	 * 트랜잭션이 있는 이체. setAutoCommit(false) 후 commit 또는 rollback 한다.
	 * <p>
	 * 주의: 출금과 입금이 같은 커넥션(같은 트랜잭션) 안에서 실행돼야 한다.
	 * executeUpdate 내부에서 새 커넥션을 받으면 트랜잭션이 분리되어 롤백이 무효가 된다.
	 */
	public void transferWithTransaction(String from, String to, int amount, boolean failAfterWithdraw)
		throws SQLException {

		try (Connection con = dataSource.getConnection()) {
			try {
				con.setAutoCommit(false);   // 수동 커밋: 트랜잭션 시작

				updateWith(con, from, -amount);
				if (failAfterWithdraw) {
					throw new IllegalStateException("이체 중 시스템 장애 발생");
				}
				updateWith(con, to, amount);

				con.commit();               // 모두 성공했을 때만 반영
			} catch (Exception e) {
				con.rollback();             // 하나라도 실패하면 원상복구
				throw e;
			} finally {
				con.setAutoCommit(true);    // 커넥션 반납 전 원복(풀에 영향 주지 않게)
			}
		}
	}

	private void updateWith(Connection con, String accountId, int delta) throws SQLException {
		try (PreparedStatement pstmt = con.prepareStatement(
			"update account set balance = balance + ? where account_id = ?")) {
			pstmt.setInt(1, delta);
			pstmt.setString(2, accountId);
			pstmt.executeUpdate(); // runtime exception 이면!!
		}
	}

	private void executeUpdate(String accountId, int delta) throws SQLException {
		try (Connection con = dataSource.getConnection();
			 PreparedStatement pstmt = con.prepareStatement(
				 "update account set balance = balance + ? where account_id = ?")) {
			pstmt.setInt(1, delta);
			pstmt.setString(2, accountId);
			pstmt.executeUpdate();
		}
	}
}
