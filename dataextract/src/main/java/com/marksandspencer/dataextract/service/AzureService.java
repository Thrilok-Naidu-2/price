package com.marksandspencer.dataextract.service;

import com.marksandspencer.dataextract.domain.status.DataExtractStatus;

public interface AzureService {

    DataExtractStatus callAzureCli(String salesOrg, String priceList);
}
