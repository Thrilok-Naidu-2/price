package com.marksandspencer.extractor.domain.persistence;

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

    @JsonProperty
    private List<PriceInfo> mergedPriceInfoList;

    @JsonProperty
    private List<PriceInfo> deactivatedTprList;


    public String getCurrency() {
        return currency;
    }

    public void setCurrency(String currency) {
        this.currency = currency;
    }

    public List<PriceInfo> getVka0PriceInfoList() {
        return vka0PriceInfoList;
    }

    public void setVka0PriceInfoList(final List<PriceInfo> vka0PriceInfoList) {
        this.vka0PriceInfoList = vka0PriceInfoList;
    }

    public List<PriceInfo> getVkp0PriceInfoList() {
        return vkp0PriceInfoList;
    }

    public void setVkp0PriceInfoList(final List<PriceInfo> vkp0PriceInfoList) {
        this.vkp0PriceInfoList = vkp0PriceInfoList;
    }

    public List<PriceInfo> getMergedPriceInfoList() {
        return mergedPriceInfoList;
    }

    public void setMergedPriceInfoList(final List<PriceInfo> mergedPriceInfoList) {
        this.mergedPriceInfoList = mergedPriceInfoList;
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
                + "vkp0PriceInfoList='" + vkp0PriceInfoList + '\''
                + "vka0PriceInfoList='" + vka0PriceInfoList + '\''
                + "mergedPriceInfoList='" + mergedPriceInfoList + '\''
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
                .append(vkp0PriceInfoList, priceByCurrency.vkp0PriceInfoList)
                .append(vka0PriceInfoList, priceByCurrency.vka0PriceInfoList)
                .append(mergedPriceInfoList, priceByCurrency.mergedPriceInfoList)
                .append(deactivatedTprList, priceByCurrency.deactivatedTprList)
                .isEquals();
    }


    @Override
    public int hashCode() {
        return new HashCodeBuilder(17, 37)
                .append(currency)
                .append(vkp0PriceInfoList)
                .append(vka0PriceInfoList)
                .append(mergedPriceInfoList)
                .append(deactivatedTprList)
                .toHashCode();
    }
}