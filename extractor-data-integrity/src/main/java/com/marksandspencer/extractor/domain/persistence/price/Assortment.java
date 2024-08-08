package com.marksandspencer.extractor.domain.persistence.price;

import com.fasterxml.jackson.annotation.JsonProperty;
import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;


public class Assortment {

    @JsonProperty
    private String siteNo;

    @JsonProperty
    private String nodeId;

    @JsonProperty
    private String articleNo;

    @JsonProperty
    private PriceEnums.AssortmentListType assortmentListType;

    @JsonProperty
    private String assortmentListChangeIndicator;

    @JsonProperty
    private String filteredReason;

    public String getSiteNo() {
        return siteNo;
    }

    public void setSiteNo(String siteNo) {
        this.siteNo = siteNo;
    }

    public String getArticleNo() {
        return articleNo;
    }

    public void setArticleNo(String articleNo) {
        this.articleNo = articleNo;
    }

    public String getAssortmentListChangeIndicator() {
        return assortmentListChangeIndicator;
    }

    public void setAssortmentListChangeIndicator(String assortmentListChangeIndicator) {
        this.assortmentListChangeIndicator = assortmentListChangeIndicator;
    }

    public String getNodeId() {
        return nodeId;
    }

    public void setNodeId(String nodeId) {
        this.nodeId = nodeId;
    }

    public String getFilteredReason() {
        return filteredReason;
    }

    public void setFilteredReason(String filteredReason) {
        this.filteredReason = filteredReason;
    }

    public PriceEnums.AssortmentListType getAssortmentListType() {
        return assortmentListType;
    }

    public void setAssortmentListType(PriceEnums.AssortmentListType assortmentListType) {
        this.assortmentListType = assortmentListType;
    }

    @Override
    public String toString() {
        return "Assortment{"
                + "siteNo='" + siteNo + '\''
                + "articleNo='" + articleNo + '\''
                + "assortmentListType='" + assortmentListType + '\''
                + "assortmentListChangeIndicator='" + assortmentListChangeIndicator + '\''
                + "filteredReason='" + filteredReason + '\''
                + "nodeId='" + nodeId + '\''
                + '}';
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        Assortment assortment = (Assortment) o;
        return new EqualsBuilder()
                .append(siteNo, assortment.siteNo)
                .append(articleNo, assortment.articleNo)
                .append(assortmentListType, assortment.assortmentListType)
                .append(assortmentListChangeIndicator, assortment.assortmentListChangeIndicator)
                .append(filteredReason, assortment.filteredReason)
                .append(nodeId, assortment.nodeId)
                .isEquals();
    }

    @Override
    public int hashCode() {
        return new HashCodeBuilder(17, 37)
                .append(siteNo)
                .append(articleNo)
                .append(assortmentListType)
                .append(assortmentListChangeIndicator)
                .append(filteredReason)
                .append(nodeId)
                .toHashCode();
    }
}
