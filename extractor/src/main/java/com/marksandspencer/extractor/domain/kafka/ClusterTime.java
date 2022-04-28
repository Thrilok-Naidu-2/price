package com.marksandspencer.extractor.domain.kafka;

import com.fasterxml.jackson.annotation.JsonProperty;
import org.springframework.data.annotation.PersistenceConstructor;

public class ClusterTime {

    @JsonProperty("$timestamp")
    private Timestamp timestamp;

    @PersistenceConstructor
    public ClusterTime(Timestamp timestamp) {
        this.timestamp = timestamp;
    }
}
