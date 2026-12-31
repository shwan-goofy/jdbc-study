package study.ch05.exception;

import static org.junit.jupiter.api.Assertions.*;

import java.sql.SQLException;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("Ch5: 체크 예외 vs 언체크 예외")
class ExceptionExamplesTest {

	private final ExceptionExamples examples = new ExceptionExamples();

	@Test
	@DisplayName("given 체크 예외를 던지는 리포지토리일 때 when 서비스가 호출하면 then SQLException을 반드시 선언해야 한다")
	void checkedExceptionForcesSignature() {
		// given: throws SQLException 이 메서드 시그니처에 노출되어 있다
		// when & then
		assertThrows(SQLException.class, () -> examples.serviceWithCheckedException());
	}

	@Test
	@DisplayName("given 런타임 예외로 전환된 리포지토리일 때 when 서비스가 호출하면 then 시그니처가 깨끗하고 원인이 보존된다")
	void uncheckedExceptionTranslates() {
		// given: 서비스 시그니처에 SQLException 이 없다
		// when
		ExceptionExamples.MyDbException thrown = assertThrows(
			ExceptionExamples.MyDbException.class,
			() -> examples.serviceWithUncheckedException());

		// then: 예외 전환 시 원인(SQLException)이 보존된다
		assertEquals(SQLException.class, thrown.getCause().getClass());
	}
}
