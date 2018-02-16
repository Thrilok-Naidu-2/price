package com.marksandspencer.dataextract.configuration;

import com.marksandspencer.blob.account.StorageAccountManager;
import com.marksandspencer.blob.config.StorageAccountConfig;
import com.marksandspencer.blob.service.CloudBlobService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class BlobStorageConfig {

    @Bean
    public StorageAccountConfig storageAccountConfig(@Value("${storage.blob.account.defaultEndPointProtocol}") final String defaultEndPoint,
                                               @Value("${storage.blob.account.accountName}") final String accountName,
                                               @Value("${storage.blob.account.accountKey}") final String accountKey,
                                               @Value("${storage.blob.account.endPointSuffix}") final String endPointSuffix) {
        return new StorageAccountConfig(defaultEndPoint, accountName, accountKey, endPointSuffix);
    }

    @Bean
    public StorageAccountManager storageAccountManager(StorageAccountConfig storageAccountConfig) {
        return new StorageAccountManager(storageAccountConfig);
    }

    @Bean
    public CloudBlobService cloudBlobService(StorageAccountManager storageAccountManager) {
        return new CloudBlobService(storageAccountManager);
    }

}
