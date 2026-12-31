package study.ch07.start;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Table;

/** Ch7: 객체와 테이블 매핑의 최소 예제다. */
@Entity
@Table(name = "member_ch7")
public class Member7 {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "member_id")
	private Long id;

	@Column(name = "username", nullable = false)
	private String username;

	@Column(name = "age")
	private int age;

	protected Member7() {
		// JPA는 기본 생성자가 필요하다
	}

	public Member7(String username, int age) {
		this.username = username;
		this.age = age;
	}

	public Long getId() {
		return id;
	}

	public String getUsername() {
		return username;
	}

	public int getAge() {
		return age;
	}

	public void setAge(int age) {
		this.age = age;
	}

	@Override
	public String toString() {
		return "Member7{id=" + id + ", username='" + username + "', age=" + age + "}";
	}
}
