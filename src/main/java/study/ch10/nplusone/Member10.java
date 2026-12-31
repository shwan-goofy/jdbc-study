package study.ch10.nplusone;

import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.ManyToOne;

/**
 * Ch10: N+1 재현용 엔티티다.
 * @ManyToOne의 fetch를 LAZY로 명시한다. EAGER면 첫 쿼리에 즉시 조인돼 N+1을 재현할 수 없다.
 */
@Entity
public class Member10 {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	private String username;

	@ManyToOne(fetch = FetchType.LAZY)
	private Team10 team;

	protected Member10() {
	}

	public Member10(String username, Team10 team) {
		this.username = username;
		this.team = team;
	}

	public Long getId() {
		return id;
	}

	public String getUsername() {
		return username;
	}

	public Team10 getTeam() {
		return team;
	}
}
