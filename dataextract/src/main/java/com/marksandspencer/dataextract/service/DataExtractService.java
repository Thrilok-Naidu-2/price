package com.marksandspencer.dataextract.service;

import com.marksandspencer.dataextract.domain.status.DataExtractStatus;

public interface DataExtractService {

    DataExtractStatus extractDataBySalesOrg(String salesOrg, String priceList);

    DataExtractStatus extractWholesaleDataBySalesOrg(String salesOrg, String priceList);


}
