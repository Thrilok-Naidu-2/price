package com.marksandspencer.extractor.domain.persistence.price;

import com.fasterxml.jackson.annotation.JsonProperty;
import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;

public class EventsReconData {

    @JsonProperty
    private String idocNumber;

    @JsonProperty
    private String articleNo;

    @JsonProperty
    private String nodeId;

    public String getArticleNo() {
        return articleNo;
    }

    public void setArticleNo(String articleNo) {
        this.articleNo = articleNo;
    }

    public String getIdocNumber() {
        return idocNumber;
    }

    public void setIdocNumber(String idocNumber) {
        this.idocNumber = idocNumber;
    }

    public String getNodeId() {
        return nodeId;
    }

    public void setNodeId(String nodeId) {
        this.nodeId = nodeId;
    }

    @Override
    public String toString() {
        return "EventsReconData{"
                + "idocNumber='" + idocNumber + '\''
                + "articleNo='" + articleNo + '\''
                + "nodeId='" + nodeId + '\''
                + '}';
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        EventsReconData eventsReconData = (EventsReconData) o;
        return new EqualsBuilder()
                .append(idocNumber, eventsReconData.idocNumber)
                .append(articleNo, eventsReconData.idocNumber)
                .append(nodeId, eventsReconData.nodeId)
                .isEquals();
    }

    @Override
    public int hashCode() {
        return new HashCodeBuilder(17, 37)
                .append(idocNumber)
                .append(articleNo)
                .append(nodeId)
                .toHashCode();
    }
}
