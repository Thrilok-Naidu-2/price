package com.marksandspencer.dataextract.service;

import com.marksandspencer.dataextract.configuration.ChunkedProcessingConfig;
import com.marksandspencer.dataextract.exception.ChunkExtractException;
import com.marksandspencer.dataextract.helper.DateUtility;
import com.marksandspencer.dataextract.repository.DataExtractQueries;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.runners.MockitoJUnitRunner;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Date;
import java.util.Map;
import java.util.HashMap;
import java.util.ArrayList;
import java.util.Arrays;

import static org.junit.Assert.assertThat;
import static org.junit.Assert.fail;
import static org.mockito.Mockito.when;
import static java.util.Arrays.asList;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.endsWith;
import static org.hamcrest.Matchers.empty;
import static org.hamcrest.Matchers.equalTo;

@RunWith(MockitoJUnitRunner.class)
public class ChunkerTest {

	private static final int CHUNK_SIZE = 100;

	private static final String CHUNK_FILE_1 = "chunkFile1";

	private static final String CHUNK_FILE_2 = "chunkFile2";

	private static final String CHUNK_FILE_3 = "chunkFile3";

	private static final String PRICELIST_VALUE = "21";

	private static final String SALESORG_VALUE = "6000";

	private Date yesterday = DateUtility.getYesterday();

	private List<String> stores = Arrays.asList("Test Store");

	@Mock
	private DataExtractQueries<?> dataExtractQueries;

	@Mock
	private ChunkedProcessingConfig chunkedProcessingConfig;

	@Mock
	private ChunkedProcessingConfig.TestMode testMode;

	@InjectMocks
	private Chunker<?> chunker;

	private Pageable chunkRequest1 = new PageRequest(0, CHUNK_SIZE);

	private Pageable chunkRequest2 = new PageRequest(1, CHUNK_SIZE);

	private Pageable chunkRequest3 = new PageRequest(2, CHUNK_SIZE);

	@Before
	public void setup() {
		when(chunkedProcessingConfig.getChunkSize()).thenReturn(CHUNK_SIZE);
		when(chunkedProcessingConfig.getTestMode()).thenReturn(testMode);
		when(testMode.isEnabled()).thenReturn(false);
	}

	@Test
	public void getChunkRequests_noChunkIfNoElement() {
		when(dataExtractQueries.count(SALESORG_VALUE, PRICELIST_VALUE, yesterday, stores)).thenReturn(0L);

		List<Pageable> chunkRequests = chunker.getChunkRequests(SALESORG_VALUE, PRICELIST_VALUE, yesterday, stores);

		assertThat(chunkRequests.size(), is(0));
	}

	@Test
	public void getChunkRequests_lessElementsThenChunkSize() {
		int numberOfElements = 57;

		when(dataExtractQueries.count(SALESORG_VALUE, PRICELIST_VALUE, yesterday, stores)).thenReturn((long) numberOfElements);

		List<Pageable> chunkRequests = chunker.getChunkRequests(SALESORG_VALUE, PRICELIST_VALUE, yesterday, stores);

		assertThat(chunkRequests.size(), is(1));
	}

	@Test
	public void getChunkRequests_allElementsAreMultipleOfChunkSize() {
		int multiple = 3;

		when(dataExtractQueries.count(SALESORG_VALUE, PRICELIST_VALUE, yesterday, stores)).thenReturn((long) multiple * CHUNK_SIZE);

		List<Pageable> chunkRequests = chunker.getChunkRequests(SALESORG_VALUE, PRICELIST_VALUE, yesterday, stores);

		assertThat(chunkRequests.size(), is(multiple));
	}

	@Test
	public void getChunkRequests_lastChunkIsNotFull() {
		int multiple = 3;
		int numberOfElements = (CHUNK_SIZE * multiple) + 2;

		when(dataExtractQueries.count(SALESORG_VALUE, PRICELIST_VALUE, yesterday, stores)).thenReturn((long) numberOfElements);

		List<Pageable> chunkRequests = chunker.getChunkRequests(SALESORG_VALUE, PRICELIST_VALUE, yesterday, stores);

		assertThat(chunkRequests.size(), is(multiple + 1));
	}

	@Test
	public void getChunkRequests_chunkSizeAndNumberIsSetProperly() {
		int multiple = 3;
		int numberOfElements = (CHUNK_SIZE * multiple) + 2;

		when(dataExtractQueries.count(SALESORG_VALUE, PRICELIST_VALUE, yesterday, stores)).thenReturn((long) numberOfElements);

		List<Pageable> chunkRequests = chunker.getChunkRequests(SALESORG_VALUE, PRICELIST_VALUE, yesterday, stores);

		int numberOfChunkRequests = chunkRequests.size();

		assertThat(numberOfChunkRequests, is(multiple + 1));

		for (int index = 0; index < numberOfChunkRequests; index++) {
			Pageable pageable = chunkRequests.get(index);
			assertThat(pageable.getPageNumber(), is(index));
			assertThat(pageable.getPageSize(), is(CHUNK_SIZE));
		}
	}

	@Test
	public void getChunkRequests_testMode_firstChunkNumberLessThenLastChunkNo() {
		int multiple = 3;
		int numberOfElements = (CHUNK_SIZE * multiple);

		when(dataExtractQueries.count(SALESORG_VALUE, PRICELIST_VALUE, yesterday, stores)).thenReturn((long) numberOfElements);

		when(chunkedProcessingConfig.getTestMode().isEnabled()).thenReturn(true);
		when(chunkedProcessingConfig.getTestMode().getFirstChunkNo()).thenReturn(1);
		when(chunkedProcessingConfig.getTestMode().getMaxNumOfChunks()).thenReturn(Integer.MAX_VALUE);

		List<Pageable> chunkRequests = chunker.getChunkRequests(SALESORG_VALUE, PRICELIST_VALUE, yesterday, stores);

		assertThat(chunkRequests.size(), is(2));
		assertThat(chunkRequests.get(0).getPageNumber(), is(1));
	}

	@Test
	public void getChunkRequests_testMode_firstChunkNumberEqualsToLastChunkNo() {
		int multiple = 3;
		int numberOfElements = (CHUNK_SIZE * multiple);

		when(dataExtractQueries.count(SALESORG_VALUE, PRICELIST_VALUE, yesterday, stores)).thenReturn((long) numberOfElements);

		when(chunkedProcessingConfig.getTestMode().isEnabled()).thenReturn(true);
		when(chunkedProcessingConfig.getTestMode().getFirstChunkNo()).thenReturn(2);
		when(chunkedProcessingConfig.getTestMode().getMaxNumOfChunks()).thenReturn(Integer.MAX_VALUE);

		List<Pageable> chunkRequests = chunker.getChunkRequests(SALESORG_VALUE, PRICELIST_VALUE, yesterday, stores);

		assertThat(chunkRequests.size(), is(1));
		assertThat(chunkRequests.get(0).getPageNumber(), is(2));
	}

	@Test
	public void getChunkRequests_testMode_firstChunkNumberGreaterThenLastChunkNo() {
		int multiple = 3;
		int numberOfElements = (CHUNK_SIZE * multiple);

		when(dataExtractQueries.count(SALESORG_VALUE, PRICELIST_VALUE, yesterday, stores)).thenReturn((long) numberOfElements);

		when(chunkedProcessingConfig.getTestMode().isEnabled()).thenReturn(true);
		when(chunkedProcessingConfig.getTestMode().getFirstChunkNo()).thenReturn(3);
		when(chunkedProcessingConfig.getTestMode().getMaxNumOfChunks()).thenReturn(Integer.MAX_VALUE);

		List<Pageable> chunkRequests = chunker.getChunkRequests(SALESORG_VALUE, PRICELIST_VALUE, yesterday, stores);

		assertThat(chunkRequests.size(), is(0));
	}

	@Test
	public void getChunkRequests_testMode_limitIsLessThenNumberOfChunks() {
		int multiple = 3;
		int numberOfElements = (CHUNK_SIZE * multiple);

		when(dataExtractQueries.count(SALESORG_VALUE, PRICELIST_VALUE, yesterday, stores)).thenReturn((long) numberOfElements);

		when(chunkedProcessingConfig.getTestMode().isEnabled()).thenReturn(true);
		when(chunkedProcessingConfig.getTestMode().getFirstChunkNo()).thenReturn(0);
		when(chunkedProcessingConfig.getTestMode().getMaxNumOfChunks()).thenReturn(2);

		List<Pageable> chunkRequests = chunker.getChunkRequests(SALESORG_VALUE, PRICELIST_VALUE, yesterday, stores);

		assertThat(chunkRequests.size(), is(2));
		assertThat(chunkRequests.get(0).getPageNumber(), is(0));
	}

	@Test
	public void getChunkRequests_testMode_limitEqualsToNumberOfChunks() {
		int multiple = 3;
		int numberOfElements = (CHUNK_SIZE * multiple);

		when(dataExtractQueries.count(SALESORG_VALUE, PRICELIST_VALUE, yesterday, stores)).thenReturn((long) numberOfElements);

		when(chunkedProcessingConfig.getTestMode().isEnabled()).thenReturn(true);
		when(chunkedProcessingConfig.getTestMode().getFirstChunkNo()).thenReturn(0);
		when(chunkedProcessingConfig.getTestMode().getMaxNumOfChunks()).thenReturn(3);

		List<Pageable> chunkRequests = chunker.getChunkRequests(SALESORG_VALUE, PRICELIST_VALUE, yesterday, stores);

		assertThat(chunkRequests.size(), is(3));
		assertThat(chunkRequests.get(0).getPageNumber(), is(0));
	}

	@Test
	public void getChunkRequests_testMode_limitIsMoreThenNumberOfChunks() {
		int multiple = 3;
		int numberOfElements = (CHUNK_SIZE * multiple);

		when(dataExtractQueries.count(SALESORG_VALUE, PRICELIST_VALUE, yesterday, stores)).thenReturn((long) numberOfElements);

		when(chunkedProcessingConfig.getTestMode().isEnabled()).thenReturn(true);
		when(chunkedProcessingConfig.getTestMode().getFirstChunkNo()).thenReturn(0);
		when(chunkedProcessingConfig.getTestMode().getMaxNumOfChunks()).thenReturn(4);

		List<Pageable> chunkRequests = chunker.getChunkRequests(SALESORG_VALUE, PRICELIST_VALUE, yesterday, stores);

		assertThat(chunkRequests.size(), is(3));
		assertThat(chunkRequests.get(0).getPageNumber(), is(0));
	}

	@Test
	public void verifyAllChunksSucceeded_noChunks() {
		List<Pageable> chunkRequests = new ArrayList<>();
		Map<Pageable, String> chunksWithExtractFiles = new HashMap<>();

		chunker.verifyAllChunksSucceeded(chunkRequests, chunksWithExtractFiles);
	}

	@Test
	public void verifyAllChunksSucceeded_allChunkFilesArePresent() {
		List<Pageable> chunkRequests = asList(chunkRequest1, chunkRequest2, chunkRequest3);
		Map<Pageable, String> chunksWithExtractFiles = new HashMap<>();
		chunksWithExtractFiles.put(chunkRequest1, CHUNK_FILE_1);
		chunksWithExtractFiles.put(chunkRequest2, CHUNK_FILE_2);
		chunksWithExtractFiles.put(chunkRequest3, CHUNK_FILE_3);

		chunker.verifyAllChunksSucceeded(chunkRequests, chunksWithExtractFiles);
	}

	@Test
	public void verifyAllChunksSucceeded_someChunkFilesAreMissing() {
		List<Pageable> chunkRequests = asList(chunkRequest1, chunkRequest2, chunkRequest3);
		Map<Pageable, String> chunksWithExtractFiles = new HashMap<>();
		chunksWithExtractFiles.put(chunkRequest1, CHUNK_FILE_1);
		chunksWithExtractFiles.put(chunkRequest3, CHUNK_FILE_3);

		try {
			chunker.verifyAllChunksSucceeded(chunkRequests, chunksWithExtractFiles);
			fail("ChunkExtractException expected");
		} catch (ChunkExtractException exception) {
			assertThat(exception.getMessage(), endsWith("[1]"));
		}
	}

	@Test
	public void getChunkExtractFilesInOrder_noChunkFiles() {
		Map<Pageable, String> chunksWithExtractFiles = new HashMap<>();

		List<String> chunkExtractFilesInOrder = chunker.getChunkExtractFilesInOrder(chunksWithExtractFiles);

		assertThat(chunkExtractFilesInOrder, empty());
	}

	@Test
	public void getChunkExtractFilesInOrder_hasChunkFiles() {
		Map<Pageable, String> chunksWithExtractFiles = new HashMap<>();
		chunksWithExtractFiles.put(chunkRequest2, CHUNK_FILE_2);
		chunksWithExtractFiles.put(chunkRequest1, CHUNK_FILE_1);
		chunksWithExtractFiles.put(chunkRequest3, CHUNK_FILE_3);

		List<String> chunkExtractFilesInOrder = chunker.getChunkExtractFilesInOrder(chunksWithExtractFiles);

		List<String> expectedFilesOrder = asList(CHUNK_FILE_1, CHUNK_FILE_2, CHUNK_FILE_3);

		assertThat(chunkExtractFilesInOrder, equalTo(expectedFilesOrder));
	}

}