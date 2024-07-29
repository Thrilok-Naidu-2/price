package com.marksandspencer.price.domain.mapper.objects.current;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.marksandspencer.price.domain.PriceEnums;
import com.marksandspencer.utils.json.serializer.CustomLocalDateIsoSerializer;
import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Field;

import java.time.LocalDate;
import java.util.List;

@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonPropertyOrder({
        "productId",
        "assortmentListType",
        "nodeId",
        "sapSiteCode",
        "foodsLastRetailPrice",
        "date",
        "priceByCurrency",
        "unitOfPrice",
        "promotion",
        "markdownIndicator"
        })
public class LastRetailPrice extends Price {

    @JsonProperty
    @Id
    private String productId;

    @JsonProperty
    private PriceEnums.AssortmentListType assortmentListType;

    @JsonProperty
    private String nodeId;

    @JsonProperty
    private String sapSiteCode;

    @JsonProperty
    @Field(value = "foodsLastRetailPrice")
    private String foodsLastRetailPrice;

    @JsonProperty
    @JsonSerialize(using = CustomLocalDateIsoSerializer.class)
    @Field(value = "date")
    private LocalDate date;

    @JsonProperty("priceByCurrency")
    private List<LastRetailPriceByCurrency> lastRetailPriceByCurrency;

    @JsonProperty
    @Field(value = "unitOfPrice")
    private PriceEnums.UnitOfPrice unitOfPrice;

    @JsonProperty
    private Boolean markdownIndicator;

    @JsonProperty
    private String promotionDescription;

    @JsonProperty
    private String tprType;

    @JsonProperty
    private String tprDescription;

    public String getProductId() {
        return productId;
    }

    public void setProductId(String productId) {
        this.productId = productId;
    }

    @Override
    public PriceEnums.AssortmentListType getAssortmentListType() {
        return assortmentListType;
    }

    @Override
    public void setAssortmentListType(PriceEnums.AssortmentListType assortmentListType) {
        this.assortmentListType = assortmentListType;
    }

    public String getNodeId() {
        return nodeId;
    }

    public String getSapSiteCode() {
        return sapSiteCode;
    }

    public void setSapSiteCode(String sapSiteCode) {
        this.sapSiteCode = sapSiteCode;
    }

    public String getFoodsLastRetailPrice() {
        return foodsLastRetailPrice;
    }

    public void setFoodsLastRetailPrice(String foodsLastRetailPrice) {
        this.foodsLastRetailPrice = foodsLastRetailPrice;
    }

    public void setNodeId(String nodeId) {
        this.nodeId = nodeId;
    }

    public LocalDate getDate() {
        return date;
    }

    public void setDate(LocalDate date) {
        this.date = date;
    }

    public List<LastRetailPriceByCurrency> getLastRetailPriceByCurrency() {
        return lastRetailPriceByCurrency;
    }

    public void setLastRetailPriceByCurrency(final List<LastRetailPriceByCurrency> lastRetailPriceByCurrency) {
        this.lastRetailPriceByCurrency = lastRetailPriceByCurrency;
    }

    public PriceEnums.UnitOfPrice getUnitOfPrice() {
        return unitOfPrice;
    }

    public void setUnitOfPrice(PriceEnums.UnitOfPrice unitOfPrice) {
        this.unitOfPrice = unitOfPrice;
    }

    public Boolean isMarkdownIndicator() {
        return markdownIndicator;
    }

    public void setMarkdownIndicator(Boolean markdownIndicator) {
        this.markdownIndicator = markdownIndicator;
    }

    @Override
    public String getPromotionDescription() {
        return promotionDescription;
    }

    @Override
    public void setPromotionDescription(String promotionDescription) {
        this.promotionDescription = promotionDescription;
    }

    @Override
    public String getTprType() {
        return tprType;
    }

    @Override
    public void setTprType(String tprType) {
        this.tprType = tprType;
    }

    @Override
    public String getTprDescription() {
        return tprDescription;
    }

    @Override
    public void setTprDescription(String tprDescription) {
        this.tprDescription = tprDescription;
    }

    @Override
    public boolean equals(Object o) {

        if (this == o) {
            return true;
        }

        if (o == null || getClass() != o.getClass()) {
            return false;
        }

        LastRetailPrice price = (LastRetailPrice) o;

        return new EqualsBuilder()
                .append(markdownIndicator, price.markdownIndicator)
                .append(productId, price.productId)
                .append(nodeId, price.nodeId)
                .append(sapSiteCode, price.sapSiteCode)
                .append(foodsLastRetailPrice, price.foodsLastRetailPrice)
                .append(date, price.date)
                .append(lastRetailPriceByCurrency, price.lastRetailPriceByCurrency)
                .append(unitOfPrice, price.unitOfPrice)
                .append(promotionDescription, price.promotionDescription)
                .append(tprType, price.tprType)
                .append(tprDescription, price.tprDescription)
                .isEquals();
    }

    @Override
    public int hashCode() {
        return new HashCodeBuilder(17, 37)
                .append(productId)
                .append(nodeId)
                .append(sapSiteCode)
                .append(foodsLastRetailPrice)
                .append(date)
                .append(lastRetailPriceByCurrency)
                .append(unitOfPrice)
                .append(markdownIndicator)
                .append(promotionDescription)
                .append(tprType)
                .append(tprDescription)
                .toHashCode();
    }

    @Override
    public String toString() {
        return new ToStringBuilder(this)
                .append("productId", productId)
                .append("nodeId", nodeId)
                .append("sapSiteCode", sapSiteCode)
                .append("foodsLastRetailPrice", foodsLastRetailPrice)
                .append("date", date)
                .append("lastRetailPriceByCurrency", lastRetailPriceByCurrency)
                .append("unitOfPrice", unitOfPrice)
                .append("markdownIndicator", markdownIndicator)
                .append("promotionDescription", promotionDescription)
                .append("tprType", tprType)
                .append("tprDescription", tprDescription)
                .toString();
    }
}
