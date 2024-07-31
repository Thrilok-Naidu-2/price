package com.marksandspencer.extractor.domain.event;


import com.fasterxml.jackson.annotation.JsonProperty;
import org.springframework.data.annotation.PersistenceConstructor;

public class Timestamp {

    @JsonProperty("t")
    private long time;

    @JsonProperty("i")
    private int increment;

    @PersistenceConstructor
    public Timestamp(long time, int increment) {
        this.time = time;
        this.increment = increment;
    }

    private Timestamp() {
        this.time = 0L;
        this.increment = 0;
    }

    public long getT() {
        return time;
    }

    public int getI() {
        return increment;
    }
}
