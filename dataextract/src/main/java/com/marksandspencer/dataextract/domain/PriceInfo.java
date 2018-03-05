package com.marksandspencer.dataextract.domain;


import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.marksandspencer.utils.json.serializer.CustomLocalDateIsoSerializer;
import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;

import java.time.LocalDate;
import java.util.List;

public class PriceInfo {

	@JsonProperty
	@JsonSerialize(using = CustomLocalDateIsoSerializer.class)
	private LocalDate validFrom;

	@JsonProperty
	@JsonSerialize(using = CustomLocalDateIsoSerializer.class)
	private LocalDate validTo;

	@JsonProperty
	private String conditionType;

	@JsonProperty
	private String conditionTypeSap;

	@JsonProperty
	private List<PriceByCurrency> priceByCurrencyList;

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

	public List<PriceByCurrency> getPriceByCurrencyList() {
		return priceByCurrencyList;
	}

	public void setPriceByCurrencyList(final List<PriceByCurrency> priceByCurrencyList) {
		this.priceByCurrencyList = priceByCurrencyList;
	}

	public String getUnitOfPrice() {
		return unitOfPrice;
	}

	public void setUnitOfPrice(String unitOfPrice) {
		this.unitOfPrice = unitOfPrice;
	}

	public String getConditionType() {
		return conditionType;
	}

	public void setConditionType(final String conditionType) {
		this.conditionType = conditionType;
	}

	public String getConditionTypeSap() {
		return conditionTypeSap;
	}

	public void setConditionTypeSap(final String conditionTypeSap) {
		this.conditionTypeSap = conditionTypeSap;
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
				+ "validFrom=" + validFrom
				+ ", validTo=" + validTo
				+ ", conditionType='" + conditionType + '\''
				+ ", conditionTypeSAP='" + conditionTypeSap + '\''
				+ ", priceByCurrencyList=" + priceByCurrencyList
				+ ", unitOfPrice='" + unitOfPrice + '\''
				+ ", markdownIndicator=" + markdownIndicator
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
				.append(conditionType, priceInfo.conditionType)
				.append(conditionTypeSap, priceInfo.conditionTypeSap)
				.append(priceByCurrencyList, priceInfo.priceByCurrencyList)
     			.append(unitOfPrice, priceInfo.unitOfPrice)
				.append(markdownIndicator, priceInfo.markdownIndicator)
				.isEquals();
	}

	@Override
	public int hashCode() {
		return new HashCodeBuilder(17, 37)
				.append(validFrom)
				.append(validTo)
				.append(conditionType)
				.append(conditionTypeSap)
				.append(priceByCurrencyList)
				.append(unitOfPrice)
				.append(markdownIndicator)
				.toHashCode();
	}
}
