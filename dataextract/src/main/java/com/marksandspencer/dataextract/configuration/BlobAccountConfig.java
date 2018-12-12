package com.marksandspencer.dataextract.configuration;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;

@Configuration
public class BlobAccountConfig {

    @Value("${storage.blob.account.defaultEndPointProtocol}")
    private String defaultEndPoint;

    @Value("${storage.blob.account.accountName}")
    private String accountName;

    @Value("${storage.blob.account.accountKey}")
    private String accountKey;

    @Value("${storage.blob.account.endPointSuffix}")
    private String endPointSuffix;

    @Value("${storage.blob.resourceContext.parallelExtract.containerName}")
    private String containerName;

    @Value("${storage.blob.resourceContext.parallelExtract.storageAccessPolicyName}")
    private String storageAccessPolicyName;

    @Value("${processing.parallelpriceextract.extractInterval}")
    private String accessExpiryInHours;

    @Value("${processing.parallelpriceextract.priceListByStartDateExtractInterval}")
    private String priceListByStartDateExtractInterval;

    public String getPriceListByStartDateExtractInterval() {
        return priceListByStartDateExtractInterval;
    }

    public String getDefaultEndPoint() {
        return defaultEndPoint;
    }

    public String getAccountName() {
        return accountName;
    }

    public String getAccountKey() {
        return accountKey;
    }

    public String getEndPointSuffix() {
        return endPointSuffix;
    }

    public String getContainerName() {
        return containerName;
    }

    public String getStorageAccessPolicyName() {
        return storageAccessPolicyName;
    }

    public String getAccessExpiryInHours() {
        return accessExpiryInHours;
    }
}
