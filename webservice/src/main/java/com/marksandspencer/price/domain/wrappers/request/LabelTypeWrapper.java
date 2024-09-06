package com.marksandspencer.price.domain.wrappers.request;


import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import jakarta.xml.bind.annotation.XmlRootElement;
import jakarta.xml.bind.annotation.XmlType;
import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;

@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonPropertyOrder({
        "labelType"
        })
@XmlType(propOrder = {
        "labelType"
        })
@XmlRootElement(name = "labelType")
public class LabelTypeWrapper {
    @JsonProperty("labelType")
    private String labelType;

    public String getLabelType() {
        return labelType;
    }

    public void setLabelType(final String labelType) {
        this.labelType = labelType;
    }

    @Override
    public boolean equals(final Object o) {
        if (this == o) {
            return true;
        }

        if (o == null || getClass() != o.getClass()) {
            return false;
        }

        final LabelTypeWrapper that = (LabelTypeWrapper) o;

        return new EqualsBuilder()
                .append(labelType, that.labelType)
                .isEquals();
    }

    @Override
    public int hashCode() {
        return new HashCodeBuilder(17, 37)
                .append(labelType)
                .toHashCode();
    }

    @Override
    public String toString() {
        return "LabelTypeWrapper{"
                + "labelType="
                + labelType
                + '}';
    }
}