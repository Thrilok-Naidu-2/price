package com.marksandspencer.dataextract.service;

import com.marksandspencer.dataextract.domain.Price;
import com.marksandspencer.dataextract.domain.RetailPrice;
import com.marksandspencer.dataextract.exception.RuntimeExceptionWrapper;
import com.marksandspencer.dataextract.helper.DataExtractUtils;
import com.marksandspencer.dataextract.mapper.PriceMapper;
import com.marksandspencer.dataextract.repository.DataExtractQueries;
import com.marksandspencer.dataextract.helper.DateUtility;
import com.marksandspencer.dataextract.testdata.PriceFactory;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.runners.MockitoJUnitRunner;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.io.IOException;
import java.text.ParseException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;

import static org.junit.Assert.assertEquals;
import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public class ChunkExtractorTest {

	private static final String JSON_EXTRACT_FILE_PATH = "JSON_EXTRACT_FILE_PATH";

	@Mock
	private DataExtractQueries<RetailPrice> dataExtractQueries;

	@Mock
	private DataExtractUtils dataExtractUtils;

	@InjectMocks
	private ChunkExtractor<RetailPrice> chunkExtractor;

	@Mock
	private	Pageable chunkRequest;

	@Mock
	private Page<RetailPrice> dataChunk;

	@Mock
	private List<RetailPrice> dataList;

	@Mock
	private List<RetailPrice> elements;

	@Mock
	private PriceProcessorHelper priceProcessorHelper;

	@Mock
	private PriceFilterPostProcessor priceFilterPostProcessor;

	List<? extends com.marksandspencer.dataextract.domain.mapper.objects.Price> mappedPrices;

	private ConcurrentHashMap<Pageable, String> chunksWithExtractFiles = new ConcurrentHashMap<>();

	private Date yesterday = DateUtility.getYesterday();

	private List<String> stores = Arrays.asList("Test Store");

	private static final String PRICELIST_VALUE = "21";

	private static final String SALESORG_VALUE = "6000";

	private static final String PRICELIST = "21";

	@Test
	public void extractChunk_success() throws IOException, ParseException {

		when(priceProcessorHelper.getStoresForPriceList(PRICELIST)).thenReturn(stores);
		when(dataExtractQueries.findPriceBySalesOrgAndPriceListForDate(SALESORG_VALUE, PRICELIST_VALUE, yesterday, stores, chunkRequest)).thenReturn(dataChunk);
		when(dataChunk.getContent()).thenReturn(dataList);
		when(priceFilterPostProcessor.filterPrices(dataList, SALESORG_VALUE, PRICELIST, stores)).thenReturn(PriceFactory.buildRetailPriceDataAsList());
		when(dataExtractUtils.createJsonFile(getMappedPrices(PriceFactory.buildRetailPriceDataAsList()))).thenReturn(JSON_EXTRACT_FILE_PATH);

		chunkExtractor.extractChunk(chunkRequest, chunksWithExtractFiles, SALESORG_VALUE, PRICELIST_VALUE, yesterday, stores);

		assertEquals(1, chunksWithExtractFiles.size());
		assertEquals(JSON_EXTRACT_FILE_PATH, chunksWithExtractFiles.get(chunkRequest));
	}

	@Test(expected = RuntimeExceptionWrapper.class)
	public void extractChunk_throwsRuntimeExceptionForCheckedExceptions() throws IOException {
		when(dataExtractQueries.findAll(chunkRequest)).thenReturn(dataChunk);
		when(dataChunk.getContent()).thenReturn(dataList);
		when(dataExtractUtils.createJsonFile(dataList)).thenThrow(new IOException("Test"));

		chunkExtractor.extractChunk(chunkRequest, chunksWithExtractFiles, SALESORG_VALUE, PRICELIST_VALUE, yesterday, stores);
	}

	private List<com.marksandspencer.dataextract.domain.mapper.objects.Price> getMappedPrices(final List<? extends Price> filteredPrices) {
		List<com.marksandspencer.dataextract.domain.mapper.objects.Price> mappedPrices =  new ArrayList<>();
		filteredPrices.forEach( (price) -> mappedPrices.add(PriceMapper.mapPrice(price)) );
		return mappedPrices;
	}
}