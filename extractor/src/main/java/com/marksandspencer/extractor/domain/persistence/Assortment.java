package com.marksandspencer.extractor.domain.persistence;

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
    private String filteredReason;

    @JsonProperty
    private  PriceEnums.AssortmentListType assortmentListType;

    public String getSiteNo() {
        return siteNo;
    }

    public void setSiteNo(String siteNo) {
        this.siteNo = siteNo;
    }

    public String getNodeId() {
        return nodeId;
    }

    public void setNodeId(String nodeId) {
        this.nodeId = nodeId;
    }

    public String getArticleNo() {
        return articleNo;
    }

    public void setArticleNo(String articleNo) {
        this.articleNo = articleNo;
    }

    public PriceEnums.AssortmentListType getAssortmentListType() {
        return assortmentListType;
    }

    public void setAssortmentListType(PriceEnums.AssortmentListType assortmentListType) {
        this.assortmentListType = assortmentListType;
    }

    public String getFilteredReason() {
        return filteredReason;
    }

    public void setFilteredReason(String filteredReason) {
        this.filteredReason = filteredReason;
    }

    @Override
    public String toString() {
        return "Assortment{"
                + "siteNo='" + siteNo + '\''
                + "nodeId='" + nodeId + '\''
                + "articleNo='" + articleNo + '\''
                + "assortmentListType" + assortmentListType + '\''
                + "filteredReason='" + filteredReason + '\''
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
                .append(nodeId, assortment.nodeId)
                .append(articleNo, assortment.articleNo)
                .append(assortmentListType, assortment.assortmentListType)
                .append(filteredReason, assortment.filteredReason)
                .isEquals();
    }

    @Override
    public int hashCode() {
        return new HashCodeBuilder(17, 37)
                .append(siteNo)
                .append(nodeId)
                .append(articleNo)
                .append(assortmentListType)
                .append(filteredReason)
                .toHashCode();
    }
}
