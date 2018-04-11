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
	private PriceEnums.ConditionType conditionType;

	@JsonProperty
	private PriceEnums.ConditionTypeSap conditionTypeSap;

	@JsonProperty
	private List<PriceByCurrency> priceByCurrencyList;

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

	public PriceEnums.ConditionType getConditionType() {
		return conditionType;
	}

	public void setConditionType(final PriceEnums.ConditionType conditionType) {
		this.conditionType = conditionType;
	}

	public PriceEnums.ConditionTypeSap getConditionTypeSap() {
		return conditionTypeSap;
	}

	public void setConditionTypeSap(final PriceEnums.ConditionTypeSap conditionTypeSap) {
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
				.append(markdownIndicator)
				.toHashCode();
	}
}
