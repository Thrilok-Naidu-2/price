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
		"articleNo",
		"priceDescription",
        "priceType"
		})
@XmlType(propOrder = {
        "articleNo",
        "priceDescription",
        "priceType"
		})
@JsonRootName(value = "listing")
//@XmlRootElement(name = "listing")
public class PriceListing {

	@JsonProperty
	private String articleNo;

	@JsonProperty
	private String priceDescription;

    @JsonProperty
    private String priceType;

	public PriceListing() {
	}

    public PriceListing(final String articleNo, final String priceDescription, final String priceType) {
        this.articleNo = articleNo;
        this.priceDescription = priceDescription;
        this.priceType = priceType;
    }

    public String getArticleNo() {
        return articleNo;
    }

    public void setArticleNo(final String articleNo) {
        this.articleNo = articleNo;
    }

    public String getPriceDescription() {
        return priceDescription;
    }

    public void setPriceDescription(final String priceDescription) {
        this.priceDescription = priceDescription;
    }

    public String getPriceType() {
        return priceType;
    }

    public void setPriceType(final String priceType) {
        this.priceType = priceType;
    }

    @Override
    public boolean equals(final Object o) {
        if (this == o) return true;

        if (o == null || getClass() != o.getClass()) return false;

        final PriceListing that = (PriceListing) o;

        return new EqualsBuilder()
                .append(articleNo, that.articleNo)
                .append(priceDescription, that.priceDescription)
                .append(priceType, that.priceType)
                .isEquals();
    }

    @Override
    public int hashCode() {
        return new HashCodeBuilder(17, 37)
                .append(articleNo)
                .append(priceDescription)
                .append(priceType)
                .toHashCode();
    }

    @Override
    public String toString() {
        return "PriceListing{"
                + "priceId='" + articleNo + '\''
                + ", priceDescription='" + priceDescription + '\''
                + ", priceType='" + priceType + '\''
                + '}';
    }
}
