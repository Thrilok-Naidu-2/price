package com.marksandspencer.extractor.domain.persistence.price;

import com.fasterxml.jackson.annotation.JsonProperty;
import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;

public class JsonMetaData implements Comparable<JsonMetaData> {

    @JsonProperty
    private String articleNumber;

    @JsonProperty
    private String messageId;

    @JsonProperty
    private String idocNumber;

    public String getArticleNumber() {
        return articleNumber;
    }

    public void setArticleNumber(String articleNumber) {
        this.articleNumber = articleNumber;
    }

    public String getMessageId() {
        return messageId;
    }

    public void setMessageId(String messageId) {
        this.messageId = messageId;
    }

    public String getIdocNumber() {
        return idocNumber;
    }

    public void setIdocNumber(String idocNumber) {
        this.idocNumber = idocNumber;
    }

    @Override
    public String toString() {
        return "ReconciliationData{"
                + "articleNumber='" + articleNumber + '\''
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

        final JsonMetaData reconciliationData = (JsonMetaData) o;

        return new EqualsBuilder()
                .append(articleNumber, reconciliationData.articleNumber)
                .append(messageId, reconciliationData.messageId)
                .append(idocNumber, reconciliationData.idocNumber)
                .isEquals();
    }

    @Override
    public int hashCode() {
        return new HashCodeBuilder(17, 37)
                .append(articleNumber)
                .append(messageId)
                .append(idocNumber)
                .toHashCode();
    }

    @Override
    public int compareTo(JsonMetaData jsonMetaData) {
        if (articleNumber.equals(jsonMetaData.articleNumber) && idocNumber.equals(jsonMetaData.idocNumber)) {
            return 0;
        } else {
            return 1;
        }

    }
}
