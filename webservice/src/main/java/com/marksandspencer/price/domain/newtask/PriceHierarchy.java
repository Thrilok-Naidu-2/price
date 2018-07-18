package com.marksandspencer.price.domain.newtask;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import com.marksandspencer.price.domain.PriceEnums;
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
    private PriceEnums.Level level;

    @JsonProperty
    @Field(value = "nodeId")
    private String nodeId;

    @JsonProperty
    @Field(value = "sapSiteCode")
    private String sapSiteCode;

    @JsonProperty
    @Field(value = "priceByUnitOfPriceList")
    private List<com.marksandspencer.price.domain.newtask.PriceByUnitOfPrice> priceByUnitOfPriceList;

    public List<com.marksandspencer.price.domain.newtask.PriceByUnitOfPrice> getPriceByUnitOfPriceList() {
        return priceByUnitOfPriceList;
    }

    public void setPriceByUnitOfPriceList(final List<com.marksandspencer.price.domain.newtask.PriceByUnitOfPrice> priceByUnitOfPriceList) {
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
        if (this == o) return true;

        if (o == null || getClass() != o.getClass()) return false;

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