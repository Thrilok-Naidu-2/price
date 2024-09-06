package com.marksandspencer.extractor.domain.kafka;

import com.fasterxml.jackson.annotation.JsonProperty;
import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;

import java.util.List;


public class PriceByCurrency {

    @JsonProperty
    private String currency;

    @JsonProperty
    private List<PriceInfo> vkp0PriceInfoList;

    @JsonProperty
    private List<PriceInfo> vka0PriceInfoList;

    @JsonProperty("mergedPriceInfoList")
    private List<PriceInfo> priceInfoList;

    @JsonProperty("deactivatedTprList")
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

    public List<PriceInfo> getVkp0PriceInfoList() {
        return vkp0PriceInfoList;
    }

    public void setVkp0PriceInfoList(List<PriceInfo> vkp0PriceInfoList) {
        this.vkp0PriceInfoList = vkp0PriceInfoList;
    }

    public List<PriceInfo> getVka0PriceInfoList() {
        return vka0PriceInfoList;
    }

    public void setVka0PriceInfoList(List<PriceInfo> vka0PriceInfoList) {
        this.vka0PriceInfoList = vka0PriceInfoList;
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