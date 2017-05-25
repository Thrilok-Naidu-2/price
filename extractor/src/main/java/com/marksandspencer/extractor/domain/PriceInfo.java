package com.marksandspencer.extractor.domain;


import com.fasterxml.jackson.annotation.JsonProperty;

import java.math.BigDecimal;
import java.time.LocalDate;

public class PriceInfo {

	@JsonProperty
	private LocalDate validFrom;

	@JsonProperty
	private LocalDate validTo;

	@JsonProperty
	private BigDecimal amount;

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

	@Override
	public String toString() {
		return "PriceInfo{"
				+ "validFrom='" + validFrom + '\''
				+ ", validTo='" + validTo.toString() + '\''
				+ ", amount='" + amount.toString() + '\''
				+ '}';
	}
}
