package com.marksandspencer.price.domain.mapper.objects;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import com.marksandspencer.price.domain.PriceEnums;
import io.swagger.annotations.ApiModel;
import io.swagger.v3.oas.annotations.media.Schema;
import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;
import org.springframework.data.annotation.Id;

import java.util.List;

@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonPropertyOrder({
        "productId",
        "assortmentListType",
        "priceHierarchies",
        })
@ApiModel(description = "Full Retail/Wholesale Price")
public class Price {

    @JsonProperty
    @Id
    @Schema(description = "Unique identifier of the physical product in the units that stock is accounted for and demand calculated. This is taken from the I0020 AssortmentList/ArticleNo or I0165 Pricing/ArticleNo")
    private String productId;

    @JsonProperty
    @Schema(description = "Defines whether the article is Foods, ClothingAndHome or both. Used to filter. Mapping of I0020 Payload/AssortmentList/AssortListType. A = ClothingAndHome, B=Food, C=Outlet")
    private PriceEnums.AssortmentListType assortmentListType;

    @JsonProperty
    @Schema(description = "A product may have different prices in different stores, price Lists or organisations. Defined in Middleware Table 031 (price lists) and 032 (company codes)")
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
        if (this == o) {
            return true;
        }

        if (o == null || getClass() != o.getClass()) {
            return false;
        }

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
