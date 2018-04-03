package com.marksandspencer.dataextract.service;

import com.marksandspencer.dataextract.exception.RuntimeExceptionWrapper;
import com.marksandspencer.dataextract.helper.DataExtractUtils;
import com.marksandspencer.dataextract.repository.DataExtractQueries;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.runners.MockitoJUnitRunner;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.io.IOException;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;

import static org.junit.Assert.assertEquals;
import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public class ChunkExtractorTest {

	private static final String JSON_EXTRACT_FILE_PATH = "JSON_EXTRACT_FILE_PATH";

	@Mock
	private DataExtractQueries<String> dataExtractQueries;

	@Mock
	private DataExtractUtils dataExtractUtils;

	@InjectMocks
	private ChunkExtractor<String> chunkExtractor;

	@Mock
	private	Pageable chunkRequest;

	@Mock
	private Page<String> dataChunk;

	@Mock
	private List<String> dataList;

	private ConcurrentHashMap<Pageable, String> chunksWithExtractFiles = new ConcurrentHashMap<>();

	@Test
	public void extractChunk_success() throws IOException {
		when(dataExtractQueries.findAll(chunkRequest)).thenReturn(dataChunk);
		when(dataChunk.getContent()).thenReturn(dataList);
		when(dataExtractUtils.createJsonFile(dataList)).thenReturn(JSON_EXTRACT_FILE_PATH);

		chunkExtractor.extractChunk(chunkRequest, chunksWithExtractFiles);

		assertEquals(1, chunksWithExtractFiles.size());
		assertEquals(JSON_EXTRACT_FILE_PATH, chunksWithExtractFiles.get(chunkRequest));
	}

	@Test(expected = RuntimeExceptionWrapper.class)
	public void extractChunk_throwsRuntimeExceptionForCheckedExceptions() throws IOException {
		when(dataExtractQueries.findAll(chunkRequest)).thenReturn(dataChunk);
		when(dataChunk.getContent()).thenReturn(dataList);
		when(dataExtractUtils.createJsonFile(dataList)).thenThrow(new IOException("Test"));

		chunkExtractor.extractChunk(chunkRequest, chunksWithExtractFiles);
	}

}