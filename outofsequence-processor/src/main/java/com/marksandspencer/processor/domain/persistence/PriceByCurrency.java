package com.marksandspencer.processor.domain.persistence;

import com.fasterxml.jackson.annotation.JsonProperty;
import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;

import java.math.BigDecimal;

public class PriceByCurrency {

	@JsonProperty
	private String currency;

	@JsonProperty
	private BigDecimal amount;

	@JsonProperty
	private int unitQty;


	public String getCurrency() {
		return currency;
	}

	public void setCurrency(String currency) {
		this.currency = currency;
	}

	public BigDecimal getAmount() {
		return amount;
	}

	public void setAmount(BigDecimal amount) {
		this.amount = amount;
	}

	public int getUnitQty() {
		return unitQty;
	}

	public void setUnitQty(int unitQty) {
		this.unitQty = unitQty;
	}

	@Override
	public String toString() {
		return "PriceByCurrency{"
				+ "currency='" + currency + '\''
				+ "amount='" + amount.toString() + '\''
				+ ", unitQty='" + unitQty + '\''
				+ '}';
	}

	@Override
	public boolean equals(final Object o) {
		if (this == o) return true;

		if (o == null || getClass() != o.getClass()) return false;

		final PriceByCurrency priceByCurrency = (PriceByCurrency) o;

		return new EqualsBuilder()
				.append(currency, priceByCurrency.currency)
				.append(amount, priceByCurrency.amount)
				.append(unitQty, priceByCurrency.unitQty)
				.isEquals();
	}


	@Override
	public int hashCode() {
		return new HashCodeBuilder(17, 37)
				.append(currency)
				.append(amount)
				.append(unitQty)
				.toHashCode();
	}
}