package com.marksandspencer.price.domain;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;
import org.springframework.data.annotation.Id;

import org.springframework.data.annotation.Transient;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;

import javax.xml.bind.annotation.XmlRootElement;
import javax.xml.bind.annotation.XmlType;
import java.util.List;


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
    private String articleNo;

    @Transient
    public String siteNo;

    @JsonProperty
    private List<PriceInfo> priceInfoList;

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

    public String getArticleNo() {
        return articleNo;
    }

    public void setArticleNo(String articleNo) {
        this.articleNo = articleNo;
    }

    public String getSiteNo() {
        return siteNo;
    }

    public void setSiteNo(String siteNo) {
        this.siteNo = siteNo;
    }

    public List<PriceInfo> getPriceInfoList() {
        return priceInfoList;
    }

    public void setPriceInfoList(List<PriceInfo> priceInfoList) {
        this.priceInfoList = priceInfoList;
    }

    @Override
    public boolean equals(final Object o) {
        if (this == o) return true;

        if (o == null || getClass() != o.getClass()) return false;

        final Price price = (Price) o;

        return new EqualsBuilder()
                .append(priceId, price.priceId)
                .append(articleNo, price.articleNo)
                .append(siteNo, price.siteNo)
                .append(priceInfoList, price.priceInfoList)
                .append(priceType, price.priceType)
                .append(priceDescription, price.priceDescription)
                .isEquals();
    }

    @Override
    public int hashCode() {
        return new HashCodeBuilder(17, 37)
                .append(priceId)
                .append(articleNo)
                .append(siteNo)
                .append(priceInfoList)
                .append(priceType)
                .append(priceDescription)
                .toHashCode();
    }

    @Override
    public String toString() {
        return "Price{"
                + "priceId='" + priceId + '\''
                + ", articleNo='" + articleNo + '\''
                + ", siteNo='" + siteNo + '\''
                + ", priceInfoList=" + priceInfoList
                + ", priceType='" + priceType + '\''
                + ", priceDescription='" + priceDescription + '\''
                + '}';
    }
}
