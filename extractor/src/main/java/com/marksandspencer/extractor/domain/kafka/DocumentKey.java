package com.marksandspencer.extractor.domain.kafka;

import com.fasterxml.jackson.annotation.JsonProperty;
import org.springframework.data.annotation.PersistenceConstructor;

public class DocumentKey {

    @JsonProperty("_id")
    private String id;

    @PersistenceConstructor
    public DocumentKey(String id) {
        this.id = id;
    }
}
