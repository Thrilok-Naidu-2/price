package com.marksandspencer.dataextract.domain.characteristics;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;

@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonPropertyOrder({
        "group",
        "name",
        "value"})
public class NodeAttribute {

    @JsonProperty
    private String group;

    @JsonProperty
    private String name;

    @JsonProperty
    private String value;

    public NodeAttribute() {
    }

    public NodeAttribute(String group, String name, String value) {
        this.group = group;
        this.name = name;
        this.value = value;
    }

    public String getGroup() {
        return group;
    }

    public void setGroup(String group) {
        this.group = group;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getValue() {
        return value;
    }

    public void setValue(String value) {
        this.value = value;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;

        if (o == null || getClass() != o.getClass()) return false;

        NodeAttribute that = (NodeAttribute) o;

        return new EqualsBuilder()
                .append(group, that.group)
                .append(name, that.name)
                .append(value, that.value)
                .isEquals();
    }

    @Override
    public int hashCode() {
        return new HashCodeBuilder(17, 37)
                .append(group)
                .append(name)
                .append(value)
                .toHashCode();
    }

    @Override
    public String toString() {
        return "NodeAttribute{"
                + "group='" + group + '\''
                + ", name='" + name + '\''
                + ", value='" + value + '\''
                + '}';
    }
}
