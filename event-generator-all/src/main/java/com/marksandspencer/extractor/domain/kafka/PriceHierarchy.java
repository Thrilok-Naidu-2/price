package com.marksandspencer.extractor.domain.kafka;


import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.marksandspencer.extractor.domain.PriceEnums;
import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;

import java.time.Instant;
import java.util.List;

public class PriceHierarchy {

    @JsonProperty
    private PriceEnums.Level level;

    @JsonProperty
    private String nodeId;

    @JsonProperty
    @JsonIgnore
    private Instant lastUpdated;

    @JsonProperty
    @JsonIgnore
    private Instant lastUpdatedEs;

    @JsonProperty
    private String sapSiteCode;

    @JsonProperty
    private List<PriceByUnitOfPrice> priceByUnitOfPriceList;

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

    public List<PriceByUnitOfPrice> getPriceByUnitOfPriceList() {
        return priceByUnitOfPriceList;
    }

    public void setPriceByUnitOfPriceList(final List<PriceByUnitOfPrice> priceByUnitOfPriceList) {
        this.priceByUnitOfPriceList = priceByUnitOfPriceList;
    }

    public Instant getLastUpdated() {
        return lastUpdated;
    }

    public void setLastUpdated(Instant lastUpdated) {
        this.lastUpdated = lastUpdated;
    }

    public Instant getLastUpdatedEs() {
        return lastUpdatedEs;
    }

    public void setLastUpdatedEs(final Instant lastUpdatedEs) {
        this.lastUpdatedEs = lastUpdatedEs;
    }

    public String getSapSiteCode() {
        return sapSiteCode;
    }

    public void setSapSiteCode(String sapSiteCode) {
        this.sapSiteCode = sapSiteCode;
    }

    @Override
    public String toString() {
        return "PriceHierarchy{"
                + "level='" + level + '\''
                + "nodeId='" + nodeId + '\''
                + "sapSiteCode='" + sapSiteCode + '\''
                + ", priceByUnitOfPriceList='" + priceByUnitOfPriceList.toString() + '\''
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


}
