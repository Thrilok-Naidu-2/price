package com.marksandspencer.extractor.domain.event;


import com.fasterxml.jackson.annotation.JsonProperty;
import org.springframework.data.annotation.PersistenceCreator;

public class Id {

    @JsonProperty("_data")
    private String data;

    public Id() {
        super();
    }

    @PersistenceCreator
    public Id(String data) {
        this.data = data;
    }

    public String getData() {
        return data;
    }
}
