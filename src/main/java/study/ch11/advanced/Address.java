package study.ch11.advanced;

import javax.persistence.Column;
import javax.persistence.Embeddable;

/**
 * Ch11: 값 타입(임베디드 타입) 예제다.
 * 기본 생성자가 없는 int, String 같은 정의자가 정의한 타입은 값 타입이다.
 * 임베디드 타입은 여러 기본 값을 하나의 의미 있는 값 묶음으로 표현한다.
 * 값 타입은 불변으로 설계하고 공유하지 않는다.
 */
@Embeddable
public class Address {

	@Column(name = "city")
	private String city;

	@Column(name = "street")
	private String street;

	protected Address() {
		// JPA 스펙상 기본 생성자가 필요하다
	}

	public Address(String city, String street) {
		this.city = city;
		this.street = street;
	}

	public String getCity() {
		return city;
	}

	public String getStreet() {
		return street;
	}

	@Override
	public boolean equals(Object o) {
		if (this == o) {
			return true;
		}
		if (!(o instanceof Address)) {
			return false;
		}
		Address other = (Address) o;
		return city.equals(other.city) && street.equals(other.street);
	}

	@Override
	public int hashCode() {
		return city.hashCode() * 31 + street.hashCode();
	}
}
