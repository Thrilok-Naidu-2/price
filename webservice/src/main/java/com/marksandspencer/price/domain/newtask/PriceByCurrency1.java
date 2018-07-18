package com.marksandspencer.price.domain.newtask;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import com.marksandspencer.price.domain.PriceInfo;
import org.springframework.data.mongodb.core.mapping.Field;
import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;

import java.util.List;


@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonPropertyOrder({
        "currency",
        "priceInfoList"
})
public class PriceByCurrency1 {

    @JsonProperty
    @Field("currency")
    private String currency;

    @JsonProperty
    @Field("vkp0PriceInfoList")
    private List<com.marksandspencer.price.domain.newtask.PriceInfo> vkp0PriceInfoList;

    @JsonProperty
    @Field("vka0PriceInfoList")
    private List<com.marksandspencer.price.domain.newtask.PriceInfo> vka0PriceInfoList;

    @JsonProperty
    @Field("mergedPriceInfoList")
    private List<com.marksandspencer.price.domain.newtask.PriceInfo> priceInfoList;

    public String getCurrency() {
        return currency;
    }

    public void setCurrency(String currency) {
        this.currency = currency;
    }

    public List<com.marksandspencer.price.domain.newtask.PriceInfo> getPriceInfoList() {
        return priceInfoList;
    }

    public void setPriceInfoList(final List<com.marksandspencer.price.domain.newtask.PriceInfo> priceInfoList) {
        this.priceInfoList = priceInfoList;
    }


    @Override
    public String toString() {
        return "PriceByCurrency{"
                + "currency='" + currency + '\''
                + "priceInfoList='" + priceInfoList + '\''
                + '}';
    }

    @Override
    public boolean equals(final Object o) {
        if (this == o) return true;

        if (o == null || getClass() != o.getClass()) return false;

        final PriceByCurrency1 priceByCurrency = (PriceByCurrency1) o;

        return new EqualsBuilder()
                .append(currency, priceByCurrency.currency)
                .append(priceInfoList, priceByCurrency.priceInfoList)
                .isEquals();
    }


    @Override
    public int hashCode() {
        return new HashCodeBuilder(17, 37)
                .append(currency)
                .append(priceInfoList)
                .toHashCode();
    }
}