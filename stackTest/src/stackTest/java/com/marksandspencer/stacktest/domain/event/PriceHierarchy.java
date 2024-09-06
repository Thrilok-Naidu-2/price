package com.marksandspencer.stacktest.domain.event;


import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import com.marksandspencer.stacktest.domain.enums.PriceEnums;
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
    private PriceEnums.Level level;

    @JsonProperty("nodeID")
    private String nodeId;

    @JsonProperty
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

    public void setPriceByCurrency(List<PriceByCurrency> priceByCurrency) {
        this.priceByCurrency = priceByCurrency;
    }

    @Override
    public String toString() {
        return "PriceHierarchy{"
                + "level='" + level + '\''
                + "nodeId='" + nodeId + '\''
                + "sapSiteCode='" + sapSiteCode + '\''
                + "priceByCurrency='" + priceByCurrency + '\''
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
                .append(priceByCurrency, price.getPriceByCurrency())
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
