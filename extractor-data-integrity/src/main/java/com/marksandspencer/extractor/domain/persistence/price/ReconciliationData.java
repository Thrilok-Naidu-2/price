package com.marksandspencer.extractor.domain.persistence.price;

import com.fasterxml.jackson.annotation.JsonProperty;
import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;

import java.time.Instant;

public class ReconciliationData {

    @JsonProperty
    private Instant lastUpdated;

    @JsonProperty
    private String messageId;

    @JsonProperty
    private String idocNumber;

    public String getMessageId() {
        return messageId;
    }

    public void setMessageId(final String messageId) {
        this.messageId = messageId;
    }

    public Instant getLastUpdated() {
        return lastUpdated;
    }

    public void setLastUpdated(final Instant lastUpdated) {
        this.lastUpdated = lastUpdated;
    }

    public String getIdocNumber() {
        return idocNumber;
    }

    public void setIdocNumber(final String idocNumber) {
        this.idocNumber = idocNumber;
    }

    @Override
    public String toString() {
        return "ReconciliationData{"
                + "lastUpdated='" + lastUpdated.toString() + '\''
                + ", messageId='" + messageId + '\''
                + ", idocNumber='" + idocNumber + '\''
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

        final ReconciliationData reconciliationData = (ReconciliationData) o;

        return new EqualsBuilder()
                .append(lastUpdated, reconciliationData.lastUpdated)
                .append(messageId, reconciliationData.messageId)
                .append(idocNumber, reconciliationData.idocNumber)
                .isEquals();
    }

    @Override
    public int hashCode() {
        return new HashCodeBuilder(17, 37)
                .append(lastUpdated)
                .append(messageId)
                .append(idocNumber)
                .toHashCode();
    }
}
