
package com.marksandspencer.extractor.domain.kafka;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyDescription;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;
import org.apache.commons.lang3.builder.ToStringBuilder;


@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonPropertyOrder({
        "envelopeVersion",
        "messageId",
        "correlationId",
        "createdTimestamp",
        "sequenceId",
        "sourceApplicationName",
        "interfaceId",
        "interfaceName",
        "securityClassification",
        "payloadName",
        "payloadKey",
        "payloadVersion",
        "batchRecordCount",
        "filter",
        "integrationExtension"})
public class Header {

    @JsonProperty("envelopeVersion")
    @JsonPropertyDescription("Version Id for the CME. Default 3.0")
    @NotNull
    private Double envelopeVersion = 3.0D;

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

    @JsonProperty("sequenceId")
    @JsonPropertyDescription("Running sequence number from the source system for this interface. This MUST be present, or ab alternative manifest operation MUST be present")
    private String sequenceId;

    @JsonProperty("sourceApplicationName")
    @JsonPropertyDescription("Name of the sending application. This is a standardised system code")
    @NotNull
    private String sourceApplicationName = "SAP";

    @JsonProperty("interfaceId")
    @JsonPropertyDescription("Interface or service unique identifier from iServer. In the event bus or publish pattern it will be the main (root) of the topic tree for publications")
    @NotNull
    private String interfaceId = "I2789";

    @JsonProperty("interfaceName")
    @JsonPropertyDescription("Interface or service unique name from iServer. This defines the object definition and must be precise as drives the batchMessageCount and payloadId")
    @NotNull
    private String interfaceName = "Retail Price";

    @JsonProperty("securityClassification")
    @JsonPropertyDescription("Classification of the data sensitivity for the content. Note that the publishing system is responsible for encrypting "
            + "or obfuscating the content in accordance to the security guidelines. For encrypted payloads add an element to integration extension as encrypted with value TRUE. For payload RetailPrice its 'Internal'.")
    @NotNull
    private String securityClassification;

    @JsonProperty("payloadName")
    @JsonPropertyDescription("Name of the payload present in the message. This needs to align with the interface and should enable easy filtering for the consumer. If payload is RetailPricing then concatenate 'RetailPrice' and payload fields ProductID, level, NodeId and created Timestamp.")
    @NotNull
    private String payloadName;

    @JsonProperty("payloadKey")
    @JsonPropertyDescription("The business identifier or key for the message (say productId, level, nodeid etc). Leave blank if batch of messages.")
    private String payloadKey;

    @JsonProperty("payloadVersion")
    @JsonPropertyDescription("Version of the Data Contract payload present in the message. This must be the Data Contract version the source system is using to publish the message")
    @NotNull
    private String payloadVersion;

    @JsonProperty("batchRecordCount")
    @JsonPropertyDescription("The number of individual, stand-alone data structures in the message based on InterfaceName")
    @NotNull
    private Double batchRecordCount = 1.0D;

    @JsonProperty("filter")
    @JsonPropertyDescription("CMEv2.0: Defines the filter schema")
    @Valid
    private Filter filter;

    @JsonProperty("integrationExtension")
    @JsonPropertyDescription("CMEv2.0: Extension container to be used for interface specific metadata.")
    @Valid
    private IntegrationExtension integrationExtension;

    public Double getEnvelopeVersion() {
        return envelopeVersion;
    }

    public void setEnvelopeVersion(Double envelopeVersion) {
        this.envelopeVersion = envelopeVersion;
    }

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

    public String getSequenceId() {
        return sequenceId;
    }

    public void setSequenceId(String sequenceId) {
        this.sequenceId = sequenceId;
    }

    public String getSourceApplicationName() {
        return sourceApplicationName;
    }

    public void setSourceApplicationName(String sourceApplicationName) {
        this.sourceApplicationName = sourceApplicationName;
    }

    public String getInterfaceId() {
        return interfaceId;
    }

    public void setInterfaceId(String interfaceId) {
        this.interfaceId = interfaceId;
    }

    public String getInterfaceName() {
        return interfaceName;
    }

    public void setInterfaceName(String interfaceName) {
        this.interfaceName = interfaceName;
    }

    public String getSecurityClassification() {
        return securityClassification;
    }

    public void setSecurityClassification(String securityClassification) {
        this.securityClassification = securityClassification;
    }

    public String getPayloadName() {
        return payloadName;
    }

    public void setPayloadName(String payloadName) {
        this.payloadName = payloadName;
    }

    public String getPayloadKey() {
        return payloadKey;
    }

    public void setPayloadKey(String payloadKey) {
        this.payloadKey = payloadKey;
    }

    public String getPayloadVersion() {
        return payloadVersion;
    }

    public void setPayloadVersion(String payloadVersion) {
        this.payloadVersion = payloadVersion;
    }

    public Double getBatchRecordCount() {
        return batchRecordCount;
    }

    public void setBatchRecordCount(Double batchRecordCount) {
        this.batchRecordCount = batchRecordCount;
    }

    public Filter getFilter() {
        return filter;
    }

    public void setFilter(Filter filter) {
        this.filter = filter;
    }

    public IntegrationExtension getIntegrationExtension() {
        return integrationExtension;
    }

    public void setIntegrationExtension(IntegrationExtension integrationExtension) {
        this.integrationExtension = integrationExtension;
    }

    @Override
    public String toString() {
        return new ToStringBuilder(this)
                .append("envelopeVersion", envelopeVersion)
                .append("messageId", messageId)
                .append("correlationId", correlationId)
                .append("createdTimestamp", createdTimestamp)
                .append("sequenceId", sequenceId)
                .append("sourceApplicationName", sourceApplicationName)
                .append("interfaceId", interfaceId)
                .append("interfaceName", interfaceName)
                .append("securityClassification", securityClassification)
                .append("payloadName", payloadName)
                .append("payloadKey", payloadKey)
                .append("payloadVersion", payloadVersion)
                .append("batchRecordCount", batchRecordCount)
                .append("filter", filter)
                .append("integrationExtension", integrationExtension).toString();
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
                .append(envelopeVersion, header.envelopeVersion)
                .append(messageId, header.messageId)
                .append(correlationId, header.correlationId)
                .append(createdTimestamp, header.createdTimestamp)
                .append(sequenceId, header.sequenceId)
                .append(sourceApplicationName, header.sourceApplicationName)
                .append(interfaceId, header.interfaceId)
                .append(interfaceName, header.interfaceName)
                .append(securityClassification, header.securityClassification)
                .append(payloadName, header.payloadName)
                .append(payloadKey, header.payloadKey)
                .append(payloadVersion, header.payloadVersion)
                .append(batchRecordCount, header.batchRecordCount)
                .append(filter, header.filter)
                .append(integrationExtension, header.integrationExtension)
                .isEquals();
    }

    @Override
    public int hashCode() {
        return new HashCodeBuilder(17, 37)
                .append(envelopeVersion)
                .append(messageId)
                .append(correlationId)
                .append(createdTimestamp)
                .append(sequenceId)
                .append(sourceApplicationName)
                .append(interfaceId)
                .append(interfaceName)
                .append(securityClassification)
                .append(payloadName)
                .append(payloadKey)
                .append(payloadVersion)
                .append(batchRecordCount)
                .append(filter)
                .append(integrationExtension)
                .toHashCode();
    }
}