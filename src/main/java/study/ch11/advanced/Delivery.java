package study.ch11.advanced;

import javax.persistence.AttributeOverride;
import javax.persistence.AttributeOverrides;
import javax.persistence.Column;
import javax.persistence.Embedded;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;

/**
 * Ch11: 임베디드 타입을 사용하는 엔티티와 즉시 로딩 경고용 필드가 있다.
 */
@Entity
public class Delivery {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Embedded
	private Address address;

	protected Delivery() {
	}

	public Delivery(Address address) {
		this.address = address;
	}

	public Long getId() {
		return id;
	}

	public Address getAddress() {
		return address;
	}
}
