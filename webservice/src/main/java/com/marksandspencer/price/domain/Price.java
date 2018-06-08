package com.marksandspencer.price.domain;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import com.fasterxml.jackson.annotation.JsonProperty;
import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;
import org.springframework.data.annotation.Id;

import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;

import java.time.Instant;
import java.util.List;

@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonPropertyOrder({
        "productId",
        "priceHierarchies",
        "adminPrice"
		})
@Document(collection = "#{applicationConfig.getCollectionName()}")
public class Price {

	@JsonProperty
	@Id
    @Field(value = "_id")
    private String productId;

    @JsonProperty
    @Field(value = "priceHierarchies")
    private List<PriceHierarchy> priceHierarchies;

    @JsonProperty
    @Field(value = "adminPrice")
    private AdminPrice adminPrice;

    @Field(value = "lastUpdated")
    @JsonIgnore
    private Instant lastUpdated;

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

    public AdminPrice getAdminPrice() {
        return adminPrice;
    }

    public void setAdminPrice(AdminPrice testprice) {
        this.adminPrice = testprice;
    }

    public Instant getLastUpdated() {
        return lastUpdated;
    }

    public void setLastUpdated(Instant lastUpdated) {
        this.lastUpdated = lastUpdated;
    }

    @Override
    public boolean equals(final Object o) {
        if (this == o) return true;

        if (o == null || getClass() != o.getClass()) return false;

        final Price price = (Price) o;

        return new EqualsBuilder()
                .append(productId, price.productId)
                .append(priceHierarchies, price.priceHierarchies)
                .append(adminPrice, price.adminPrice)
                .isEquals();
    }

    @Override
    public int hashCode() {
        return new HashCodeBuilder(17, 37)
                .append(productId)
                .append(priceHierarchies)
                .append(adminPrice)
                .toHashCode();
    }

    @Override
    public String toString() {
        String str = "Price{"
                + "productId='" + productId + '\''
                + ", priceHierarchies=" + priceHierarchies
                + ", adminPrice=" + adminPrice
                + '}';
        return str;
    }
}
