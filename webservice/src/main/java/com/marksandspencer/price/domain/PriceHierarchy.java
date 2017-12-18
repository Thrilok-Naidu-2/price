package com.marksandspencer.price.domain;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;
import org.springframework.data.mongodb.core.mapping.Field;

import java.util.List;

import static java.util.Arrays.stream;

@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonPropertyOrder({
        "level",
        "nodeId",
        "priceInfoList",
        })
public class PriceHierarchy {

    @JsonProperty
    @Field(value = "level")
    private Level level;

    @JsonProperty
    @Field(value = "nodeId")
    private String nodeId;

    @JsonProperty
    @Field(value = "priceInfoList")
    private List<PriceInfo> priceInfoList;

    public List<PriceInfo> getPriceInfoList() {
        return priceInfoList;
    }

    public void setPriceInfoList(final List<PriceInfo> priceInfoList) {
        this.priceInfoList = priceInfoList;
    }

    public Level getLevel() {
        return level;
    }

    public void setLevel(final Level level) {
        this.level = level;
    }

    public String getNodeId() {
        return nodeId;
    }

    public void setNodeId(final String nodeId) {
        this.nodeId = nodeId;
    }

    @Override
    public boolean equals(final Object o) {
        if (this == o) return true;

        if (o == null || getClass() != o.getClass()) return false;

        final PriceHierarchy price = (PriceHierarchy) o;

        return new EqualsBuilder()
                .append(level, price.level)
                .append(nodeId, price.nodeId)
                .append(priceInfoList, price.priceInfoList)
                .isEquals();
    }

    @Override
    public int hashCode() {
        return new HashCodeBuilder(17, 37)
                .append(level)
                .append(nodeId)
                .append(priceInfoList)
                .toHashCode();
    }

    @Override
    public String toString() {
        return "PriceHierarchy{"
                + "nodeId='" + nodeId + '\''
                + "level='" + level + '\''
                + ", priceInfoList=" + priceInfoList.toString()
                + '}';
    }

    public enum Level {

        Organisation("Organisation"),
        PriceList("PriceList"),
        Store("Store");

        private final String value;

        Level(final String value) {
            this.value = value;
        }

        public String getValue() {
            return value;
        }

        @Override
        public String toString() {
            return this.value;
        }

        public static Level fromValue(final String value) {
            return stream(Level.values()).filter(type -> type.getValue().equals(value)).findFirst().orElse(null);
        }

        public static boolean isValid(final String value) {
            return fromValue(value) != null;
        }
    }
}