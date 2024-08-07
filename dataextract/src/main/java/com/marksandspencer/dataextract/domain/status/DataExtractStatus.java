package com.marksandspencer.dataextract.domain.status;

import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;

@Document(collection = "#{@applicationConfig.getDataExtractStatusCollectionName()}")
public class DataExtractStatus {

    public DataExtractStatus(String extractName, Instant extractTime, ExtractStatus extractStatus, String extractUrl, Instant heartbeat, String transactionId) {
        this.extractName = extractName;
        this.extractTime = extractTime;
        this.extractStatus = extractStatus;
        this.extractUrl = extractUrl;
        this.heartbeat = heartbeat;
        this.transactionId = transactionId;
    }

    @Id
    private String id;

    private String extractName;

    private Instant extractTime;

    private ExtractStatus extractStatus;

    @Indexed(name = "extractUrl_1", background = true, unique = true)
    private String extractUrl;

    private Instant heartbeat;

    private String blobName;

    private String zippedBlobName;

    private Long extractFileSize;

    private String transactionId;

    public String getId() {
        return id;
    }

    public void setId(final String id) {
        this.id = id;
    }

    public String getExtractName() {
        return extractName;
    }

    public Instant getExtractTime() {
        return extractTime;
    }

    public ExtractStatus getExtractStatus() {
        return extractStatus;
    }

    public void setExtractName(final String extractName) {
        this.extractName = extractName;
    }

    public void setExtractTime(final Instant extractTime) {
        this.extractTime = extractTime;
    }

    public void setExtractStatus(final ExtractStatus extractStatus) {
        this.extractStatus = extractStatus;
    }

    public String getExtractUrl() {
        return extractUrl;
    }

    public void setExtractUrl(String extractUrl) {
        this.extractUrl = extractUrl;
    }

    public Instant getHeartbeat() {
        return heartbeat;
    }

    public void setHeartbeat(Instant heartbeat) {
        this.heartbeat = heartbeat;
    }

    public String getBlobName() {
        return blobName;
    }

    public Long getExtractFileSize() {
        return extractFileSize;
    }

    public void setExtractFileSize(Long extractFileSize) {
        this.extractFileSize = extractFileSize;
    }

    public void setBlobName(final String blobName) {
        this.blobName = blobName;
    }

    public String getZippedBlobName() {
        return zippedBlobName;
    }

    public void setZippedBlobName(final String zippedBlobName) {
        this.zippedBlobName = zippedBlobName;
    }

    public String getTransactionId() {
        return transactionId;
    }

    public void setTransactionId(String transactionId) {
        this.transactionId = transactionId;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }

        if (o == null || getClass() != o.getClass()) {
            return false;
        }

        DataExtractStatus that = (DataExtractStatus) o;

        return new EqualsBuilder()
                .append(id, that.id)
                .append(extractName, that.extractName)
                .append(extractTime, that.extractTime)
                .append(extractStatus, that.extractStatus)
                .append(extractUrl, that.extractUrl)
                .append(transactionId, that.transactionId)
                .isEquals();
    }

    @Override
    public int hashCode() {
        return new HashCodeBuilder(17, 37)
                .append(id)
                .append(extractName)
                .append(extractTime)
                .append(extractStatus)
                .append(extractUrl)
                .append(transactionId)
                .toHashCode();
    }

    @Override
    public String toString() {
        return "DataExtractStatus{"
                + "id='" + id + '\''
                + ", extractName='" + extractName + '\''
                + ", extractTime=" + extractTime
                + ", extractStatus=" + extractStatus
                + ", extractUrl='" + extractUrl + '\''
                + ", heartbeat=" + heartbeat + '\''
                + ", blobName='" + blobName + '\''
                + ", transactionId='" + transactionId + '\''
                + ", zippedBlobName='" + zippedBlobName + '\''
                + '}';
    }
}
