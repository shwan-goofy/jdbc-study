package study.ch09.relation;

import java.util.ArrayList;
import java.util.List;

import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.OneToMany;

/** Ch9: 팀. 일대다 양방향의 반대편(mappedBy)이다. */
@Entity
public class Team9 {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	private String name;

	// mappedBy: 연관관계의 주인은 Member9.team 이다. 여기는 읽기 전용 뷰다
	@OneToMany(mappedBy = "team")
	private List<Member9> members = new ArrayList<>();

	protected Team9() {
	}

	public Team9(String name) {
		this.name = name;
	}

	public Long getId() {
		return id;
	}

	public String getName() {
		return name;
	}

	public List<Member9> getMembers() {
		return members;
	}
}
