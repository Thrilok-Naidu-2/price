package com.marksandspencer.extractor.domain.persistence;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;
import org.springframework.data.mongodb.core.mapping.Field;

import java.time.Instant;

import static java.util.Arrays.stream;

@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonPropertyOrder({
        "labelType"
        })
public class AdminPrice {

    @JsonProperty(defaultValue = "")
    @Field(value = "labelType")
    private String labelType;


    public Instant getLastUpdatedTimeStamp() {
        return lastUpdatedTimeStamp;
    }

    public void setLastUpdatedTimeStamp(Instant lastUpdatedTimeStamp) {
        this.lastUpdatedTimeStamp = lastUpdatedTimeStamp;
    }

    @JsonProperty
    private Instant lastUpdatedTimeStamp;

    public String getLabelType() {
        return labelType;
    }

    public void setLabelType(final String labelType) {
        if (labelTypeIsValid(labelType)) {
            this.labelType = labelType;
        }
    }

    private boolean labelTypeIsValid(final String labelType) {
        LabelType.fromValue(labelType);
        return true;
    }

    @Override
    public boolean equals(final Object o) {
        if (this == o) {
            return true;
        }

        if (o == null || getClass() != o.getClass()) {
            return false;
        }

        final AdminPrice adminPrice = (AdminPrice) o;

        return new EqualsBuilder()
                .append(labelType, adminPrice.labelType)
                .isEquals();
    }

    @Override
    public int hashCode() {
        return new HashCodeBuilder(17, 37)
                .append(labelType)
                .toHashCode();
    }

    @Override
    public String toString() {
        return "adminProduct{"
                + "labelType=" + labelType
                + "}";
    }

    public enum LabelType {
        J("J"),
        N("N"),
        EMPTY("");

        private final String value;

        LabelType(final String value) {
            this.value = value;
        }

        public String getValue() {
            return value;
        }

        @Override
        public String toString() {
            return this.value;
        }

        public static LabelType fromValue(final String value) {
            return stream(LabelType.values()).filter(type -> type.getValue().equals(value)).findFirst().orElse(null);
        }

        public static boolean isValid(final String value) {
            return fromValue(value) != null;
        }
    }
}
