package study.ch02.jdbcbasic;

/** 회원 도메인 예제. 컬럼: member_id(식별자), money */
public class Member {

	private String memberId;
	private int money;

	public Member() {
	}

	public Member(String memberId, int money) {
		this.memberId = memberId;
		this.money = money;
	}

	public String getMemberId() {
		return memberId;
	}

	public int getMoney() {
		return money;
	}

	public void setMoney(int money) {
		this.money = money;
	}

	@Override
	public String toString() {
		return "Member{memberId='" + memberId + "', money=" + money + "}";
	}
}
