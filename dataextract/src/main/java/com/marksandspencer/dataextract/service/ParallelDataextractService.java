package com.marksandspencer.dataextract.service;

import com.marksandspencer.dataextract.domain.PriceRequest;
import com.marksandspencer.dataextract.domain.status.DataExtractStatus;

public interface ParallelDataextractService {

    DataExtractStatus extractData(final PriceRequest priceRequest);

}
