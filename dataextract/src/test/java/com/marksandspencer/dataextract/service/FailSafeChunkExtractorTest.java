package com.marksandspencer.dataextract.service;

import com.marksandspencer.dataextract.helper.FailSafeProcessor;
import com.marksandspencer.dataextract.helper.FailSafeTask;
import com.marksandspencer.dataextract.helper.DateUtility;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.runners.MockitoJUnitRunner;
import org.springframework.data.domain.Pageable;

import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;

import static org.apache.commons.lang3.StringUtils.isNotBlank;
import static org.junit.Assert.assertTrue;
import static org.mockito.Mockito.verify;

@RunWith(MockitoJUnitRunner.class)
public class FailSafeChunkExtractorTest {

	@Mock
	private ChunkExtractor<?> chunkExtractor;

	@Mock
	private FailSafeProcessor failSafeProcessor;

	@InjectMocks
	private FailSafeChunkExtractor<?> failSafeChunkExtractor;

	@Mock
	private Pageable chunkRequest;

	@Mock
	private ConcurrentHashMap<Pageable, String> chunksWithExtractFiles;

	private Date yesterday = DateUtility.getYesterday();

	private List<String> stores = Arrays.asList("Test Store");

	private static final String PRICELIST_VALUE = "21";

	private static final String SALESORG_VALUE = "6000";

	@Test
	public void setExtractStatusRetryIfFails() {

		failSafeChunkExtractor.extractChunkRetryIfFails(chunkRequest, chunksWithExtractFiles, SALESORG_VALUE, PRICELIST_VALUE, yesterday, stores);

		ArgumentCaptor<FailSafeTask> argumentCaptor = ArgumentCaptor.forClass(FailSafeTask.class);
		verify(failSafeProcessor).execTaskRetryIfFails(argumentCaptor.capture());
		FailSafeTask failSafeTask = argumentCaptor.getValue();

		failSafeTask.execute();
		verify(chunkExtractor).extractChunk(chunkRequest, chunksWithExtractFiles, SALESORG_VALUE, PRICELIST_VALUE, yesterday, stores);

		String warnMessage = failSafeTask.getWarnMessage();
		assertTrue(isNotBlank(warnMessage));

		String errMessage = failSafeTask.getErrMessage();
		assertTrue(isNotBlank(errMessage));
	}

}