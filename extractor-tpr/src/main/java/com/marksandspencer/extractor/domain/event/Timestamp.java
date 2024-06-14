package com.marksandspencer.extractor.domain.event;


import org.springframework.data.annotation.PersistenceConstructor;

public class Timestamp {

    private long t;

    private int i;

    @PersistenceConstructor
    public Timestamp(long t, int i) {
        this.t = t;
        this.i = i;
    }

    private Timestamp() {
        this.t = 0L;
        this.i = 0;
    }

    public long getT() {
        return t;
    }

    public int getI() {
        return i;
    }
}
