package com.marksandspencer.extractor.domain.kafka;


import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyDescription;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import lombok.*;

import javax.validation.constraints.NotNull;
import java.util.Objects;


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
    public String PromotionID;

    @JsonProperty("ProductId")
    @JsonPropertyDescription("")
    @NotNull
    public String ProductId;

    @JsonProperty("ArticleDesc")
    @JsonPropertyDescription("")
    @NotNull
    public String ArticleDesc;

    @JsonProperty("PurchasingGrp")
    @JsonPropertyDescription("")
    @NotNull
    public String PurchasingGrp;

    @JsonProperty("PromoSP")
    @JsonPropertyDescription("")
    @NotNull
    public String PromoSP;

    @JsonProperty("StandSP")
    @JsonPropertyDescription("")
    @NotNull
    public String StandSP;

    @JsonProperty("Level")
    @JsonPropertyDescription("")
    @NotNull
    public String Level;

    @JsonProperty("NodeID")
    @JsonPropertyDescription("")
    @NotNull
    public String NodeID;

    @JsonProperty("validFrom")
    @JsonPropertyDescription("")
    @NotNull
    public String validFrom;

    @JsonProperty("validTo")
    @JsonPropertyDescription("")
    @NotNull
    public String validTo;

    @JsonProperty("ProcessStat")
    @JsonPropertyDescription("")
    @NotNull
    public String ProcessStat;

    @JsonProperty("PromoDesc")
    @JsonPropertyDescription("")
    @NotNull
    public String PromoDesc;

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Record)) {
            return false;
        }
        Record record = (Record) o;

        return Objects.equals(getPromotionID(), record.getPromotionID()) && Objects.equals(getProductId(), record.getProductId()) && Objects.equals(getArticleDesc(), record.getArticleDesc()) && Objects.equals(getPurchasingGrp(), record.getPurchasingGrp()) && Objects.equals(getPromoSP(), record.getPromoSP()) && Objects.equals(getStandSP(), record.getStandSP()) && Objects.equals(getLevel(), record.getLevel()) && Objects.equals(getNodeID(), record.getNodeID()) && Objects.equals(getValidFrom(), record.getValidFrom()) && Objects.equals(getValidTo(), record.getValidTo()) && Objects.equals(getProcessStat(), record.getProcessStat()) && Objects.equals(getPromoDesc(), record.getPromoDesc());
    }

    @Override
    public int hashCode() {
        return Objects.hash(getPromotionID(), getProductId(), getArticleDesc(), getPurchasingGrp(), getPromoSP(), getStandSP(), getLevel(), getNodeID(), getValidFrom(), getValidTo(), getProcessStat(), getPromoDesc());
    }

    @Override
    public String toString() {
        return "record{" +
                "PromotionID='" + PromotionID + '\'' +
                ", ProductId='" + ProductId + '\'' +
                ", ArticleDesc='" + ArticleDesc + '\'' +
                ", PurchasingGrp='" + PurchasingGrp + '\'' +
                ", PromoSP='" + PromoSP + '\'' +
                ", StandSP='" + StandSP + '\'' +
                ", Level='" + Level + '\'' +
                ", NodeID='" + NodeID + '\'' +
                ", validFrom='" + validFrom + '\'' +
                ", validTo='" + validTo + '\'' +
                ", ProcessStat='" + ProcessStat + '\'' +
                ", PromoDesc='" + PromoDesc + '\'' +
                '}';
    }
}
