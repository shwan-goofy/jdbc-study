package study.ch04.transaction;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.jdbc.datasource.DriverManagerDataSource;

@DisplayName("Ch4: 트랜잭션 커밋과 롤백")
class AccountTransferServiceTest {

	private AccountTransferService service;

	@BeforeEach
	void setUp() throws Exception {
		DriverManagerDataSource dataSource = new DriverManagerDataSource(
			"jdbc:h2:mem:ch4;DB_CLOSE_DELAY=-1", "sa", "");
		service = new AccountTransferService(dataSource);
		service.createTable();
	}

	@Test
	@DisplayName("given 트랜잭션이 없을 때 when 이체 중 예외가 나면 then 출금만 반영되어 정합성이 깨진다")
	void withoutTransactionDataCorrupts() throws Exception {
		// given
		service.seed("A", 10000);
		service.seed("B", 10000);

		// when
		assertThrows(IllegalStateException.class,
			() -> service.transferWithoutTransaction("A", "B", 5000, true));

		// then: A만 5000 빠져나갔다
		assertEquals(5000, service.balance("A"));
		assertEquals(10000, service.balance("B"));
	}

	@Test
	@DisplayName("given 수동 커밋 트랜잭션일 때 when 이체가 성공하면 then commit 되어 두 계좌 모두 반영된다")
	void withTransactionCommits() throws Exception {
		// given
		service.seed("A", 10000);
		service.seed("B", 10000);

		// when
		service.transferWithTransaction("A", "B", 5000, false);

		// then
		assertEquals(5000, service.balance("A"));
		assertEquals(15000, service.balance("B"));
	}

	@Test
	@DisplayName("given 수동 커밋 트랜잭션일 때 when 이체 중 예외가 나면 then rollback 되어 원상복구된다")
	void withTransactionRollsBack() throws Exception {
		// given
		service.seed("A", 10000);
		service.seed("B", 10000);

		// when
		assertThrows(IllegalStateException.class,
			() -> service.transferWithTransaction("A", "B", 5000, true));

		// then: 출금도 함께 취소됐다
		assertEquals(10000, service.balance("A"));
		assertEquals(10000, service.balance("B"));
	}
}
