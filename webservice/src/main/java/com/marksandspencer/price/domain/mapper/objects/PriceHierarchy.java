package com.marksandspencer.price.domain.mapper.objects;


import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import com.marksandspencer.price.domain.PriceEnums;
import io.swagger.v3.oas.annotations.media.Schema;
import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;

import java.util.List;

@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonPropertyOrder({
        "level",
        "nodeId",
        "sapSiteCode",
        "priceByCurrency"
        })
public class PriceHierarchy {

    @JsonProperty
    @Schema(description = "Location where the price is active - store/website, PriceList or Sales Org. This is based on the field I0020 AssortmentList/SiteNo or I0165 Pricing/Article/SiteNo. "
            + "If the SiteNo starts with a Z then it is either a price List or Organisation, and this needs to be identified by the lookup table. Z200 = organisation, Z2** is price list, no Z prefix is a store")
    private PriceEnums.Level level;

    @JsonProperty
    @Schema(description = "Location where the price is active - store/website, PriceList or Sales Org.This is based on the field I0020 AssortmentList/SiteNo or I0165 Pricing/Article/SiteNo. "
            + "If the SiteNo starts with a Z then it is either a price List or Organisation, and this needs to be identified by the lookup table and defined the appropriate ID. With no Z prefix then the siteNo is used to calculate the GLN")
    private String nodeId;

    @JsonProperty
    @Schema(description = "legacy site ID from SAP for applications not able to build GLN. Mapping of I0020 AssortmentList/SiteNo or I0165 Pricing/Article/SiteNo, populated only when the string does NOT start with 'Z'")
    private String sapSiteCode;

    @JsonProperty
    private List<PriceByCurrency> priceByCurrency;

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

    public List<PriceByCurrency> getPriceByCurrency() {
        return priceByCurrency;
    }

    public void setPriceByCurrency(final List<PriceByCurrency> priceByCurrency) {
        this.priceByCurrency = priceByCurrency;
    }

    @Override
    public String toString() {
        return "PriceHierarchy{"
                + "level='" + level + '\''
                + "nodeId='" + nodeId + '\''
                + "sapSiteCode='" + sapSiteCode + '\''
                + ", priceByCurrency='" + priceByCurrency.toString() + '\''
                + '}';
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
                .append(priceByCurrency, price.priceByCurrency)
                .isEquals();
    }

    @Override
    public int hashCode() {
        return new HashCodeBuilder(17, 37)
                .append(level)
                .append(nodeId)
                .append(sapSiteCode)
                .append(priceByCurrency)
                .toHashCode();
    }


}
