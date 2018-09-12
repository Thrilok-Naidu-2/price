package com.marksandspencer.extractor.domain.kafka;


import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.marksandspencer.utils.json.serializer.CustomInstantIsoDeserializer;
import com.marksandspencer.utils.json.serializer.CustomInstantIsoSerializer;
import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.springframework.context.annotation.Profile;

import java.time.Instant;
import java.util.List;

@Profile(value = {"PriceUpdateEvent", "priceList"})
@JsonPropertyOrder(value =
        {"eventId",
                "eventName",
                "eventType",
                "eventUrl",
                "eventTime",
                "eventMessage"})
public class AdminPriceLabelUpdateEventMessage implements KafkaEventMessage {

    private String eventId;

    private String eventName;

    private String eventType;

    private String eventUrl;

    @JsonSerialize(using = CustomInstantIsoSerializer.class)
    @JsonDeserialize(using = CustomInstantIsoDeserializer.class)
    private Instant eventTime;

    private List<EventMessage> eventMessages;


    public String getEventId() {
        return eventId;
    }

    public void setEventId(String eventId) {
        this.eventId = eventId;
    }

    public String getEventName() {
        return eventName;
    }

    public void setEventName(String eventName) {
        this.eventName = eventName;
    }

    public String getEventType() {
        return eventType;
    }

    public void setEventType(String eventType) {
        this.eventType = eventType;
    }

    public String getEventUrl() {
        return eventUrl;
    }

    public void setEventUrl(String eventUrl) {
        this.eventUrl = eventUrl;
    }

    public Instant getEventTime() {
        return eventTime;
    }

    public void setEventTime(Instant eventTime) {
        this.eventTime = eventTime;
    }

    public List<EventMessage> getEventMessages() {
        return eventMessages;
    }

    public void setEventMessages(List<EventMessage> eventMessages) {
        this.eventMessages = eventMessages;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;

        if (o == null || getClass() != o.getClass()) return false;

        AdminPriceLabelUpdateEventMessage that = (AdminPriceLabelUpdateEventMessage) o;

        return new EqualsBuilder()
                .append(eventId, that.eventId)
                .append(eventName, that.eventName)
                .append(eventType, that.eventType)
                .append(eventUrl, that.eventUrl)
                .append(eventTime, that.eventTime)
                .append(eventMessages, that.eventMessages)
                .isEquals();
    }

    @Override
    public int hashCode() {
        return new HashCodeBuilder(17, 37)
                .append(eventId)
                .append(eventName)
                .append(eventType)
                .append(eventUrl)
                .append(eventTime)
                .append(eventMessages)
                .toHashCode();
    }

    @Override
    public String toString() {
        return new ToStringBuilder(this)
                .append("eventId", eventId)
                .append("eventName", eventName)
                .append("eventType", eventType)
                .append("eventUrl", eventUrl)
                .append("eventTime", eventTime)
                .append("eventMessages", eventMessages)
                .toString();
    }

    public static class EventMessage {

        private String productId;

        private String labelType;

        public EventMessage() {

        }

        public EventMessage(final String productId, final String labelType) {
            this.productId = productId;
            this.labelType = labelType;
        }

        public String getProductId() {
            return productId;
        }

        public void setProductId(final String productId) {
            this.productId = productId;
        }

        public String getLabelType() {
            return labelType;
        }

        public void setLabelType(final String labelType) {
            this.labelType = labelType;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;

            if (o == null || getClass() != o.getClass()) return false;

            EventMessage that = (EventMessage) o;

            return new EqualsBuilder()
                    .append(productId, that.productId)
                    .append(labelType, that.labelType)
                    .isEquals();
        }

        @Override
        public int hashCode() {
            return new HashCodeBuilder(17, 37)
                    .append(productId)
                    .append(labelType)
                    .toHashCode();
        }

        @Override
        public String toString() {
            return new ToStringBuilder(this)
                    .append("productId", productId)
                    .append("labelType", labelType)
                    .toString();
        }
    }
}
