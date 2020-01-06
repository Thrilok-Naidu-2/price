package com.marksandspencer.extractor.domain.persistence;

import com.fasterxml.jackson.annotation.JsonProperty;
import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;


public class Assortment {

    @JsonProperty
    private String siteNo;

    @JsonProperty
    private String articleNo;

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

    @Override
    public String toString() {
        return "Assortment{"
                + "siteNo='" + siteNo + '\''
                + "articleNo='" + articleNo + '\''
                + '}';
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Assortment assortment = (Assortment) o;
        return new EqualsBuilder()
                .append(siteNo, assortment.siteNo)
                .append(articleNo, assortment.articleNo)
                .isEquals();
    }

    @Override
    public int hashCode() {
        return new HashCodeBuilder(17, 37)
                .append(siteNo)
                .append(articleNo)
                .toHashCode();
    }
}
