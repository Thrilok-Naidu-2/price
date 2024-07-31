package com.marksandspencer.extractor.domain.kafka;


import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import jakarta.validation.constraints.NotNull;



@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonPropertyOrder({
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

public class Record {

    @JsonProperty("PromotionID")
    @NotNull
    public String promotionId;

    @JsonProperty("ProductId")
    @NotNull
    public String productId;

    @JsonProperty("Articledesc")
    @NotNull
    public String articleDesc;

    @JsonProperty("Purchasinggrp")
    @NotNull
    public String purchasingGrp;

    @JsonProperty("Promo.SP")
    @NotNull
    public String promoSp;

    @JsonProperty("Stand.SP")
    @NotNull
    public String standSp;

    @JsonProperty("Level")
    @NotNull
    public String level;

    @JsonProperty("NodeID")
    @NotNull
    public String nodeId;

    @JsonProperty("validFrom")
    @NotNull
    public String validFrom;

    @JsonProperty("validTo")
    @NotNull
    public String validTo;

    @JsonProperty("Processstat")
    @NotNull
    public String processStat;

    @JsonProperty("Promo.Desc")
    @NotNull
    public String promoDesc;

    public String getPromotionId() {
        return promotionId;
    }

    public void setPromotionId(String promotionId) {
        promotionId = promotionId;
    }

    public String getProductId() {
        return productId;
    }

    public void setProductId(String productId) {
        productId = productId;
    }

    public String getArticleDesc() {
        return articleDesc;
    }

    public void setArticleDesc(String articleDesc) {
        articleDesc = articleDesc;
    }

    public String getPurchasingGrp() {
        return purchasingGrp;
    }

    public void setPurchasingGrp(String purchasingGrp) {
        purchasingGrp = purchasingGrp;
    }

    public String getPromoSp() {
        return promoSp;
    }

    public void setPromoSp(String promoSp) {
        promoSp = promoSp;
    }

    public String getStandSp() {
        return standSp;
    }

    public void setStandSp(String standSp) {
        standSp = standSp;
    }

    public String getLevel() {
        return level;
    }

    public void setLevel(String level) {
        level = level;
    }

    public String getNodeId() {
        return nodeId;
    }

    public void setNodeId(String nodeId) {
        nodeId = nodeId;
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
        return processStat;
    }

    public void setProcessStat(String processStat) {
        processStat = processStat;
    }

    public String getPromoDesc() {
        return promoDesc;
    }

    public void setPromoDesc(String promoDesc) {
        promoDesc = promoDesc;
    }

    @Override
    public String toString() {
        return "record{"
                + "PromotionID='" + promotionId + '\''
                + ", ProductId='" + productId + '\''
                + ", ArticleDesc='" + articleDesc + '\''
                + ", PurchasingGrp='" + purchasingGrp + '\''
                + ", PromoSP='" + promoSp + '\''
                + ", StandSP='" + standSp + '\''
                + ", Level='" + level + '\''
                + ", NodeID='" + nodeId + '\''
                + ", validFrom='" + validFrom + '\''
                + ", validTo='" + validTo + '\''
                + ", ProcessStat='" + processStat + '\''
                + ", PromoDesc='" + promoDesc + '\''
                + '}';
    }


}
