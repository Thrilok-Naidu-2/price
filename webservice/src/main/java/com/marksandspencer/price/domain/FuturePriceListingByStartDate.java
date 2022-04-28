package com.marksandspencer.price.domain;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import com.marksandspencer.price.domain.mapper.objects.PriceInfo;
import io.swagger.v3.oas.annotations.media.Schema;
import org.springframework.data.mongodb.core.mapping.Field;

import java.util.List;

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
public class FuturePriceListingByStartDate {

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
    @Schema(description = "Location where the price is active - store/website, PriceList or Sales Org."
            + "This is based on the field I0020 AssortmentList/SiteNo or I0165 Pricing/Article/SiteNo. If the SiteNo starts with a Z then it is either a price List or Organisation, and this needs to be identified by the lookup table. Z200 = organisation, Z2** is price list, no Z prefix is a store")
    private PriceEnums.Level level;

    @JsonProperty
    @Field(value = "nodeId")
    @Schema(description = "Location where the price is active - store/website, PriceList or Sales Org.This is based on the field I0020 AssortmentList/SiteNo or I0165 Pricing/Article/SiteNo."
            + " If the SiteNo starts with a Z then it is either a price List or Organisation, and this needs to be identified by the lookup table and defined the appropriate ID. With no Z prefix then the siteNo is used to calculate the GLN")
    private String nodeId;

    @JsonProperty
    @Field("currency")
    @Schema(description = "ISO currency definitions 3 digit. This is taken from the I0020 AssortmentList/UoM/UoMCondition/UoMConditionValue/CurrencyKey or I0165 Pricing/Article/UOM/Promotion/Price/CurrencyCode")
    private String currency;

    @JsonProperty
    @Field("priceInfoList")
    @Schema(description = "Used to define price status, value in given currency for retail, wholesale and selling price. There can be multiple conditionTypes and dates for a record - e.g. VKP0 and VKA0, price. The UoM of the records to be considered is defined by "
            + "where the productID in the product service cache defines catchweightType = Catchweight' then KGM, else I0020 AssortmentList/BaseUoM or I0165 Pricing/Article/BaseUOM. This derived UoM value is used to selectthe records in case multiple UoMs are present")
    private List<PriceInfo> priceInfoList;

//    @JsonProperty
//    @Field("currency")
//    private String currency;
//
//    @JsonProperty
//    @JsonSerialize(using = CustomLocalDateIsoSerializer.class)
//    @Field(value = "validFrom")
//    private LocalDate validFrom;
//
//    @JsonProperty
//    @JsonSerialize(using = CustomLocalDateIsoSerializer.class)
//    @Field(value = "validTo")
//    private LocalDate validTo;
//
//    @JsonProperty
//    @Field(value = "conditionType")
//    private PriceEnums.ConditionType conditionType;
//
//    @JsonProperty
//    @Field(value = "amount")
//    private String amount;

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

//    public LocalDate getValidFrom() {
//        return validFrom;
//    }
//
//    public void setValidFrom(final LocalDate validFrom) {
//        this.validFrom = validFrom;
//    }
//
//    public LocalDate getValidTo() {
//        return validTo;
//    }
//
//    public void setValidTo(final LocalDate validTo) {
//        this.validTo = validTo;
//    }
//
//    public PriceEnums.ConditionType getConditionType() {
//        return conditionType;
//    }
//
//    public void setConditionType(final PriceEnums.ConditionType conditionType) {
//        this.conditionType = conditionType;
//    }
//
//    public String getAmount() {
//        return amount;
//    }
//
//    public void setAmount(String amount) {
//        this.amount = amount;
//    }
//
//    public String getCurrency() {
//        return currency;
//    }
//
//    public void setCurrency(String currency) {
//        this.currency = currency;
//    }


    public String getCurrency() {
        return currency;
    }

    public void setCurrency(String currency) {
        this.currency = currency;
    }

    public List<com.marksandspencer.price.domain.mapper.objects.PriceInfo> getPriceInfoList() {
        return priceInfoList;
    }

    public void setPriceInfoList(final List<com.marksandspencer.price.domain.mapper.objects.PriceInfo> priceInfoList) {
        this.priceInfoList = priceInfoList;
    }


}
