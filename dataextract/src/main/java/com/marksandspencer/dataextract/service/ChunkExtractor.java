package com.marksandspencer.dataextract.service;

import com.marksandspencer.dataextract.exception.RuntimeExceptionWrapper;
import com.marksandspencer.dataextract.helper.DataExtractUtils;
import com.marksandspencer.dataextract.repository.DataExtractQueries;
import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.concurrent.ConcurrentHashMap;

public class ChunkExtractor<T> {

    private final Log logger = LogFactory.getLog(getClass());

    private final DataExtractQueries<T> dataExtractQueries;

    private final DataExtractUtils dataExtractUtils;

    public ChunkExtractor(DataExtractQueries<T> dataExtractQueries, DataExtractUtils dataExtractUtils) {
        this.dataExtractQueries = dataExtractQueries;
        this.dataExtractUtils = dataExtractUtils;
    }

    public void extractChunk(Pageable chunkRequest, ConcurrentHashMap<Pageable, String> chunksWithExtractFiles) {
        try {

          //  dataExtractQueries.findPriceBySalesOrgAndPriceListForDate();

            Page<T> pagedChunk = dataExtractQueries.findAll(chunkRequest);

            List<T> elements = pagedChunk.getContent();

            String jsonExtractFilePath = dataExtractUtils.createJsonFile(elements);
            logger.debug("Extract file for chunk [" + chunkRequest.getPageNumber() + "]: " + jsonExtractFilePath);

            chunksWithExtractFiles.put(chunkRequest, jsonExtractFilePath);

        } catch (Throwable throwable) {
            //Need to re-throw the exception as RuntimeException because the caller cannot handle methods references with checked exceptions
            throw new RuntimeExceptionWrapper(throwable);
        }
    }
}
