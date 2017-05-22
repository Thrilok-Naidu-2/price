package com.marksandspencer.price.domain;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;
import org.springframework.data.annotation.Id;

import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;

import javax.xml.bind.annotation.XmlRootElement;
import javax.xml.bind.annotation.XmlType;


/**
 * This class holds the full details of the price objects.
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
@XmlRootElement(name = "price")
/*
 The @Field annotations are the field names in the Mongo database we want to interact with.
 */
// This is the annotation for MongoDB
@Document(collection = "Price")
public class Price {

	@JsonProperty
	@Id
    @Field(value = "_id")
	private String priceId;

	@JsonProperty
    @Field(value = "priceType")
	private String priceType;

    @JsonProperty
    @Field(value = "priceDescription")
    private String priceDescription;

    public String getPriceId() {
        return priceId;
    }

    public void setPriceId(final String priceId) {
        this.priceId = priceId;
    }

    public String getPriceType() {
        return priceType;
    }

    public void setPriceType(final String priceType) {
        this.priceType = priceType;
    }

    public String getPriceDescription() {
        return priceDescription;
    }

    public void setPriceDescription(final String priceDescription) {
        this.priceDescription = priceDescription;
    }

    @Override
    public boolean equals(final Object o) {
        if (this == o) return true;

        if (o == null || getClass() != o.getClass()) return false;

        final Price price = (Price) o;

        return new EqualsBuilder()
                .append(priceId, price.priceId)
                .append(priceType, price.priceType)
                .append(priceDescription, price.priceDescription)
                .isEquals();
    }

    @Override
    public int hashCode() {
        return new HashCodeBuilder(17, 37)
                .append(priceId)
                .append(priceType)
                .append(priceDescription)
                .toHashCode();
    }

    @Override
    public String toString() {
        return "Price{"
                + "priceId='" + priceId + '\''
                + ", priceType='" + priceType + '\''
                + ", priceDescription='" + priceDescription + '\''
                + '}';
    }
}
