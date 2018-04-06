package com.marksandspencer.dataextract.service;

import com.marksandspencer.dataextract.configuration.ChunkedProcessingConfig;
import com.marksandspencer.dataextract.exception.ChunkExtractException;
import com.marksandspencer.dataextract.repository.DataExtractQueries;
import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Date;
import java.util.Map;
import java.util.Set;
import java.util.Comparator;
import java.util.ArrayList;

import static java.lang.Math.max;
import static java.lang.Math.min;
import static java.util.stream.Collectors.toList;
import static org.springframework.util.Assert.notNull;

public class Chunker<T> {

    private final Log logger = LogFactory.getLog(getClass());

    private final DataExtractQueries<T> dataExtractQueries;

    private final ChunkedProcessingConfig chunkedProcessingConfig;

    public Chunker(DataExtractQueries<T> dataExtractQueries, ChunkedProcessingConfig chunkedProcessingConfig) {
        this.dataExtractQueries = dataExtractQueries;
        this.chunkedProcessingConfig = chunkedProcessingConfig;
    }

    public List<Pageable> getChunkRequests(final String nodeId, final String priceList, final Date yesterday, final List<String> stores) {
        long count = dataExtractQueries.count(nodeId, priceList, yesterday, stores);

        int chunkSize = chunkedProcessingConfig.getChunkSize();

        long numberOfChunks = count / chunkSize;

        long lastChunkSize = count % chunkSize;

        numberOfChunks = lastChunkSize > 0 ? numberOfChunks + 1 : numberOfChunks;

        int firstChunkNo = 0;

        //TODO test code should not be mixed with production code. Should be refactored.
        if (chunkedProcessingConfig.getTestMode().isEnabled()) {
            firstChunkNo = chunkedProcessingConfig.getTestMode().getFirstChunkNo();
            int maxNumOfChunks = chunkedProcessingConfig.getTestMode().getMaxNumOfChunks();
            logger.debug("Test mode enabled; firstChunkNo: " + firstChunkNo + "; maxNumOfChunks: " +  maxNumOfChunks);

            numberOfChunks = min(maxNumOfChunks, max(0, numberOfChunks - firstChunkNo));
        }

        logger.debug("Count: " + count + "; Chunk size: " + chunkSize + "; Starting from: " + firstChunkNo + "; Number of chunks: " + numberOfChunks);

        List<Pageable> chunkRequests = new ArrayList<>((int) numberOfChunks);

        for (int index = 0; index < numberOfChunks; index++) {
            chunkRequests.add(new PageRequest(firstChunkNo + index, chunkSize));
        }

        return chunkRequests;
    }

    public void verifyAllChunksSucceeded(List<Pageable> chunkRequests, Map<Pageable, String> chunksWithExtractFiles) {
        notNull(chunkRequests);
        notNull(chunksWithExtractFiles);

        if (chunkRequests.size() != chunksWithExtractFiles.size()) {
            List<Pageable> failedChunks = getFailedChunks(chunkRequests, chunksWithExtractFiles);
            List<Integer> failedChunkIds = failedChunks.stream().map(Pageable::getPageNumber).sorted().collect(toList());
            throw new ChunkExtractException("The following chunk(s) failed: " + failedChunkIds);
        }
    }

    private List<Pageable> getFailedChunks(List<Pageable> chunkRequests, Map<Pageable, String> chunksWithExtractFiles) {
        Set<Pageable> processedChunks = chunksWithExtractFiles.keySet();
        return chunkRequests.stream().filter(pr -> !processedChunks.contains(pr)).collect(toList());
    }


    public List<String> getChunkExtractFilesInOrder(Map<Pageable, String> chunksWithExtractFiles) {
        notNull(chunksWithExtractFiles);

        List<Pageable> chunksInOrder = getChunksInOrder(chunksWithExtractFiles);
        return chunksInOrder.stream().map(chunksWithExtractFiles::get).collect(toList());
    }

    private List<Pageable> getChunksInOrder(Map<Pageable, String> chunksWithExtractFiles) {
        return chunksWithExtractFiles.keySet().stream().sorted(Comparator.comparing(Pageable::getPageNumber)).collect(toList());
    }

}
