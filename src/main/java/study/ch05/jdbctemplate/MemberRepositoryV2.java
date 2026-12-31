package study.ch05.jdbctemplate;

import java.util.List;

import javax.sql.DataSource;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;

import study.ch02.jdbcbasic.Member;

/**
 * Ch5: JdbcTemplate이 try/catch/finally 반복과 예외 번역을 해결한다.
 * <p>
 * ch02 MemberRepositoryV0과 비교해 본다.
 * - Connection/PreparedStatement/ResultSet 자원 정리 코드가 사라졌다
 * - throws SQLException이 사라졌다 (DataAccessException으로 번역)
 */
public class MemberRepositoryV2 {

	private final JdbcTemplate jdbcTemplate;

	public MemberRepositoryV2(DataSource dataSource) {
		this.jdbcTemplate = new JdbcTemplate(dataSource);
	}

	public void createTable() {
		jdbcTemplate.update(
			"create table if not exists member (member_id varchar(10) primary key, money int not null)");
	}

	public void save(Member member) {
		jdbcTemplate.update(
			"insert into member(member_id, money) values(?, ?)",
			member.getMemberId(), member.getMoney());
	}

	public Member findById(String memberId) {
		return jdbcTemplate.queryForObject(
			"select member_id, money from member where member_id = ?",
			memberRowMapper(), memberId);
	}

	public List<Member> findAll() {
		return jdbcTemplate.query(
			"select member_id, money from member order by member_id",
			memberRowMapper());
	}

	public void update(String memberId, int money) {
		jdbcTemplate.update(
			"update member set money = ? where member_id = ?", money, memberId);
	}

	public void delete(String memberId) {
		jdbcTemplate.update(
			"delete from member where member_id = ?", memberId);
	}

	private RowMapper<Member> memberRowMapper() {
		return (rs, rowNum) -> new Member(
			rs.getString("member_id"),
			rs.getInt("money"));
	}
}
