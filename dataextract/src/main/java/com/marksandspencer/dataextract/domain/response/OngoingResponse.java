package com.marksandspencer.dataextract.domain.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.marksandspencer.dataextract.domain.status.ExtractStatus;
import com.marksandspencer.utils.json.serializer.CustomInstantIsoSerializer;
import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;

import java.time.Instant;

@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonPropertyOrder({
        "status",
        "resourceUrl",
        "zippedResourceUrl",
        "started",
        "expected"})
public class OngoingResponse implements DataExtractResponse {

    @JsonProperty
    private final ExtractStatus status;

    @JsonProperty
    private final String resourceUrl;

    @JsonProperty
    private final String zippedResourceUrl;

    @JsonSerialize(using = CustomInstantIsoSerializer.class)
    @JsonProperty
    private final Instant started;

    @JsonSerialize(using = CustomInstantIsoSerializer.class)
    @JsonProperty
    private final Instant expected;

    @JsonProperty
    private final String transactionId;

    public OngoingResponse(final ExtractStatus status, final String resourceUrl, final String zippedSasUrl, final Instant started, final Instant expected, final String transactionId) {
        this.status = status;
        this.resourceUrl = resourceUrl;
        this.zippedResourceUrl = zippedSasUrl;
        this.started = started;
        this.expected = expected;
        this.transactionId = transactionId;
    }

    public ExtractStatus getStatus() {
        return status;
    }

    public String getResourceUrl() {
        return resourceUrl;
    }

    public String getZippedResourceUrl() {
        return zippedResourceUrl;
    }

    public Instant getStarted() {
        return started;
    }

    public Instant getExpected() {
        return expected;
    }

    public String getTransactionId() {
        return transactionId;
    }

    @Override
    public boolean equals(final Object o) {
        if (this == o) {
            return true;
        }

        if (o == null || getClass() != o.getClass()) {
            return false;
        }

        final OngoingResponse that = (OngoingResponse) o;

        return new EqualsBuilder()
                .append(status, that.status)
                .append(resourceUrl, that.resourceUrl)
                .append(zippedResourceUrl, that.zippedResourceUrl)
                .append(started, that.started)
                .append(expected, that.expected)
                .append(transactionId, that.transactionId)
                .isEquals();
    }

    @Override
    public int hashCode() {
        return new HashCodeBuilder(17, 37)
                .append(status)
                .append(resourceUrl)
                .append(zippedResourceUrl)
                .append(started)
                .append(expected)
                .append(transactionId)
                .toHashCode();
    }

    @Override
    public String toString() {
        return "OngoingResponse{"
                + "status=" + status
                + ", resourceUrl='" + resourceUrl + '\''
                + ", zippedResourceUrl='" + zippedResourceUrl + '\''
                + ", started=" + started
                + ", expected=" + expected
                + ", transactionId=" + transactionId
                + '}';
    }
}
