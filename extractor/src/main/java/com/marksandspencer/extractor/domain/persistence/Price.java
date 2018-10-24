package com.marksandspencer.extractor.domain.persistence;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.index.CompoundIndexes;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;

import java.time.Instant;
import java.util.List;


@JsonInclude(JsonInclude.Include.NON_NULL)

@Document(collection = "#{applicationConfig.getCollectionName()}")
@CompoundIndexes( {
		@CompoundIndex(def = "{'priceHierarchies.priceByUnitOfPriceList.priceByCurrency.vkp0PriceInfoList':-1, 'priceHierarchies.nodeId':1}", name = "priceHierarchies.priceByUnitOfPriceList.priceByCurrency.vkp0PriceInfoList_1.priceHierarchies.nodeId_1"),
		@CompoundIndex(def = "{'priceHierarchies.priceByUnitOfPriceList.priceByCurrency.vka0PriceInfoList':-1, 'priceHierarchies.nodeId':1}", name = "priceHierarchies.priceByUnitOfPriceList.priceByCurrency.vka0PriceInfoList_1.priceHierarchies.nodeId_1")
        })

public class Price {

	@JsonProperty
	@Id
	@Field(value = "_id")
	private String productId;

	@JsonProperty
	private Instant createdTimeStamp;

	@JsonProperty
	private List<PriceHierarchy> priceHierarchies;

	public String getProductId() {
		return productId;
	}

	public void setProductId(final String productId) {
		this.productId = productId;
	}

	public List<PriceHierarchy> getPriceHierarchies() {
		return priceHierarchies;
	}

	public void setPriceHierarchies(final List<PriceHierarchy> priceHierarchies) {
		this.priceHierarchies = priceHierarchies;
	}

	public Instant getCreatedTimeStamp() {
		return createdTimeStamp;
	}

	public void setCreatedTimeStamp(final Instant createdTimeStamp) {
		this.createdTimeStamp = createdTimeStamp;
	}

	@Override
	public String toString() {
		return "Price{"
				+ "productId='" + productId + '\''
				+ "createdTimeStamp='" + createdTimeStamp + '\''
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
				.append(createdTimeStamp, price.createdTimeStamp)
				.append(priceHierarchies, price.priceHierarchies)
				.isEquals();
	}

	@Override
	public int hashCode() {
		return new HashCodeBuilder(17, 37)
				.append(productId)
				.append(priceHierarchies)
				.append(createdTimeStamp	)
				.toHashCode();
	}
}
