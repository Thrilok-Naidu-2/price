package com.marksandspencer.price.domain;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import com.fasterxml.jackson.annotation.JsonRootName;

import javax.xml.bind.annotation.XmlType;

/**
 * This class creates the product summary objects to go into the products list.
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonPropertyOrder({
		"priceId",
		"priceDescription",
        "priceType"
		})
@XmlType(propOrder = {
        "priceId",
        "priceDescription",
        "priceType"
		})
@JsonRootName(value = "listing")
//@XmlRootElement(name = "listing")
public class PriceListing {

	@JsonProperty
	private String priceId;

	@JsonProperty
	private String priceDescription;

    @JsonProperty
    private String priceType;

	public PriceListing() {
	}

    public PriceListing(String priceId, String priceDescription, String priceType) {
        this.priceId = priceId;
        this.priceDescription = priceDescription;
        this.priceType = priceType;
    }

    public String getPriceId() {
        return priceId;
    }

    public void setPriceId(String priceId) {
        this.priceId = priceId;
    }

    public String getPriceDescription() {
        return priceDescription;
    }

    public void setPriceDescription(String priceDescription) {
        this.priceDescription = priceDescription;
    }

    public String getPriceType() {
        return priceType;
    }

    public void setPriceType(String priceType) {
        this.priceType = priceType;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;

        PriceListing that = (PriceListing) o;

        if (getPriceId() != null ? !getPriceId().equals(that.getPriceId()) : that.getPriceId() != null) return false;
        if (getPriceDescription() != null ? !getPriceDescription().equals(that.getPriceDescription()) : that.getPriceDescription() != null) return false;
        return getPriceType() != null ? getPriceType().equals(that.getPriceType()) : that.getPriceType() == null;
    }

    @Override
    public int hashCode() {
        int result = getPriceId() != null ? getPriceId().hashCode() : 0;
        result = 31 * result + (getPriceDescription() != null ? getPriceDescription().hashCode() : 0);
        result = 31 * result + (getPriceType() != null ? getPriceType().hashCode() : 0);
        return result;
    }

    @Override
    public String toString() {
        return "PriceListing{" +
                "priceId='" + priceId + '\'' +
                ", priceDescription='" + priceDescription + '\'' +
                ", priceType='" + priceType + '\'' +
                '}';
    }
}
