package com.marksandspencer.price.domain;

import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;

public class PriceForm {

    private String productId;

    private String siteNo;

    public String getProductId() {
        return productId;
    }

    public void setProductId(final String productId) {
        this.productId = productId;
    }

    public String getSiteNo() {
        return siteNo;
    }

    public void setSiteNo(final String siteNo) {
        this.siteNo = siteNo;
    }

    @Override
    public boolean equals(final Object o) {
        if (this == o) return true;

        if (o == null || getClass() != o.getClass()) return false;

        final PriceForm priceForm = (PriceForm) o;

        return new EqualsBuilder()
                .append(productId, priceForm.productId)
                .append(siteNo, priceForm.siteNo)
                .isEquals();
    }

    @Override
    public int hashCode() {
        return new HashCodeBuilder(17, 37)
                .append(productId)
                .append(siteNo)
                .toHashCode();
    }

    @Override
    public String toString() {
        return "PriceForm{"
                + "productId='" + productId + '\''
                + ", siteNo='" + siteNo + '\''
                + '}';
    }
}
