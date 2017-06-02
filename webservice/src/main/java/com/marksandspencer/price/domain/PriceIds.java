package com.marksandspencer.price.domain;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;

import javax.xml.bind.annotation.XmlRootElement;
import javax.xml.bind.annotation.XmlType;
import java.util.List;

@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonPropertyOrder({
        "priceId"
        })
@XmlType(propOrder = {
        "priceId"
        })
@XmlRootElement(name = "prices")
public class PriceIds {

    @JsonProperty("priceId")
    private List<String> priceId;

    public List<String> getPriceId() {
        return priceId;
    }

    public void setPriceId(final List<String> priceId) {
        this.priceId = priceId;
    }

    @Override
    public boolean equals(final Object o) {
        if (this == o) return true;

        if (o == null || getClass() != o.getClass()) return false;

        final PriceIds priceIds = (PriceIds) o;

        return new EqualsBuilder()
                .append(priceId, priceIds.priceId)
                .isEquals();
    }

    @Override
    public int hashCode() {
        return new HashCodeBuilder(17, 37)
                .append(priceId)
                .toHashCode();
    }

    @Override
    public String toString() {
        return "PriceIds{"
                + "priceId=" + priceId
                + '}';
    }
}
