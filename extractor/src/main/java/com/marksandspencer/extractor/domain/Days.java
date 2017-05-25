package com.marksandspencer.extractor.domain;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.math.BigDecimal;
import java.time.LocalDate;

/* please ignore this is still under change */
public class Days {

	@JsonProperty
	private LocalDate date;

	@JsonProperty
	private BigDecimal amount;

	public LocalDate getDate() {
		return date;
	}

	public void setDate(final LocalDate date) {
		this.date = date;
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
				+ "date='" + date.toString() + '\''
				+ ", amount='" + amount.toString() + '\''
				+ '}';
	}


}
