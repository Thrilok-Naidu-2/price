package com.marksandspencer.extractor.domain.kafka;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.bson.Document;

import java.util.List;

@JsonInclude(JsonInclude.Include.NON_EMPTY)
public class RawPriceEvent {

    @JsonProperty("_id")
    private IdData id;

    private Price fullDocument;

    private UpdateDescription updateDescription;

    private String operationType;

    private DocumentKey documentKey;

    private ClusterTime clusterTime;

    public ClusterTime getClusterTime() {
        return clusterTime;
    }

    public void setClusterTime(final ClusterTime clusterTime) {
        this.clusterTime = clusterTime;
    }

    public IdData getId() {
        return id;
    }

    public void setId(final IdData id) {
        this.id = id;
    }

    public Price getFullDocument() {
        return fullDocument;
    }

    public void setFullDocument(final Price fullDocument) {
        this.fullDocument = fullDocument;
    }

    public UpdateDescription getUpdateDescription() {
        return updateDescription;
    }

    public void setUpdateDescription(UpdateDescription updateDescription) {
        this.updateDescription = updateDescription;
    }

    public String getOperationType() {
        return operationType;
    }

    public void setOperationType(final String operationType) {
        this.operationType = operationType;
    }

    public DocumentKey getDocumentKey() {
        return documentKey;
    }

    public void setDocumentKey(final DocumentKey documentKey) {
        this.documentKey = documentKey;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        RawPriceEvent that = (RawPriceEvent) o;
        return new EqualsBuilder()
                .append(id, that.id)
                .append(fullDocument, that.fullDocument)
                .append(operationType, that.operationType)
                .append(documentKey, that.documentKey)
                .isEquals();
    }

    @Override
    public int hashCode() {
        return new HashCodeBuilder(17, 37)
                .append(id)
                .append(fullDocument)
                .append(operationType)
                .append(documentKey)
                .toHashCode();
    }

    @Override
    public String toString() {
        return new ToStringBuilder(this)
                .append("id", id)
                .append("fullDocument", fullDocument)
                .append("operationType", operationType)
                .append("documentKey", documentKey)
                .toString();
    }

    @JsonInclude(JsonInclude.Include.NON_EMPTY)
    public static class DocumentKey {
        @JsonProperty("_id")
        private String id;

        public String getId() {
            return id;
        }

        public void setId(final String id) {
            this.id = id;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o) {
                return true;
            }
            if (o == null || getClass() != o.getClass()) {
                return false;
            }
            DocumentKey that = (DocumentKey) o;
            return new EqualsBuilder()
                    .append(id, that.id)
                    .isEquals();
        }

        @Override
        public int hashCode() {
            return new HashCodeBuilder(17, 37)
                    .append(id)
                    .toHashCode();
        }

        @Override
        public String toString() {
            return new ToStringBuilder(this)
                    .append("id", id)
                    .toString();
        }
    }

    @JsonInclude(JsonInclude.Include.NON_EMPTY)
    public static class IdData {

        @JsonProperty("_data")
        private String data;

        public String getData() {
            return data;
        }

        public void setData(final String data) {
            this.data = data;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o) {
                return true;
            }
            if (o == null || getClass() != o.getClass()) {
                return false;
            }
            IdData that = (IdData) o;
            return new EqualsBuilder()
                    .append(data, that.data)
                    .isEquals();
        }

        @Override
        public int hashCode() {
            return new HashCodeBuilder(17, 37)
                    .append(data)
                    .toHashCode();
        }

        @Override
        public String toString() {
            return new ToStringBuilder(this)
                    .append("id", data)
                    .toString();
        }
    }

    @JsonInclude(JsonInclude.Include.NON_EMPTY)
    public static class ClusterTime {
        @JsonProperty("$timestamp")
        private ClusterTimeStamp clusterTimeStamp;

        public ClusterTimeStamp getClusterTimeStamp() {
            return clusterTimeStamp;
        }

        public void setClusterTimeStamp(ClusterTimeStamp clusterTimeStamp) {
            this.clusterTimeStamp = clusterTimeStamp;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o) {
                return true;
            }
            if (o == null || getClass() != o.getClass()) {
                return false;
            }
            ClusterTime that = (ClusterTime) o;
            return new EqualsBuilder()
                    .append(clusterTimeStamp, that.clusterTimeStamp)
                    .isEquals();
        }

        @Override
        public int hashCode() {
            return new HashCodeBuilder(17, 37)
                    .append(clusterTimeStamp)
                    .toHashCode();
        }

        @Override
        public String toString() {
            return new ToStringBuilder(this)
                    .append("clusterTimeStamp", clusterTimeStamp)
                    .toString();
        }
    }

    @JsonInclude(JsonInclude.Include.NON_EMPTY)
    public static class ClusterTimeStamp {

        @JsonProperty("t")
        private long t;

        public long getT() {
            return t;
        }

        public void setT(long t) {
            this.t = t;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o) {
                return true;
            }
            if (o == null || getClass() != o.getClass()) {
                return false;
            }
            ClusterTimeStamp that = (ClusterTimeStamp) o;
            return new EqualsBuilder()
                    .append(t, that.t)
                    .isEquals();
        }

        @Override
        public int hashCode() {
            return new HashCodeBuilder(17, 37)
                    .append(t)
                    .toHashCode();
        }

        @Override
        public String toString() {
            return new ToStringBuilder(this)
                    .append("t", t)
                    .toString();
        }
    }

    @JsonInclude(JsonInclude.Include.NON_EMPTY)
    public static class UpdateDescription {

        private List<String> removedFields;

        private Document updatedFields;

        public List<String> getRemovedFields() {
            return removedFields;
        }

        public void setRemovedFields(List<String> removedFields) {
            this.removedFields = removedFields;
        }

        public Document getUpdatedFields() {
            return updatedFields;
        }

        public void setUpdatedFields(Document updatedFields) {
            this.updatedFields = updatedFields;
        }

        @Override
        public int hashCode() {
            return new HashCodeBuilder(17, 37)
                    .append(removedFields)
                    .append(updatedFields)
                    .toHashCode();
        }

        @Override
        public boolean equals(Object o) {
            {
                if (this == o) {
                    return true;
                }
                if (o == null || getClass() != o.getClass()) {
                    return false;
                }
                UpdateDescription that = (UpdateDescription) o;
                return new EqualsBuilder()
                        .append(removedFields, that.removedFields)
                        .append(updatedFields, that.updatedFields)
                        .isEquals();
            }
        }

        @Override
        public String toString() {
            return new ToStringBuilder(this)
                    .append("removedFields", removedFields)
                    .append("updatedFields", updatedFields)
                    .toString();
        }
    }
}

