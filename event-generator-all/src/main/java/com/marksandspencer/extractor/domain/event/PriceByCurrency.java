package com.marksandspencer.extractor.domain.event;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;

import java.util.List;

@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonPropertyOrder({
        "currency",
        "priceInfoList"
        })

public class PriceByCurrency {

    @JsonProperty
    private String currency;

    @JsonProperty
    private List<PriceInfo> priceInfoList;

    @JsonProperty
    private List<PriceInfo> deactivatedTprList;

    public String getCurrency() {
        return currency;
    }

    public void setCurrency(String currency) {
        this.currency = currency;
    }

    public List<PriceInfo> getPriceInfoList() {
        return priceInfoList;
    }

    public void setPriceInfoList(final List<PriceInfo> priceInfoList) {
        this.priceInfoList = priceInfoList;
    }

    public List<PriceInfo> getDeactivatedTprList() {
        return deactivatedTprList;
    }

    public void setDeactivatedTprList(List<PriceInfo> deactivatedTprList) {
        this.deactivatedTprList = deactivatedTprList;
    }

    @Override
    public String toString() {
        return "PriceByCurrency{"
                + "currency='" + currency + '\''
                + "priceInfoList='" + priceInfoList + '\''
                + "deactivatedTprList='" + deactivatedTprList + '\''
                + '}';
    }

    @Override
    public boolean equals(final Object o) {
        if (this == o) {
            return true;
        }

        if (o == null || getClass() != o.getClass()) {
            return false;
        }

        final PriceByCurrency priceByCurrency = (PriceByCurrency) o;

        return new EqualsBuilder()
                .append(currency, priceByCurrency.currency)
                .append(priceInfoList, priceByCurrency.priceInfoList)
                .append(deactivatedTprList, priceByCurrency.deactivatedTprList)
                .isEquals();
    }


    @Override
    public int hashCode() {
        return new HashCodeBuilder(17, 37)
                .append(currency)
                .append(priceInfoList)
                .append(deactivatedTprList)
                .toHashCode();
    }
}