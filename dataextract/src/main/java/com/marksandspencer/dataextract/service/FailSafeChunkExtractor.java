package com.marksandspencer.dataextract.service;

import com.marksandspencer.dataextract.domain.Price;
import com.marksandspencer.dataextract.helper.FailSafeProcessor;
import com.marksandspencer.dataextract.helper.FailSafeTask;
import org.springframework.data.domain.Pageable;

import java.util.Date;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;

public class FailSafeChunkExtractor<T extends Price> {

	private final ChunkExtractor<T> chunkExtractor;

	private final FailSafeProcessor failSafeProcessor;

	public FailSafeChunkExtractor(ChunkExtractor<T> chunkExtractor, FailSafeProcessor failSafeProcessor) {
		this.chunkExtractor = chunkExtractor;
		this.failSafeProcessor = failSafeProcessor;
	}

	public void extractChunkRetryIfFails(final Pageable chunkRequest, final ConcurrentHashMap<Pageable, String> chunksWithExtractFiles,
										 final String salesOrg, final String priceList, final Date yesterday, final List<String> stores) {
		failSafeProcessor.execTaskRetryIfFails(new FailSafeTask() {
			@Override
			public void execute() {
				chunkExtractor.extractChunk(chunkRequest, chunksWithExtractFiles, salesOrg, priceList, yesterday, stores);
			}

			@Override
			public String getWarnMessage() {
				return getFailureMessage(chunkRequest);
			}

			@Override
			public String getErrMessage() {
				return getFailureMessage(chunkRequest);
			}
		});
	}

	private String getFailureMessage(Pageable chunkRequest) {
		return "Extract failed for chunk [" + chunkRequest.getPageNumber() + "]";
	}

}
