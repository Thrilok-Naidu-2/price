package com.marksandspencer.price.domain;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;
import org.springframework.data.mongodb.core.mapping.Field;


@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonPropertyOrder({
		"currency",
		"amount",
		"unitQty"
        })
public class PriceByCurrency {

	@JsonProperty
	@Field(value = "currency")
	private String currency;

	@JsonProperty
	@Field(value = "amount")
	private String amount;

	@JsonProperty
	@Field(value = "unitQty")
	private int unitQty;


	public String getCurrency() {
		return currency;
	}

	public void setCurrency(String currency) {
		this.currency = currency;
	}

	public String getAmount() {
		return amount;
	}

	public void setAmount(String amount) {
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