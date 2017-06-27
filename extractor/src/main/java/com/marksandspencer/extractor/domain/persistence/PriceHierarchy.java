package com.marksandspencer.extractor.domain.persistence;


import com.fasterxml.jackson.annotation.JsonProperty;
import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;

import java.util.List;

import static java.util.Arrays.stream;

public class PriceHierarchy {

	@JsonProperty
	private String hierarchyType;

	@JsonProperty
	private List<PriceInfo> priceInfoList;

	public String getHierarchyType() {
		return hierarchyType;
	}

	public void setHierarchyType(final String hierarchyType) {
		this.hierarchyType = hierarchyType;
	}

	public List<PriceInfo> getPriceInfoList() {
		return priceInfoList;
	}

	public void setPriceInfoList(final List<PriceInfo> priceInfoList) {
		this.priceInfoList = priceInfoList;
	}

	@Override
	public String toString() {
		return "Price{"
				+ "hierarchyType='" + hierarchyType + '\''
				+ ", priceInfo='" + priceInfoList.toString() + '\''
				+ '}';
	}

	@Override
	public boolean equals(final Object o) {
		if (this == o) return true;

		if (o == null || getClass() != o.getClass()) return false;

		final PriceHierarchy price = (PriceHierarchy) o;

		return new EqualsBuilder()
				.append(hierarchyType, price.hierarchyType)
				.append(priceInfoList, price.priceInfoList)
				.isEquals();
	}

	@Override
	public int hashCode() {
		return new HashCodeBuilder(17, 37)
				.append(hierarchyType)
				.append(priceInfoList)
				.toHashCode();
	}

	public enum HierarchyType {

		OUTLET("OUTLET"),
		MAINCHAIN("MAINCHAIN");

		private final String value;

		HierarchyType(final String value) {
			this.value = value;
		}

		public String getValue() {
			return value;
		}

		@Override
		public String toString() {
			return this.value;
		}

		public static HierarchyType fromValue(final String value) {
			return stream(HierarchyType.values()).filter(type -> type.getValue().equals(value)).findFirst().orElse(null);
		}

		public static boolean isValid(final String value) {
			return fromValue(value) != null;
		}
	}

}
