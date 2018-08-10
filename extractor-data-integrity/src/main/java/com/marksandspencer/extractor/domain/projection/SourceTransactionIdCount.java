package com.marksandspencer.extractor.domain.projection;

public class SourceTransactionIdCount {
    private String sourceTransactionId;

    private long total;

    public String getSourceTransactionId() {
        return sourceTransactionId;
    }

    public void setSourceTransactionId(final String sourceTransactionId) {
        this.sourceTransactionId = sourceTransactionId;
    }

    public long getTotal() {
        return total;
    }

    public void setTotal(final long total) {
        this.total = total;
    }

}
