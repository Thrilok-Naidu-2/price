package com.marksandspencer.extractor.domain.kafka;

import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;
import org.apache.commons.lang3.builder.ToStringBuilder;

public class EventMessage {

    private String productId;

    private String labelType;

    public EventMessage() {

    }

    public EventMessage(final String productId, final String labelType) {
        this.productId = productId;
        this.labelType = labelType;
    }

    public String getProductId() {
        return productId;
    }

    public void setProductId(final String productId) {
        this.productId = productId;
    }

    public String getLabelType() {
        return labelType;
    }

    public void setLabelType(final String labelType) {
        this.labelType = labelType;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;

        if (o == null || getClass() != o.getClass()) return false;

        EventMessage that = (EventMessage) o;

        return new EqualsBuilder()
                .append(productId, that.productId)
                .append(labelType, that.labelType)
                .isEquals();
    }

    @Override
    public int hashCode() {
        return new HashCodeBuilder(17, 37)
                .append(productId)
                .append(labelType)
                .toHashCode();
    }

    @Override
    public String toString() {
        return new ToStringBuilder(this)
                .append("productId", productId)
                .append("labelType", labelType)
                .toString();
    }
}
