package com.marksandspencer.price.domain;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import org.springframework.data.annotation.Id;

import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;

import javax.xml.bind.annotation.XmlRootElement;
import javax.xml.bind.annotation.XmlType;


/**
 * This class holds the full details of the product objects.
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonPropertyOrder({
        "productId",
        "priceType",
        "priceDescription"
		})
@XmlType(propOrder = {
        "productId",
        "priceType",
        "priceDescription"
		})
@XmlRootElement(name = "product")
/*
 The @Field annotations are the field names in the Mongo database we want to interact with.
 */
// This is the annotation for MongoDB
@Document(collection = "Price")
public class Price {

	@JsonProperty
	@Id
    @Field(value = "_id")
	private String pricetId;

	@JsonProperty
    @Field(value = "priceType")
	private String priceType;

    @JsonProperty
    @Field(value = "priceDescription")
    private String priceDescription;

    public String getPricetId() {
        return pricetId;
    }

    public void setPricetId(String pricetId) {
        this.pricetId = pricetId;
    }

    public String getPriceType() {
        return priceType;
    }

    public void setPriceType(String priceType) {
        this.priceType = priceType;
    }

    public String getPriceDescription() {
        return priceDescription;
    }

    public void setPriceDescription(String priceDescription) {
        this.priceDescription = priceDescription;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;

        Price price = (Price) o;

        if (getPricetId() != null ? !getPricetId().equals(price.getPricetId()) : price.getPricetId() != null) return false;
        if (getPriceType() != null ? !getPriceType().equals(price.getPriceType()) : price.getPriceType() != null) return false;
        return getPriceDescription() != null ? getPriceDescription().equals(price.getPriceDescription()) : price.getPriceDescription() == null;
    }

    @Override
    public int hashCode() {
        int result = getPricetId() != null ? getPricetId().hashCode() : 0;
        result = 31 * result + (getPriceType() != null ? getPriceType().hashCode() : 0);
        result = 31 * result + (getPriceDescription() != null ? getPriceDescription().hashCode() : 0);
        return result;
    }

    @Override
    public String toString() {
        return "Price{" +
                "pricetId='" + pricetId + '\'' +
                ", priceType='" + priceType + '\'' +
                ", priceDescription='" + priceDescription + '\'' +
                '}';
    }
}
