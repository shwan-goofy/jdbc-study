package study.ch05.exception;

import java.sql.SQLException;

/**
 * Ch5: 체크 예외와 언체크 예외의 차이를 보여준다.
 */
public class ExceptionExamples {

	/**
	 * 문제가 되는 설계: 서비스 계층이 SQLException(체크 예외)을 알아야 한다.
	 * DB 기술을 바꾸면(예: JDBC → JPA) throws 절과 catch 절을 전부 고쳐야 한다.
	 */
	public void serviceWithCheckedException() throws SQLException {
		repositoryWithCheckedException();
	}

	private void repositoryWithCheckedException() throws SQLException {
		throw new SQLException("db error");
	}

	/** MyDbException: SQLException을 런타임 예외로 감싼다. */
	public static class MyDbException extends RuntimeException {
		public MyDbException(Throwable cause) {
			super(cause);
		}
	}

	/**
	 * 개선된 설계: 리포지토리가 SQLException을 MyDbException(언체크)으로 번역한다.
	 * 서비스 계층은 DB 기술을 몰라도 된다.
	 */
	public void serviceWithUncheckedException() {
		try {
			repositoryWithUncheckedException();
		} catch (MyDbException e) {
			// 복구 불가능한 시스템 예외는 로그만 남기고 던진다
			throw e;
		}
	}

	private void repositoryWithUncheckedException() {
		try {
			throw new SQLException("db error");
		} catch (SQLException e) {
			throw new MyDbException(e);   // 예외 전환
		}
	}
}
