package com.marksandspencer.dataextract.service;

import java.util.concurrent.Future;

public interface AsyncExtractor {

	Future<String> startDataExtractForSalesOrgAndPriceListAsync(String salesOrg, String priceList);
}
