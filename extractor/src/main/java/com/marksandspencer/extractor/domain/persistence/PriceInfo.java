package com.marksandspencer.extractor.domain.persistence;


import com.fasterxml.jackson.annotation.JsonProperty;
import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;
import org.springframework.cglib.core.Local;
import org.springframework.data.mongodb.core.mapping.Document;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

public class PriceInfo {

	@JsonProperty
	private LocalDate validFrom;

	@JsonProperty
	private LocalDate validTo;

	@JsonProperty
	private BigDecimal amount;

	@JsonProperty
	private String priceTypeIndicator;

	@JsonProperty
	private String currency;

	public LocalDate getValidFrom() {
		return validFrom;
	}

	public void setValidFrom(final LocalDate validFrom) {
		this.validFrom = validFrom;
	}

	public LocalDate getValidTo() {
		return validTo;
	}

	public void setValidTo(final LocalDate validTo) {
		this.validTo = validTo;
	}

	public BigDecimal getAmount() {
		return amount;
	}

	public void setAmount(final BigDecimal amount) {
		this.amount = amount;
	}

	public String getPriceTypeIndicator() {
		return priceTypeIndicator;
	}

	public void setPriceTypeIndicator(final String priceTypeIndicator) {
		this.priceTypeIndicator = priceTypeIndicator;
	}

	public String getCurrency() {
		return currency;
	}

	public void setCurrency(final String currency) {
		this.currency = currency;
	}

	@Override
	public String toString() {
		return "PriceInfo{"
				+ "validFrom='" + validFrom + '\''
				+ ", validTo='" + validTo.toString() + '\''
				+ ", amount='" + amount.toString() + '\''
				+ ", priceTypeIndicator='" + priceTypeIndicator + '\''
				+ ", currency='" + currency + '\''
				+ '}';
	}

	@Override
	public boolean equals(final Object o) {
		if (this == o) return true;

		if (o == null || getClass() != o.getClass()) return false;

		final PriceInfo priceInfo = (PriceInfo) o;

		return new EqualsBuilder()
				.append(validFrom, priceInfo.validFrom)
				.append(validTo, priceInfo.validTo)
				.append(amount, priceInfo.amount)
				.append(priceTypeIndicator, priceInfo.priceTypeIndicator)
				.append(currency, priceInfo.currency)
				.isEquals();
	}

	@Override
	public int hashCode() {
		return new HashCodeBuilder(17, 37)
				.append(validFrom)
				.append(validTo)
				.append(amount)
				.append(priceTypeIndicator)
				.append(currency)
				.toHashCode();
	}
}
