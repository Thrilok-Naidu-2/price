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
        "level",
        "nodeId",
        "priceByUnitOfPriceList",
        })
public class PriceHierarchy {

    @JsonProperty
    @Field(value = "level")
    @Schema(description = "Location where the price is active - store/website, PriceList or Sales Org. This is based on the field I0020 AssortmentList/SiteNo or I0165 Pricing/Article/SiteNo. "
            + "If the SiteNo starts with a Z then it is either a price List or Organisation, and this needs to be identified by the lookup table. Z200 = organisation, Z2** is price list, no Z prefix is a store")
    private PriceEnums.Level level;

    @JsonProperty
    @Field(value = "nodeId")
    @Schema(description = "Location where the price is active - store/website, PriceList or Sales Org. This is based on the field I0020 AssortmentList/SiteNo or I0165 Pricing/Article/SiteNo. If the SiteNo starts with a Z then it is either a price List or Organisation"
            + "and this needs to be identified by the lookup table and defined the appropriate ID. With no Z prefix then the siteNo is used to calculate the GLN")
    private String nodeId;

    @JsonProperty
    @Field(value = "sapSiteCode")
    @Schema(description = "legacy site ID from SAP for applications not able to build GLN. Mapping of I0020 AssortmentList/SiteNo or I0165 Pricing/Article/SiteNo, populated only when the string does NOT start with 'Z'")
    private String sapSiteCode;

    @JsonProperty
    @Field(value = "priceByUnitOfPriceList")
    private List<PriceByUnitOfPrice> priceByUnitOfPriceList;

    public List<PriceByUnitOfPrice> getPriceByUnitOfPriceList() {
        return priceByUnitOfPriceList;
    }

    public void setPriceByUnitOfPriceList(final List<PriceByUnitOfPrice> priceByUnitOfPriceList) {
        this.priceByUnitOfPriceList = priceByUnitOfPriceList;
    }

    public PriceEnums.Level getLevel() {
        return level;
    }

    public void setLevel(final PriceEnums.Level level) {
        this.level = level;
    }

    public String getNodeId() {
        return nodeId;
    }

    public void setNodeId(final String nodeId) {
        this.nodeId = nodeId;
    }

    public String getSapSiteCode() {
        return sapSiteCode;
    }

    public void setSapSiteCode(String sapSiteCode) {
        this.sapSiteCode = sapSiteCode;
    }

    @Override
    public boolean equals(final Object o) {
        if (this == o) {
            return true;
        }

        if (o == null || getClass() != o.getClass()) {
            return false;
        }

        final PriceHierarchy price = (PriceHierarchy) o;

        return new EqualsBuilder()
                .append(level, price.level)
                .append(nodeId, price.nodeId)
                .append(sapSiteCode, price.sapSiteCode)
                .append(priceByUnitOfPriceList, price.priceByUnitOfPriceList)
                .isEquals();
    }

    @Override
    public int hashCode() {
        return new HashCodeBuilder(17, 37)
                .append(level)
                .append(nodeId)
                .append(sapSiteCode)
                .append(priceByUnitOfPriceList)
                .toHashCode();
    }

    @Override
    public String toString() {
        return "PriceHierarchy{"
                + "nodeId='" + nodeId + '\''
                + "sapSiteCode='" + sapSiteCode + '\''
                + "level='" + level + '\''
                + ", priceByUnitOfPriceList=" + priceByUnitOfPriceList.toString()
                + '}';
    }

}