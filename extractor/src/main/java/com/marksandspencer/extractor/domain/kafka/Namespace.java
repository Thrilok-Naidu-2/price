package com.marksandspencer.extractor.domain.kafka;

import org.springframework.data.annotation.PersistenceConstructor;

public class Namespace {

    private String db;

    private String coll;

    @PersistenceConstructor
    public Namespace(String db, String coll) {
        this.db = db;
        this.coll = coll;
    }

    public String getDb() {
        return db;
    }

    public String getColl() {
        return coll;
    }
}
