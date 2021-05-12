package com.marksandspencer.price.domain;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.marksandspencer.price.domain.mapper.objects.PriceByCurrency;
import com.marksandspencer.price.domain.mapper.objects.PriceInfo;
import com.marksandspencer.utils.json.serializer.CustomLocalDateIsoSerializer;
import org.springframework.data.mongodb.core.mapping.Field;

import java.time.LocalDate;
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
    private String productId;

    @JsonProperty
    @Field(value = "assortmentListType")
    private PriceEnums.AssortmentListType assortmentListType;

    @JsonProperty
    @Field(value = "level")
    private PriceEnums.Level level;

    @JsonProperty
    @Field(value = "nodeId")
    private String nodeId;

    @JsonProperty
    @Field("currency")
    private String currency;

    @JsonProperty
    @Field("priceInfoList")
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
