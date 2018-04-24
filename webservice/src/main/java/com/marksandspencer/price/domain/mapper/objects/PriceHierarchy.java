package com.marksandspencer.price.domain.mapper.objects;


import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import com.marksandspencer.price.domain.PriceEnums;
import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;

import java.util.List;

@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonPropertyOrder({
		"level",
		"nodeId",
		"priceByCurrencyList",
        })
public class PriceHierarchy {

	@JsonProperty
	private PriceEnums.Level level;

	@JsonProperty
	private String nodeId;

	@JsonProperty
	private List<PriceByCurrency> priceByCurrencyList;

	public PriceEnums.Level getLevel() {
		return level;
	}

	public void setLevel(final PriceEnums.Level level) {
		this.level = level;
	}

	public String getNodeId() {
		return nodeId;
	}

	public void setNodeId(final String nodeId) {
		this.nodeId = nodeId;
	}

	public List<PriceByCurrency> getPriceByCurrencyList() {
		return priceByCurrencyList;
	}

	public void setPriceByCurrencyList(final List<PriceByCurrency> priceByCurrencyList) {
		this.priceByCurrencyList = priceByCurrencyList;
	}

	@Override
	public String toString() {
		return "PriceHierarchy{"
				+ "level='" + level + '\''
				+ "nodeId='" + nodeId + '\''
				+ ", priceByCurrencyList='" + priceByCurrencyList.toString() + '\''
				+ '}';
	}

	@Override
	public boolean equals(final Object o) {
		if (this == o) return true;

		if (o == null || getClass() != o.getClass()) return false;

		final PriceHierarchy price = (PriceHierarchy) o;

		return new EqualsBuilder()
				.append(level, price.level)
				.append(nodeId, price.nodeId)
				.append(priceByCurrencyList, price.priceByCurrencyList)
				.isEquals();
	}

	@Override
	public int hashCode() {
		return new HashCodeBuilder(17, 37)
				.append(level)
				.append(nodeId)
				.append(priceByCurrencyList)
				.toHashCode();
	}


}
