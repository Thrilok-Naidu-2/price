package com.marksandspencer.extractor.domain.event;

import com.fasterxml.jackson.annotation.JsonProperty;
import org.springframework.data.annotation.PersistenceCreator;

public class DocumentKey {

    @JsonProperty("_id")
    private String id;

    public DocumentKey() {
        super();
    }

    @PersistenceCreator
    public DocumentKey(String id) {
        this.id = id;
    }
}
