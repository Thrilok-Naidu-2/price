package com.marksandspencer.dataextract.helper;

import com.marksandspencer.blob.service.BlobManager;
import com.marksandspencer.blob.service.CloudBlobService;
import com.marksandspencer.dataextract.configuration.DataExtractBlobContext;
import com.marksandspencer.dataextract.configuration.ParallelExtractProcessingConfig;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class ParallelDataExtractUtils {

    @Value("${storage.blob.resourceContext.parallelExtract.storageAccessPolicyName}")
    public String storageAccessPolicyName;

    @Value("${storage.blob.resourceContext.parallelExtract.containerName}")
    public String containerName;

    @Autowired
    public ParallelExtractProcessingConfig processingConfig;

    @Autowired
    public CloudBlobService cloudBlobService;

    public String getSharedAccessUrl(final String name) {
        final DataExtractBlobContext blobContext = getDataextractBlobContext(name);
        final BlobManager blobManager = getBlobManager(blobContext);
        return blobManager.getSharedAccessSignatureUriWithPolicy();
    }

    private DataExtractBlobContext getDataextractBlobContext(final String name) {
        return new DataExtractBlobContext(name, storageAccessPolicyName, containerName, processingConfig);
    }

    public String getSizeTolerance() {

        return processingConfig.getSizeTolerance();
    }

    private BlobManager getBlobManager(final DataExtractBlobContext blobContext) {
        return new BlobManager(cloudBlobService, blobContext);
    }

}
