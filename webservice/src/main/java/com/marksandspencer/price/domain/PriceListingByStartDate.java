package com.marksandspencer.price.domain;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.marksandspencer.utils.json.serializer.CustomLocalDateIsoSerializer;
import io.swagger.v3.oas.annotations.media.Schema;
import org.springframework.data.mongodb.core.mapping.Field;

import java.time.LocalDate;

@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonPropertyOrder({
        "productId",
        "assortmentListType",
        "level",
        "nodeId",
        "currency",
        "validFrom",
        "validTo",
        "conditionType",
        "amount"
        })
public class PriceListingByStartDate {

    @JsonProperty
    @Field(value = "_id")
    @Schema(description = "Unique identifier of the physical product in the units that stock is accounted for and demand calculated. This is taken from the I0020 AssortmentList/ArticleNo or I0165 Pricing/ArticleNo")
    private String productId;

    @JsonProperty
    @Field(value = "assortmentListType")
    @Schema(description = "Defines whether the article is Foods, ClothingAndHome or both. Used to filter. Mapping of I0020 Payload/AssortmentList/AssortListType. A = ClothingAndHome, B=Food, C=Outlet")
    private PriceEnums.AssortmentListType assortmentListType;

    @JsonProperty
    @Field(value = "level")
    @Schema(description = "Location where the price is active - store/website, PriceList or Sales Org. This is based on the field I0020 AssortmentList/SiteNo or I0165 Pricing/Article/SiteNo. "
            + "If the SiteNo starts with a Z then it is either a price List or Organisation, and this needs to be identified by the lookup table. Z200 = organisation, Z2** is price list, no Z prefix is a store")
    private PriceEnums.Level level;

    @JsonProperty
    @Field(value = "nodeId")
    @Schema(description = "Location where the price is active - store/website, PriceList or Sales Org.This is based on the field I0020 AssortmentList/SiteNo or I0165 Pricing/Article/SiteNo. "
            + "If the SiteNo starts with a Z then it is either a price List or Organisation, and this needs to be identified by the lookup table and defined the appropriate ID. With no Z prefix then the siteNo is used to calculate the GLN")
    private String nodeId;

    @JsonProperty
    @Field("currency")
    @Schema(description = "ISO currency definitions 3 digit. This is taken from the I0020 AssortmentList/UoM/UoMCondition/UoMConditionValue/CurrencyKey or I0165 Pricing/Article/UOM/Promotion/Price/CurrencyCode")
    private String currency;

    @JsonProperty
    @JsonSerialize(using = CustomLocalDateIsoSerializer.class)
    @Field(value = "validFrom")
    @Schema(description = "This is taken from the I0020 AssortmentList/UoM/UoMCondition/ValidFromDate or I0165 Pricing/Article/UOM/Promotion/ValidFromDate")
    private LocalDate validFrom;

    @JsonProperty
    @JsonSerialize(using = CustomLocalDateIsoSerializer.class)
    @Field(value = "validTo")
    @Schema(description = "This is taken from the I0020 AssortmentList/UoM/UoMCondition/ValidToDate or I0165 Pricing/Article/UOM/Promotion/ValidToDate")
    private LocalDate validTo;

    @JsonProperty
    @Field(value = "conditionType")
    @Schema(description = "Price condition type - Retail, TPR. This is taken from the I0020 AssortmentList/UoM/UoMCondition/CondType or I0165 Pricing/Article/UOM/Promotion/ConditionType and mapped to VKA0 is TPR, ZMSP is MinPrice and VKP0 is Retail")
    private PriceEnums.ConditionType conditionType;

    @JsonProperty
    @Field(value = "amount")
    @Schema(description = "Monetary amount based on PriceUnit. This is taken from the I0020 AssortmentList/UoM/UoMCondition/UoMConditionValue/Amount or I0165 Pricing/Article/UOM/Promotion/Price/SellingPrice for the currency")
    private String amount;

    public String getProductId() {
        return productId;
    }

    public void setProductId(String productId) {
        this.productId = productId;
    }

    public PriceEnums.AssortmentListType getAssortmentListType() {
        return assortmentListType;
    }

    public void setAssortmentListType(PriceEnums.AssortmentListType assortmentListType) {
        this.assortmentListType = assortmentListType;
    }

    public PriceEnums.Level getLevel() {
        return level;
    }

    public void setLevel(PriceEnums.Level level) {
        this.level = level;
    }

    public String getNodeId() {
        return nodeId;
    }

    public void setNodeId(String nodeId) {
        this.nodeId = nodeId;
    }

    public LocalDate getValidFrom() {
        return validFrom;
    }

    public void setValidFrom(final LocalDate validFrom) {
        this.validFrom = validFrom;
    }

    public LocalDate getValidTo() {
        return validTo;
    }

    public void setValidTo(final LocalDate validTo) {
        this.validTo = validTo;
    }

    public PriceEnums.ConditionType getConditionType() {
        return conditionType;
    }

    public void setConditionType(final PriceEnums.ConditionType conditionType) {
        this.conditionType = conditionType;
    }

    public String getAmount() {
        return amount;
    }

    public void setAmount(String amount) {
        this.amount = amount;
    }

    public String getCurrency() {
        return currency;
    }

    public void setCurrency(String currency) {
        this.currency = currency;
    }
}
