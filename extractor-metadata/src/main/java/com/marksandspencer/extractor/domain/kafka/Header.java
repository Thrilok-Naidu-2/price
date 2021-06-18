package com.marksandspencer.extractor.domain.kafka;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyDescription;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;

import javax.validation.constraints.NotNull;


@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonPropertyOrder( {
        "messageId",
        "correlationId",
        "createdTimestamp",
        "sourceApplicationName"})
public class Header {

    @JsonProperty("messageId")
    @JsonPropertyDescription("A unique identifier of the payload data object provided by source application, Map from EDI_DC40/DOCNUM")
    @NotNull
    private String messageId;

    @JsonProperty("correlationId")
    @JsonPropertyDescription("Sending application defined and used for correlating bi-directional transactions or related messages (it could be an alternative message ID - e.g. PO request number)")
    private String correlationId;

    @JsonProperty("createdTimestamp")
    @JsonPropertyDescription("The created timestamp is held to provide the timestamp when the data object is created by the sending application in milliseconds.")
    @NotNull
    private String createdTimestamp;

    @JsonProperty("sourceApplicationName")
    @JsonPropertyDescription("Name of the sending application. This is a standardised system code")
    @NotNull
    private String sourceApplicationName = "SAP";

    public String getMessageId() {
        return messageId;
    }

    public void setMessageId(String messageId) {
        this.messageId = messageId;
    }

    public String getCorrelationId() {
        return correlationId;
    }

    public void setCorrelationId(String correlationId) {
        this.correlationId = correlationId;
    }

    public String getCreatedTimestamp() {
        return createdTimestamp;
    }

    public void setCreatedTimestamp(String createdTimestamp) {
        this.createdTimestamp = createdTimestamp;
    }

    public String getSourceApplicationName() {
        return sourceApplicationName;
    }

    public void setSourceApplicationName(String sourceApplicationName) {
        this.sourceApplicationName = sourceApplicationName;
    }


    @Override
    public String toString() {
        return new ToStringBuilder(this)
                .append("messageId", messageId)
                .append("correlationId", correlationId)
                .append("createdTimestamp", createdTimestamp)
                .append("sourceApplicationName", sourceApplicationName).toString();
    }

    @Override
    public boolean equals(final Object o) {
        if (this == o) {
            return true;
        }

        if (o == null || getClass() != o.getClass()) {
            return false;
        }

        final Header header = (Header) o;

        return new EqualsBuilder()
                .append(messageId, header.messageId)
                .append(correlationId, header.correlationId)
                .append(createdTimestamp, header.createdTimestamp)
                .append(sourceApplicationName, header.sourceApplicationName)
                .isEquals();
    }

    @Override
    public int hashCode() {
        return new HashCodeBuilder(17, 37)
                .append(messageId)
                .append(correlationId)
                .append(createdTimestamp)
                .append(sourceApplicationName)
                .toHashCode();
    }
}