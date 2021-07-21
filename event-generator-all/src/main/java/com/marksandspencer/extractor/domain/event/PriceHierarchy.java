package com.marksandspencer.extractor.domain.event;


import com.fasterxml.jackson.annotation.JsonProperty;
import com.marksandspencer.extractor.domain.PriceEnums;
import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;

import java.util.List;

public class PriceHierarchy {

	@JsonProperty
	private PriceEnums.Level level;

	@JsonProperty
	private String nodeID;

	@JsonProperty
	private String sapSiteCode;

	@JsonProperty
	private List<PriceByCurrency> priceByCurrency;

	public PriceEnums.Level getLevel() {
		return level;
	}

	public void setLevel(final PriceEnums.Level level) {
		this.level = level;
	}

	public String getNodeID() {
		return nodeID;
	}

	public void setNodeID(final String nodeID) {
		this.nodeID = nodeID;
	}

	public String getSapSiteCode() {
		return sapSiteCode;
	}

	public void setSapSiteCode(String sapSiteCode) {
		this.sapSiteCode = sapSiteCode;
	}

	public List<PriceByCurrency> getPriceByCurrency() {
		return priceByCurrency;
	}

	public void setPriceByCurrency(List<PriceByCurrency> priceByCurrency) {
		this.priceByCurrency = priceByCurrency;
	}

	@Override
	public String toString() {
		return "PriceHierarchy{"
				+ "level='" + level + '\''
				+ "nodeId='" + nodeID + '\''
				+ "sapSiteCode='" + sapSiteCode + '\''
				+ "priceByCurrency='" + priceByCurrency + '\''
				+ '}';
	}

	@Override
	public boolean equals(final Object o) {
		if (this == o) return true;

		if (o == null || getClass() != o.getClass()) return false;

		final PriceHierarchy price = (PriceHierarchy) o;

		return new EqualsBuilder()
				.append(level, price.level)
				.append(nodeID, price.nodeID)
				.append(sapSiteCode, price.sapSiteCode)
				.append(priceByCurrency, price.getPriceByCurrency())
				.isEquals();
	}

	@Override
	public int hashCode() {
		return new HashCodeBuilder(17, 37)
				.append(level)
				.append(nodeID)
				.append(sapSiteCode)
				.append(priceByCurrency)
				.toHashCode();
	}


}
