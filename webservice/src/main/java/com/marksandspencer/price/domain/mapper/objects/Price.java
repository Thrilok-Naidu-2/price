package com.marksandspencer.price.domain.mapper.objects;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import com.marksandspencer.price.domain.PriceEnums;
import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;
import org.springframework.data.annotation.Id;

import java.util.List;

@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonPropertyOrder( {
		"productId",
		"assortmentListType",
		"priceHierarchies",
        })
public class Price {

	@JsonProperty
	@Id
	private String productId;

	@JsonProperty
	private PriceEnums.AssortmentListType assortmentListType;

	@JsonProperty
	private List<PriceHierarchy> priceHierarchies;

	public String getProductId() {
		return productId;
	}

	public void setProductId(final String productId) {
		this.productId = productId;
	}

	public PriceEnums.AssortmentListType getAssortmentListType() {
		return assortmentListType;
	}

	public void setAssortmentListType(PriceEnums.AssortmentListType assortmentListType) {
		this.assortmentListType = assortmentListType;
	}

	public List<PriceHierarchy> getPriceHierarchies() {
		return priceHierarchies;
	}

	public void setPriceHierarchies(final List<PriceHierarchy> priceHierarchies) {
		this.priceHierarchies = priceHierarchies;
	}


	@Override
	public String toString() {
		return "Price{"
				+ "productId='" + productId + '\''
				+ ", assortmentListType='" + assortmentListType.toString() + '\''
				+ ", priceHierarchies='" + priceHierarchies.toString() + '\''
				+ '}';
	}

	@Override
	public boolean equals(final Object o) {
		if (this == o) return true;

		if (o == null || getClass() != o.getClass()) return false;

		final Price price = (Price) o;

		return new EqualsBuilder()
				.append(productId, price.productId)
				.append(assortmentListType, price.assortmentListType)
				.append(priceHierarchies, price.priceHierarchies)
				.isEquals();
	}

	@Override
	public int hashCode() {
		return new HashCodeBuilder(17, 37)
				.append(productId)
				.append(assortmentListType)
				.append(priceHierarchies)
				.toHashCode();
	}
}
