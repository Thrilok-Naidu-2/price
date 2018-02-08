package com.marksandspencer.dataextract.domain;


import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.marksandspencer.utils.json.serializer.CustomLocalDateIsoSerializer;
import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;

import java.math.BigDecimal;
import java.time.LocalDate;

public class PriceInfo {

	@JsonProperty
	@JsonSerialize(using = CustomLocalDateIsoSerializer.class)
	private LocalDate validFrom;

	@JsonProperty
	@JsonSerialize(using = CustomLocalDateIsoSerializer.class)
	private LocalDate validTo;

	@JsonProperty
	private BigDecimal amount;

	@JsonProperty
	private String priceTypeCondition;

	@JsonProperty
	private String currency;

	@JsonProperty
	private int unitQty;

	@JsonProperty
	private String unitOfPrice;

	@JsonProperty
	private boolean markdownIndicator;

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

	public String getCurrency() {
		return currency;
	}

	public void setCurrency(final String currency) {
		this.currency = currency;
	}

	public int getUnitQty() {
		return unitQty;
	}

	public void setUnitQty(int unitQty) {
		this.unitQty = unitQty;
	}

	public String getUnitOfPrice() {
		return unitOfPrice;
	}

	public void setUnitOfPrice(String unitOfPrice) {
		this.unitOfPrice = unitOfPrice;
	}

	public String getPriceTypeCondition() {
		return priceTypeCondition;
	}

	public void setPriceTypeCondition(final String priceTypeCondition) {
		this.priceTypeCondition = priceTypeCondition;
	}

	public boolean isMarkdownIndicator() {
		return markdownIndicator;
	}

	public void setMarkdownIndicator(final boolean markdownIndicator) {
		this.markdownIndicator = markdownIndicator;
	}


	@Override
	public String toString() {
		return "PriceInfo{"
				+ "validFrom='" + validFrom + '\''
				+ ", validTo='" + validTo.toString() + '\''
				+ ", amount='" + amount.toString() + '\''
				+ ", priceTypeCondition='" + priceTypeCondition + '\''
				+ ", currency='" + currency + '\''
				+ ", unitQty='" + unitQty + '\''
				+ ", unitOfPrice='" + unitOfPrice + '\''
				+ ", markdownIndicator='" + markdownIndicator + '\''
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
				.append(priceTypeCondition, priceInfo.priceTypeCondition)
				.append(currency, priceInfo.currency)
				.append(unitQty, priceInfo.unitQty)
				.append(unitOfPrice, priceInfo.unitOfPrice)
				.append(markdownIndicator, priceInfo.markdownIndicator)
				.isEquals();
	}

	@Override
	public int hashCode() {
		return new HashCodeBuilder(17, 37)
				.append(validFrom)
				.append(validTo)
				.append(amount)
				.append(priceTypeCondition)
				.append(currency)
				.append(unitQty)
				.append(unitOfPrice)
				.append(markdownIndicator)
				.toHashCode();
	}
}
