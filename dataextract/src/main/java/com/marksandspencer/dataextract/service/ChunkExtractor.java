package com.marksandspencer.dataextract.service;

import com.marksandspencer.dataextract.domain.Price;
import com.marksandspencer.dataextract.exception.RuntimeExceptionWrapper;
import com.marksandspencer.dataextract.helper.DataExtractUtils;
import com.marksandspencer.dataextract.mapper.PriceMapper;
import com.marksandspencer.dataextract.repository.DataExtractQueries;
import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;

public class ChunkExtractor<T extends Price> {

    private final Log logger = LogFactory.getLog(getClass());

    private final DataExtractQueries<T> dataExtractQueries;

    private final DataExtractUtils dataExtractUtils;

    private final PriceFilterPostProcessor priceFilterPostProcessor;

    public ChunkExtractor(DataExtractQueries<T> dataExtractQueries, DataExtractUtils dataExtractUtils, PriceFilterPostProcessor priceFilterPostProcessor) {
        this.dataExtractQueries = dataExtractQueries;
        this.dataExtractUtils = dataExtractUtils;
        this.priceFilterPostProcessor = priceFilterPostProcessor;
    }

    public void extractChunk(Pageable chunkRequest, ConcurrentHashMap<Pageable, String> chunksWithExtractFiles, final String salesOrg,
                             final String priceList, final Date yesterday, final List<String> stores) {
        try {

            Page<T> pagedChunk = dataExtractQueries.findPriceBySalesOrgAndPriceListForDate(salesOrg, priceList, yesterday, stores, chunkRequest);

            List<T> elements = pagedChunk.getContent();

            List<T> filteredPrices = priceFilterPostProcessor.filterPrices(elements, salesOrg, priceList, stores);

            List<? extends com.marksandspencer.dataextract.domain.mapper.objects.Price> mappedPrices = getMappedPrices(filteredPrices);

            String jsonExtractFilePath = dataExtractUtils.createJsonFile(mappedPrices);
            logger.debug("Extract file for chunk [" + chunkRequest.getPageNumber() + "]: " + jsonExtractFilePath);

            chunksWithExtractFiles.put(chunkRequest, jsonExtractFilePath);

        } catch (Throwable throwable) {
            //Need to re-throw the exception as RuntimeException because the caller cannot handle methods references with checked exceptions
            throw new RuntimeExceptionWrapper(throwable);
        }
    }

    private List<com.marksandspencer.dataextract.domain.mapper.objects.Price> getMappedPrices(final List<? extends Price> filteredPrices) {
        List<com.marksandspencer.dataextract.domain.mapper.objects.Price> mappedPrices =  new ArrayList<>();
        filteredPrices.forEach( (price) -> mappedPrices.add(PriceMapper.mapPrice(price)) );
        return mappedPrices;
    }
}
