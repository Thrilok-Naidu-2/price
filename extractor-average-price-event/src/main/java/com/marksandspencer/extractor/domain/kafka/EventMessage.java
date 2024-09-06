package com.marksandspencer.extractor.domain.kafka;

import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;
import org.apache.commons.lang3.builder.ToStringBuilder;

public class EventMessage {

    private String key;

    private String changeType;

    private String idocNumber;

    public EventMessage() {

    }

    public EventMessage(final String key, final String changeType, String idocNumber) {
        this.key = key;
        this.changeType = changeType;
        this.idocNumber = idocNumber;
    }

    public String getKey() {
        return key;
    }

    public void setKey(String key) {
        this.key = key;
    }

    public String getChangeType() {
        return changeType;
    }

    public void setChangeType(String changeType) {
        this.changeType = changeType;
    }

    public String getIdocNumber() {
        return idocNumber;
    }

    public void setIdocNumber(final String idocNumber) {
        this.idocNumber = idocNumber;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }

        if (o == null || getClass() != o.getClass()) {
            return false;
        }

        EventMessage that = (EventMessage) o;

        return new EqualsBuilder()
                .append(key, that.key)
                .append(changeType, that.changeType)
                .append(idocNumber, that.idocNumber)
                .isEquals();
    }

    @Override
    public int hashCode() {
        return new HashCodeBuilder(17, 37)
                .append(key)
                .append(changeType)
                .toHashCode();
    }

    @Override
    public String toString() {
        return new ToStringBuilder(this)
                .append("key", key)
                .append("changeType", changeType)
                .toString();
    }
}
