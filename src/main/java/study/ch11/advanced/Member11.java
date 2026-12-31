package study.ch11.advanced;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.ManyToOne;

/**
 * Ch11: 즉시 로딩(EAGER)의 위험을 재현하는 엔티티다.
 * EAGER인 @ManyToOne은 JPQL 조회 시 별도 쿼리로 팀을 즉시 로딩한다.
 */
@Entity
public class Member11 {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	private String username;

	@ManyToOne  // fetch 기본값 = EAGER. 실무에서는 반드시 LAZY를 명시한다
	private Team11 team;

	protected Member11() {
	}

	public Member11(String username, Team11 team) {
		this.username = username;
		this.team = team;
	}

	public Long getId() {
		return id;
	}

	public String getUsername() {
		return username;
	}

	public Team11 getTeam() {
		return team;
	}
}
