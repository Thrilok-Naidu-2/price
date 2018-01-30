package com.marksandspencer.dataextract.service;

import com.marksandspencer.dataextract.domain.status.DataExtractStatus;

public interface DataExtractService {

    //DataExtractStatus extractData();

    DataExtractStatus extractDataBySalesOrg(String salesOrg, String priceList);
}
