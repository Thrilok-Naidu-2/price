package com.marksandspencer.price.domain;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import com.fasterxml.jackson.annotation.JsonRootName;
import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;

import javax.xml.bind.annotation.XmlType;

/**
 * This class creates the price summary objects to go into the prices list.
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonPropertyOrder({
		"productId",
		"siteNo",
        "currency"
		})
@XmlType(propOrder = {
        "productId",
        "siteNo",
        "currency"
		})
@JsonRootName(value = "listing")
//@XmlRootElement(name = "listing")
public class PriceListing {

	@JsonProperty
	private String productId;

    @JsonProperty
    private String siteNo;

    @JsonProperty
    private String currency;

    public PriceListing() {
    }

    public PriceListing(final String productId, final String siteNo, final String currency) {
        this.productId = productId;
        this.siteNo = siteNo;
        this.currency = currency;
    }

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

    public String getCurrency() {
        return currency;
    }

    public void setCurrency(final String currency) {
        this.currency = currency;
    }

    @Override
    public boolean equals(final Object o) {
        if (this == o) return true;

        if (o == null || getClass() != o.getClass()) return false;

        final PriceListing that = (PriceListing) o;

        return new EqualsBuilder()
                .append(productId, that.productId)
                .append(siteNo, that.siteNo)
                .append(currency, that.currency)
                .isEquals();
    }

    @Override
    public int hashCode() {
        return new HashCodeBuilder(17, 37)
                .append(productId)
                .append(siteNo)
                .append(currency)
                .toHashCode();
    }

    @Override
    public String toString() {
        return "PriceListing{"
                + "productId='" + productId + '\''
                + ", siteNo='" + siteNo + '\''
                + ", currency='" + currency + '\''
                + '}';
    }
}
