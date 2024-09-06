package com.marksandspencer.price.domain;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import io.swagger.v3.oas.annotations.media.Schema;
import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;

import java.util.List;

@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonPropertyOrder({
        "productIds"
})
public class ProductIds {

    @JsonProperty("productIds")
    @Schema(description = "ProductID - Unique identifier of the physical product in the units that stock is accounted for and demand calculated. This is taken from the I0020 AssortmentList/ArticleNo or I0165 Pricing/ArticleNo")
    private List<String> productIds;

    public List<String> getProductIds() {
        return productIds;
    }

    public void setProductIds(final List<String> productIds) {
        this.productIds = productIds;
    }

    @Override
    public boolean equals(final Object o) {
        if (this == o) {
            return true;
        }

        if (o == null || getClass() != o.getClass()) {
            return false;
        }

        final ProductIds that = (ProductIds) o;

        return new EqualsBuilder()
                .append(productIds, that.productIds)
                .isEquals();
    }

    @Override
    public int hashCode() {
        return new HashCodeBuilder(17, 37)
                .append(productIds)
                .toHashCode();
    }

    @Override
    public String toString() {
        return "ProductIds{"
                + "productIds=" + productIds
                + '}';
    }
}