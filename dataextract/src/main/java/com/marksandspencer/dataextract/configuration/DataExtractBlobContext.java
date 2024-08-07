package com.marksandspencer.dataextract.configuration;

import com.marksandspencer.blob.model.BlobContext;

public class DataExtractBlobContext extends BlobContext {

    public DataExtractBlobContext(String blobName, String storageAccessPolicyName, String containerName, ParallelExtractProcessingConfig processingConfig) {
        super(blobName, storageAccessPolicyName, containerName, getAccessPolicyDuration(processingConfig.getExtractInterval()));
    }

    private static int getAccessPolicyDuration(int extractInterval) {
        return extractInterval + 1;
    }
}
