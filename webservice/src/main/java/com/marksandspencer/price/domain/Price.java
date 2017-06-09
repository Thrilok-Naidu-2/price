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

@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonPropertyOrder({
        "productId",
        "siteNo",
        "priceInfoList",
		})
@XmlType(propOrder = {
        "productId",
        "siteNo",
        "priceInfoList"
		})
@XmlRootElement(name = "price")
@Document(collection = "Price")
public class Price {

	@JsonProperty
	@Id
    @Field(value = "_id")
    private String productId;

    @JsonProperty
    @Field(value = "siteNo")
    private String siteNo;

    @JsonProperty
    @Field(value = "priceHierarchy")
    private PriceHierarchy priceHierarchy;

    @JsonProperty
    @Field(value = "priceInfoList")
    private List<PriceInfo> priceInfoList;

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

    public List<PriceInfo> getPriceInfoList() {
        return priceInfoList;
    }

    public void setPriceInfoList(final List<PriceInfo> priceInfoList) {
        this.priceInfoList = priceInfoList;
    }

    @Override
    public boolean equals(final Object o) {
        if (this == o) return true;

        if (o == null || getClass() != o.getClass()) return false;

        final Price price = (Price) o;

        return new EqualsBuilder()
                .append(productId, price.productId)
                .append(siteNo, price.siteNo)
                .append(priceInfoList, price.priceInfoList)
                .isEquals();
    }

    @Override
    public int hashCode() {
        return new HashCodeBuilder(17, 37)
                .append(productId)
                .append(siteNo)
                .append(priceInfoList)
                .toHashCode();
    }

    @Override
    public String toString() {
        return "Price{"
                + "productId='" + productId + '\''
                + ", siteNo='" + siteNo + '\''
                + ", priceInfoList=" + priceInfoList
                + '}';
    }
}
