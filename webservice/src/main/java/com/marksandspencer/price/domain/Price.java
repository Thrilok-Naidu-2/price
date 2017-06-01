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
import java.util.List;

/**
 * This class holds the full details of the price objects.
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonPropertyOrder({
        "articleNo",
        "siteNo",
        "priceDescription",
        "priceType",
        "priceHierarchy",
        "priceInfoList",
		})
@XmlType(propOrder = {
        "articleNo",
        "siteNo",
        "priceDescription",
        "priceType",
        "priceHierarchy",
        "priceInfoList"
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
    private String articleNo;

    @JsonProperty
    @Field(value = "siteNo")
    private String siteNo;

    @JsonProperty
    @Field(value = "priceInfoList")
    private List<PriceInfo> priceInfoList;

    @JsonProperty
    @Field(value = "priceHierarchy")
    private PriceHierarchy priceHierarchy;

	@JsonProperty
    @Field(value = "priceType")
	private String priceType;

    @JsonProperty
    @Field(value = "priceDescription")
    private String priceDescription;

    public String getArticleNo() {
        return articleNo;
    }

    public void setArticleNo(final String articleNo) {
        this.articleNo = articleNo;
    }

    public String getSiteNo() {
        return siteNo;
    }

    public void setSiteNo(final String siteNo) {
        this.siteNo = siteNo;
    }

    public List<PriceInfo> getPriceInfoList() {
        return priceInfoList;
    }

    public void setPriceInfoList(final List<PriceInfo> priceInfoList) {
        this.priceInfoList = priceInfoList;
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

    public PriceHierarchy getPriceHierarchy() {
        return priceHierarchy;
    }

    public void setPriceHierarchy(final PriceHierarchy priceHierarchy) {
        this.priceHierarchy = priceHierarchy;
    }

    @Override
    public boolean equals(final Object o) {
        if (this == o) return true;

        if (o == null || getClass() != o.getClass()) return false;

        final Price price = (Price) o;

        return new EqualsBuilder()
                .append(articleNo, price.articleNo)
                .append(siteNo, price.siteNo)
                .append(priceInfoList, price.priceInfoList)
                .append(priceHierarchy, price.priceHierarchy)
                .append(priceType, price.priceType)
                .append(priceDescription, price.priceDescription)
                .isEquals();
    }

    @Override
    public int hashCode() {
        return new HashCodeBuilder(17, 37)
                .append(articleNo)
                .append(siteNo)
                .append(priceInfoList)
                .append(priceHierarchy)
                .append(priceType)
                .append(priceDescription)
                .toHashCode();
    }

    @Override
    public String toString() {
        return "Price{"
                + "articleNo='" + articleNo + '\''
                + ", siteNo='" + siteNo + '\''
                + ", priceInfoList=" + priceInfoList
                + ", priceHierarchy=" + priceHierarchy
                + ", priceType='" + priceType + '\''
                + ", priceDescription='" + priceDescription + '\''
                + '}';
    }
}
