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
        "created",
        "expires"})
public class CompletedResponse implements DataExtractResponse {

    @JsonProperty
    private final ExtractStatus status;

    @JsonProperty
    private final String resourceUrl;

    @JsonProperty
    private final String zippedResourceUrl;

    @JsonSerialize(using = CustomInstantIsoSerializer.class)
    @JsonProperty
    private final Instant created;

    @JsonSerialize(using = CustomInstantIsoSerializer.class)
    @JsonProperty
    private final Instant expires;

    @JsonProperty
    private final String transactionId;

    public CompletedResponse(final ExtractStatus status, final String resourceUrl, final String zippedSasUrl, final Instant created, final Instant expires, final String transactionId) {
        this.status = status;
        this.resourceUrl = resourceUrl;
        this.zippedResourceUrl = zippedSasUrl;
        this.created = created;
        this.expires = expires;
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

    public Instant getCreated() {
        return created;
    }

    public Instant getExpires() {
        return expires;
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

        final CompletedResponse that = (CompletedResponse) o;

        return new EqualsBuilder()
                .append(status, that.status)
                .append(resourceUrl, that.resourceUrl)
                .append(zippedResourceUrl, that.zippedResourceUrl)
                .append(created, that.created)
                .append(expires, that.expires)
                .append(transactionId, that.transactionId)
                .isEquals();
    }

    @Override
    public int hashCode() {
        return new HashCodeBuilder(17, 37)
                .append(status)
                .append(resourceUrl)
                .append(zippedResourceUrl)
                .append(created)
                .append(expires)
                .append(transactionId)
                .toHashCode();
    }

    @Override
    public String toString() {
        return "CompletedResponse{"
                + "status=" + status
                + ", resourceUrl='" + resourceUrl + '\''
                + ", zippedResourceUrl='" + zippedResourceUrl + '\''
                + ", created=" + created
                + ", expires=" + expires
                + ", transactionId=" + transactionId
                + '}';
    }
}
