package com.marksandspencer.price.domain;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import com.fasterxml.jackson.annotation.JsonRootName;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
import com.fasterxml.jackson.annotation.JsonTypeName;
import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;
import org.springframework.data.domain.PageImpl;

import javax.xml.bind.annotation.XmlRootElement;
import javax.xml.bind.annotation.XmlType;
import java.util.List;

@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonPropertyOrder( {
		"listing"
		})
@XmlType(propOrder = {
		"listing"
		})
@JsonRootName(value = "prices")
// the below two lines put a wrapper around the json
@JsonTypeInfo(use = JsonTypeInfo.Id.NAME, include = JsonTypeInfo.As.WRAPPER_OBJECT)
@JsonTypeName("prices")
@XmlRootElement(name = "prices")
public class PriceList {

	@JsonProperty("listing")
	private PageImpl<com.marksandspencer.price.domain.PriceListing> listing;

	public PriceList() {
	}

	public PriceList(final PageImpl<com.marksandspencer.price.domain.PriceListing> listing) {
		this.listing = listing;
	}

    public PageImpl<PriceListing> getListing() {
        return listing;
    }

    public void setListing(PageImpl<PriceListing> listing) {
        this.listing = listing;
    }

    @Override
    public boolean equals(final Object o) {
        if (this == o) return true;

        if (o == null || getClass() != o.getClass()) return false;

        final PriceList priceList = (PriceList) o;

        return new EqualsBuilder()
                .append(listing, priceList.listing)
                .isEquals();
    }

    @Override
    public int hashCode() {
        return new HashCodeBuilder(17, 37)
                .append(listing)
                .toHashCode();
    }

    @Override
    public String toString() {
        return "PriceList{"
                + "listing=" + listing
                + '}';
    }
}
