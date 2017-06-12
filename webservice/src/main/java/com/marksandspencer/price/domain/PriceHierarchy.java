package com.marksandspencer.price.domain;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import com.fasterxml.jackson.annotation.JsonValue;
import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;
import org.springframework.data.mongodb.core.mapping.Field;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonPropertyOrder({
        "hierarchyType",
        "priceInfoList",
        })
public class PriceHierarchy {

    @JsonProperty
    @Field(value = "hierarchyType")
    private HierarchyType hierarchyType;

    @JsonProperty
    @Field(value = "priceInfoList")
    private List<PriceInfo> priceInfoList;

    public List<PriceInfo> getPriceInfoList() {
        return priceInfoList;
    }

    public void setPriceInfoList(final List<PriceInfo> priceInfoList) {
        this.priceInfoList = priceInfoList;
    }

    public HierarchyType getHierarchyType() {
        return hierarchyType;
    }

    public void setHierarchyType(final HierarchyType hierarchyType) {
        this.hierarchyType = hierarchyType;
    }

    @Override
    public boolean equals(final Object o) {
        if (this == o) return true;

        if (o == null || getClass() != o.getClass()) return false;

        final PriceHierarchy price = (PriceHierarchy) o;

        return new EqualsBuilder()
                .append(hierarchyType, price.hierarchyType)
                .append(priceInfoList, price.priceInfoList)
                .isEquals();
    }

    @Override
    public int hashCode() {
        return new HashCodeBuilder(17, 37)
                .append(hierarchyType)
                .append(priceInfoList)
                .toHashCode();
    }

    @Override
    public String toString() {
        return "PriceHierarchy{"
                + "hierarchyType='" + hierarchyType + '\''
                + ", priceInfoList=" + priceInfoList.toString()
                + '}';
    }

    public enum HierarchyType {

        OUTLET("OUTLET"),
        MAINCHAIN("MAINCHAIN");


        private String value;

        private static final Map<String, HierarchyType> CONSTANTS = new HashMap<String, HierarchyType>();

        static {
            for (HierarchyType c : values()) {
                CONSTANTS.put(c.value, c);
            }
        }

        HierarchyType(final String value) {
            this.value = value.toUpperCase();
        }

        /**
         * Map the string values of PriceHierarchy to the enum.
         *
         * @param value
         * 		string name of the state
         * @return State enum matching the price hierarchy
         */
        @JsonCreator
        public static HierarchyType fromValue(final String value) {
            final HierarchyType constant = CONSTANTS.get(value.toUpperCase());
            if (constant == null) {
                throw new IllegalArgumentException(value);
            } else {
                return constant;
            }
        }

        @Override
        public String toString() {
            return this.value.toUpperCase();
        }

        @JsonValue
        public String value() {
            return this.value.toUpperCase();
        }
    }
}