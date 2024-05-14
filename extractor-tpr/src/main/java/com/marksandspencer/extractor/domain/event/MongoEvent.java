package com.marksandspencer.extractor.domain.event;

import com.fasterxml.jackson.annotation.JsonProperty;
import org.bson.Document;
import org.springframework.data.annotation.PersistenceCreator;

public class MongoEvent {

    @org.springframework.data.annotation.Id
    @JsonProperty("_id")
    private Id id;

    private String operationType;

    private Document fullDocument;

    private Namespace ns;

    private DocumentKey documentKey;

    private ClusterTime clusterTime;

    public MongoEvent() {
        super();
    }

    @PersistenceCreator
    public MongoEvent(Id id, String operationType, Document fullDocument, Namespace ns, DocumentKey documentKey, ClusterTime clusterTime) {
        this.id = id;
        this.operationType = operationType;
        this.fullDocument = fullDocument;
        this.ns = ns;
        this.documentKey = documentKey;
        this.clusterTime = clusterTime;
    }

    public Id getId() {
        return id;
    }

    public String getOperationType() {
        return operationType;
    }

    public Document getFullDocument() {
        return fullDocument;
    }

    public Namespace getNs() {
        return ns;
    }

    public DocumentKey getDocumentKey() {
        return documentKey;
    }

    public ClusterTime getClusterTime() {
        return clusterTime;
    }
}

