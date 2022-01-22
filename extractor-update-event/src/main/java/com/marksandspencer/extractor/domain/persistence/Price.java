package com.marksandspencer.extractor.domain.persistence;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;

import java.time.Instant;


@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonPropertyOrder({
        "productId",
        "adminPrice"
		})

@Document(collection = "#{@applicationConfig.getCollectionName()}")
public  class Price {

	@JsonProperty
	@Id
    @Field(value = "_id")
    private String productId;

    @JsonProperty
    @Field(value = "adminPrice")
    private AdminPrice adminPrice;

    @Field(value = "createdTimeStamp")
    @JsonIgnore
    private Instant createdTimeStamp;

    @Field(value = "lastUpdatedNodeId")
    @JsonIgnore
    private String lastUpdatedNodeId;

    public String getProductId() {
        return productId;
    }

    public void setProductId(final String productId) {
        this.productId = productId;
    }

    public AdminPrice getAdminPrice() {
        return adminPrice;
    }

    public void setAdminPrice(AdminPrice testprice) {
        this.adminPrice = testprice;
    }

    public Instant getCreatedTimeStamp() {
        return createdTimeStamp;
    }

    public void setCreatedTimeStamp(Instant createdTimeStamp) {
        this.createdTimeStamp = createdTimeStamp;
    }

    public String getLastUpdatedNodeId() {
        return lastUpdatedNodeId;
    }

    public void setLastUpdatedNodeId(String lastUpdatedNodeId) {
        this.lastUpdatedNodeId = lastUpdatedNodeId;
    }

    @Override
    public boolean equals(final Object o) {
        if (this == o) return true;

        if (o == null || getClass() != o.getClass()) return false;

        final Price price = (Price) o;

        return new EqualsBuilder()
                .append(productId, price.productId)
                .append(adminPrice, price.adminPrice)
                .isEquals();
    }

    @Override
    public int hashCode() {
        return new HashCodeBuilder(17, 37)
                .append(productId)
                .append(adminPrice)
                .toHashCode();
    }

    @Override
    public String toString() {
        String str = "Price{"
                + "productId='" + productId + '\''
                + ", adminPrice=" + adminPrice
                + '}';
        return str;
    }
}
