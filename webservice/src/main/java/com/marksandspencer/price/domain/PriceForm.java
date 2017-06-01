package com.marksandspencer.price.domain;

import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;

public class PriceForm {

    private String articleNo;

    private String priceDescription;

    private String priceType;

    public String getArticleNo() {
        return articleNo;
    }

    public void setArticleNo(final String articleNo) {
        this.articleNo = articleNo;
    }

    public String getPriceDescription() {
        return priceDescription;
    }

    public void setPriceDescription(final String priceDescription) {
        this.priceDescription = priceDescription;
    }

    public String getPriceType() {
        return priceType;
    }

    public void setPriceType(final String priceType) {
        this.priceType = priceType;
    }

    @Override
    public boolean equals(final Object o) {
        if (this == o) return true;

        if (o == null || getClass() != o.getClass()) return false;

        final PriceForm priceForm = (PriceForm) o;

        return new EqualsBuilder()
                .append(articleNo, priceForm.articleNo)
                .append(priceDescription, priceForm.priceDescription)
                .append(priceType, priceForm.priceType)
                .isEquals();
    }

    @Override
    public int hashCode() {
        return new HashCodeBuilder(17, 37)
                .append(articleNo)
                .append(priceDescription)
                .append(priceType)
                .toHashCode();
    }

    @Override
    public String toString() {
        return "PriceForm{"
                + "articleNo='" + articleNo + '\''
                + ", priceDescription='" + priceDescription + '\''
                + ", priceType='" + priceType + '\''
                + '}';
    }
}
