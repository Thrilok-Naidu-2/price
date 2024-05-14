package com.marksandspencer.extractor.domain.event;

import com.fasterxml.jackson.annotation.JsonProperty;
import org.springframework.data.annotation.PersistenceConstructor;

public class ClusterTime {

    @JsonProperty("$timestamp")
    private Timestamp timestamp;

    public ClusterTime() {
        super();
    }

    @PersistenceConstructor
    public ClusterTime(Timestamp timestamp) {
        this.timestamp = timestamp;
    }
}
