package com.marksandspencer.extractor.domain.event;

import org.springframework.data.annotation.PersistenceCreator;

public class Namespace {

    private String db;

    private String coll;

    public Namespace() {
        super();
    }

    @PersistenceCreator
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
