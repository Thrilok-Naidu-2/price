package com.marksandspencer.price.domain;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import io.swagger.v3.oas.annotations.media.Schema;
import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Field;

import java.util.List;

@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonPropertyOrder({
        "productId",
        "assortmentListType",
        "priceHierarchies",
        "adminPrice"
        })

public abstract class Price {

    @JsonProperty
    @Id
    @Field(value = "_id")
    @Schema(description = "Unique identifier of the physical product in the units that stock is accounted for and demand calculated. This is taken from the I0020 AssortmentList/ArticleNo or I0165 Pricing/ArticleNo")
    private String productId;

    @JsonProperty
    @Field(value = "assortmentListType")
    @Schema(description = "Defines whether the article is Foods, ClothingAndHome or both. Used to filter. Mapping of I0020 Payload/AssortmentList/AssortListType. A = ClothingAndHome, B=Food, C=Outlet")
    private PriceEnums.AssortmentListType assortmentListType;

    @JsonProperty
    @JsonIgnore
    private String lastUpdatedNodeId;

    @JsonProperty
    @Field(value = "priceHierarchies")
    @Schema(description = "A product may have different prices in different stores, price Lists or organisations. Defined in Middleware Table 031 (price lists) and 032 (company codes)")
    private List<PriceHierarchy> priceHierarchies;

    @JsonProperty
    @Field(value = "adminPrice")
    private AdminPrice adminPrice;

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

    public AdminPrice getAdminPrice() {
        return adminPrice;
    }

    public void setAdminPrice(AdminPrice testprice) {
        this.adminPrice = testprice;
    }

    public String getLastUpdatedNodeId() {
        return lastUpdatedNodeId;
    }

    public void setLastUpdatedNodeId(String lastUpdatedNodeId) {
        this.lastUpdatedNodeId = lastUpdatedNodeId;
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
                .append(lastUpdatedNodeId, price.lastUpdatedNodeId)
                .append(priceHierarchies, price.priceHierarchies)
                .append(adminPrice, price.adminPrice)
                .isEquals();
    }

    @Override
    public int hashCode() {
        return new HashCodeBuilder(17, 37)
                .append(productId)
                .append(assortmentListType)
                .append(lastUpdatedNodeId)
                .append(priceHierarchies)
                .append(adminPrice)
                .toHashCode();
    }

    @Override
    public String toString() {
        String str = "Price{"
                + "productId='" + productId + '\''
                + ", assortmentListType=" + assortmentListType
                + ", lastUpdatedNodeId=" + lastUpdatedNodeId
                + ", priceHierarchies=" + priceHierarchies
                + ", adminPrice=" + adminPrice
                + '}';
        return str;
    }
}
