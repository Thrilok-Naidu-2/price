package com.marksandspencer.extractor.domain.kafka;


import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyDescription;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;
import lombok.RequiredArgsConstructor;

import javax.validation.constraints.NotNull;



@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonPropertyOrder( {
        "PromotionID",
        "ProductId",
        "ArticleDesc",
        "PurchasingGrp",
        "PromoSP",
        "StandSP",
        "Level",
        "NodeID",
        "validFrom",
        "validTo",
        "ProcessStat",
        "PromoDesc",
        })

@AllArgsConstructor
@NoArgsConstructor
@RequiredArgsConstructor
@Getter
@Setter
public class Record {

    @JsonProperty("PromotionID")
    @JsonPropertyDescription("")
    @NotNull
    public String PromotionId;

    @JsonProperty("ProductId")
    @JsonPropertyDescription("")
    @NotNull
    public String ProductId;

    @JsonProperty("Articledesc")
    @JsonPropertyDescription("")
    @NotNull
    public String ArticleDesc;

    @JsonProperty("Purchasinggrp")
    @JsonPropertyDescription("")
    @NotNull
    public String PurchasingGrp;

    @JsonProperty("Promo.SP")
    @JsonPropertyDescription("")
    @NotNull
    public String PromoSp;

    @JsonProperty("Stand.SP")
    @JsonPropertyDescription("")
    @NotNull
    public String StandSp;

    @JsonProperty("Level")
    @JsonPropertyDescription("")
    @NotNull
    public String Level;

    @JsonProperty("NodeID")
    @JsonPropertyDescription("")
    @NotNull
    public String NodeId;

    @JsonProperty("validFrom")
    @JsonPropertyDescription("")
    @NotNull
    public String validFrom;

    @JsonProperty("validTo")
    @JsonPropertyDescription("")
    @NotNull
    public String validTo;

    @JsonProperty("Processstat")
    @JsonPropertyDescription("")
    @NotNull
    public String ProcessStat;

    @JsonProperty("Promo.Desc")
    @JsonPropertyDescription("")
    @NotNull
    public String PromoDesc;

    public String getPromotionId() {
        return PromotionId;
    }

    public void setPromotionId(String promotionId) {
        PromotionId = promotionId;
    }

    public String getProductId() {
        return ProductId;
    }

    public void setProductId(String productId) {
        ProductId = productId;
    }

    public String getArticleDesc() {
        return ArticleDesc;
    }

    public void setArticleDesc(String articleDesc) {
        ArticleDesc = articleDesc;
    }

    public String getPurchasingGrp() {
        return PurchasingGrp;
    }

    public void setPurchasingGrp(String purchasingGrp) {
        PurchasingGrp = purchasingGrp;
    }

    public String getPromoSp() {
        return PromoSp;
    }

    public void setPromoSp(String promoSp) {
        PromoSp = promoSp;
    }

    public String getStandSp() {
        return StandSp;
    }

    public void setStandSp(String standSp) {
        StandSp = standSp;
    }

    public String getLevel() {
        return Level;
    }

    public void setLevel(String level) {
        Level = level;
    }

    public String getNodeId() {
        return NodeId;
    }

    public void setNodeId(String nodeId) {
        NodeId = nodeId;
    }

    public String getValidFrom() {
        return validFrom;
    }

    public void setValidFrom(String validFrom) {
        this.validFrom = validFrom;
    }

    public String getValidTo() {
        return validTo;
    }

    public void setValidTo(String validTo) {
        this.validTo = validTo;
    }

    public String getProcessStat() {
        return ProcessStat;
    }

    public void setProcessStat(String processStat) {
        ProcessStat = processStat;
    }

    public String getPromoDesc() {
        return PromoDesc;
    }

    public void setPromoDesc(String promoDesc) {
        PromoDesc = promoDesc;
    }

    @Override
    public String toString() {
        return "record{"
                + "PromotionID='" + PromotionId + '\''
                + ", ProductId='" + ProductId + '\''
                + ", ArticleDesc='" + ArticleDesc + '\''
                + ", PurchasingGrp='" + PurchasingGrp + '\''
                + ", PromoSP='" + PromoSp + '\''
                + ", StandSP='" + StandSp + '\''
                + ", Level='" + Level + '\''
                + ", NodeID='" + NodeId + '\''
                + ", validFrom='" + validFrom + '\''
                + ", validTo='" + validTo + '\''
                + ", ProcessStat='" + ProcessStat + '\''
                + ", PromoDesc='" + PromoDesc + '\''
                + '}';
    }


}
