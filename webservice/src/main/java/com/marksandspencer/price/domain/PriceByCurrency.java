package com.marksandspencer.price.domain;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import io.swagger.v3.oas.annotations.media.Schema;
import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;
import org.springframework.data.mongodb.core.mapping.Field;

import java.util.List;


@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonPropertyOrder({
        "currency",
        "priceInfoList"

        })
public class PriceByCurrency {

    @JsonProperty
    @Field("currency")
    @Schema(description = "ISO currency definitions 3 digit. This is taken from the I0020 AssortmentList/UoM/UoMCondition/UoMConditionValue/CurrencyKey or I0165 Pricing/Article/UOM/Promotion/Price/CurrencyCode")
    private String currency;

    @JsonProperty
    @Field("mergedPriceInfoList")
    @Schema(description = "Used to define price status, value in given currency for retail, wholesale and selling price. There can be multiple conditionTypes and dates for a record - e.g. VKP0 and VKA0, price. The UoM of the records to be considered is defined by where the productID "
            + "in the product service cache defines catchweightType = Catchweight' then KGM, else I0020 AssortmentList/BaseUoM or I0165 Pricing/Article/BaseUOM. This derived UoM value is used to selectthe records in case multiple UoMs are present")
    private List<PriceInfo> priceInfoList;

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


    @Override
    public String toString() {
        return "PriceByCurrency{"
                + "currency='" + currency + '\''
                + "priceInfoList='" + priceInfoList + '\''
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