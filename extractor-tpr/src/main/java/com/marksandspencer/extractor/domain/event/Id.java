package com.marksandspencer.extractor.domain.event;


import com.fasterxml.jackson.annotation.JsonProperty;
import org.springframework.data.annotation.PersistenceConstructor;

public class Id {

    @JsonProperty("_data")
    private String data;

    @PersistenceConstructor
    public Id(String data) {
        this.data = data;
    }

    public String getData() {
        return data;
    }
}
