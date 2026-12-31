package study.ch09.relation;

import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.ManyToOne;

/** Ch9: 다대일 단방향 + 양방향 연관관계의 회원이다. */
@Entity
public class Member9 {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	private String username;

	// 다대일 단방향. FK(member.team_id)를 가진 쪽이 연관관계의 주인이다
	@ManyToOne
	private Team9 team;

	protected Member9() {
	}

	public Member9(String username) {
		this.username = username;
	}

	public Long getId() {
		return id;
	}

	public String getUsername() {
		return username;
	}

	public Team9 getTeam() {
		return team;
	}

	/** 테스트에서 주인 쪽만 세팅하는 상황을 재현하기 위한 세터다. 실무에서는 changeTeam(편의 메서드)을 쓴다. */
	void setTeamRaw(Team9 team) {
		this.team = team;
	}

	/**
	 * 연관관계 편의 메서드. 양쪽 모두 한 번에 세팅해 순수 객체 상태를 동기화한다.
	 */
	public void changeTeam(Team9 team) {
		this.team = team;
		if (team != null && !team.getMembers().contains(this)) {
			team.getMembers().add(this);
		}
	}
}
