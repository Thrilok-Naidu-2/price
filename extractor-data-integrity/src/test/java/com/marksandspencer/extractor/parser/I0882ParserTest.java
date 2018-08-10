package com.marksandspencer.extractor.parser;

import com.marksandspencer.extractor.constants.DataIntegrityConstants;
import com.marksandspencer.extractor.domain.enums.InterfaceType;
import com.marksandspencer.extractor.domain.kafka.I0882Message;
import com.marksandspencer.extractor.domain.persistence.DataIntegrityResult;
import com.marksandspencer.extractor.factory.DataIntegrityResultFactory;
import com.marksandspencer.extractor.processor.DataIntegrityProcessor;
import com.marksandspencer.extractor.processor.PriceDataIntegrityProcessor;
import com.marksandspencer.extractor.util.I0882MessageCreator;
import com.marksandspencer.utils.xstream.CommonUtils;
import org.junit.BeforeClass;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.ExpectedException;

import java.time.Instant;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.mockito.Matchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

public class I0882ParserTest {

	private final DataIntegrityProcessor priceDataIntegrityProcessor = mock(PriceDataIntegrityProcessor.class);

	private final CommonUtils commonUtils = mock(CommonUtils.class);

	private final I0882Parser i0882Parser = new I0882Parser(commonUtils, priceDataIntegrityProcessor);

	@Rule
	public ExpectedException expectedEx = ExpectedException.none();

	final List<DataIntegrityResult> defaultDataIntegrityResultsList = DataIntegrityResultFactory.createDataIntegrityResultsListForI0016();

	public static I0882Message message;

	public static I0882Message locationMessage;

	public static I0882Message messageWithoutMdInterface;

	public static I0882Message messageWithoutMdHeader;

	public static I0882Message messageWithInvalidDateRange;

	public static I0882Message messageWithDateRangeExceedsMaximum;


	@BeforeClass
	public static void getMessage() {
		message = I0882MessageCreator.createBareMinimumI0882MessageForI0016();
		locationMessage = I0882MessageCreator.createBareMinimumI0882MessageForI0006();
		messageWithoutMdInterface = I0882MessageCreator.createI0882MessageWithoutMdInterface();
		messageWithoutMdHeader = I0882MessageCreator.createI0882MessageWithoutMdHeader();
		messageWithInvalidDateRange = I0882MessageCreator.createI0882MessageWithInvalidDateRange();
		messageWithDateRangeExceedsMaximum = I0882MessageCreator.createI0882MessageWithDateRangeExceedsMaximum();
	}

	@Test
	public void testParseMessageToDataIntegrityResult() throws Exception {
		when(priceDataIntegrityProcessor.getDataIntegrityResult(
				any(I0882Message.MdInterface.class), any(Instant.class), any(Instant.class)
		)).thenReturn(defaultDataIntegrityResultsList.get(0));
		final List<DataIntegrityResult> actualResults = i0882Parser.parseMessageToDataIntegrityResult(message);
		assertEquals(1, actualResults.size());
		assertEquals("ZMDB_ARTMAS05_0000001261199301", actualResults.get(0).getSourceTransactionId());
	}

	@Test
	public void testParseMessageToDataIntegrityResultWithoutMdHeader() throws Exception {
		when(priceDataIntegrityProcessor.getDataIntegrityResult(
				any(I0882Message.MdInterface.class), any(Instant.class), any(Instant.class)
		)).thenReturn(defaultDataIntegrityResultsList.get(0));
		expectedEx.expect(Exception.class);
		expectedEx.expectMessage(DataIntegrityConstants.MSG_MD_HEADER_IS_NULL_OR_EMPTY);
		final List<DataIntegrityResult> actualResults = i0882Parser.parseMessageToDataIntegrityResult(messageWithoutMdHeader);
		assertNull(actualResults);
	}

	@Test
	public void testParseMessageToDataIntegrityResultWithoutMdInterface() throws Exception {
		when(priceDataIntegrityProcessor.getDataIntegrityResult(
				any(I0882Message.MdInterface.class), any(Instant.class), any(Instant.class)
		)).thenReturn(defaultDataIntegrityResultsList.get(0));
		expectedEx.expect(Exception.class);
		expectedEx.expectMessage(DataIntegrityConstants.MSG_MD_INTERFACE_IS_NULL_OR_EMPTY);
		final List<DataIntegrityResult> actualResults = i0882Parser.parseMessageToDataIntegrityResult(messageWithoutMdInterface);
		assertNull(actualResults);
	}

	@Test
	public void testParseMessageToDataIntegrityResultForI0006() throws Exception {
		when(priceDataIntegrityProcessor.getDataIntegrityResult(
				any(I0882Message.MdInterface.class), any(Instant.class), any(Instant.class)
		)).thenReturn(defaultDataIntegrityResultsList.get(0));
		final List<DataIntegrityResult> actualResults = i0882Parser.parseMessageToDataIntegrityResult(locationMessage);
		verify(priceDataIntegrityProcessor, times(0)).getDataIntegrityResult(
				any(I0882Message.MdInterface.class), any(Instant.class), any(Instant.class)
		);
		assertEquals(2, actualResults.size());
		assertEquals(InterfaceType.I0006, actualResults.get(0).getInterfaceType());
		assertEquals(InterfaceType.I0006, actualResults.get(1).getInterfaceType());
		assertEquals("CLFMAS01_0000001261199686", actualResults.get(0).getSourceTransactionId());
		assertEquals("CLSMAS03_0000001261199686", actualResults.get(1).getSourceTransactionId());
	}

	@Test
	public void testParseMessageToDataIntegrityResultWithInvalidDateRange() throws Exception {
		when(priceDataIntegrityProcessor.getDataIntegrityResult(
				any(I0882Message.MdInterface.class), any(Instant.class), any(Instant.class)
		)).thenReturn(defaultDataIntegrityResultsList.get(0));
		expectedEx.expect(Exception.class);
		expectedEx.expectMessage(DataIntegrityConstants.MSG_AS_DATE_RANGE_EXCEEDS_MAXIMUM_DAYS_OR_IS_INVALID);
		final List<DataIntegrityResult> actualResults = i0882Parser.parseMessageToDataIntegrityResult(messageWithInvalidDateRange);
		assertNull(actualResults);
	}

	@Test
	public void testParseMessageToDataIntegrityResultWithDateRangeExceedsMaximum() throws Exception {
		when(priceDataIntegrityProcessor.getDataIntegrityResult(
				any(I0882Message.MdInterface.class), any(Instant.class), any(Instant.class)
		)).thenReturn(defaultDataIntegrityResultsList.get(0));
		expectedEx.expect(Exception.class);
		expectedEx.expectMessage(DataIntegrityConstants.MSG_AS_DATE_RANGE_EXCEEDS_MAXIMUM_DAYS_OR_IS_INVALID);
		final List<DataIntegrityResult> actualResults = i0882Parser.parseMessageToDataIntegrityResult(messageWithDateRangeExceedsMaximum);
		assertNull(actualResults);
	}

	@Test
	public void testParseMessageToDataIntegrityResultWithInvalidFranchiseName() throws Exception {
		when(priceDataIntegrityProcessor.getDataIntegrityResult(
				any(I0882Message.MdInterface.class), any(Instant.class), any(Instant.class)
		)).thenReturn(defaultDataIntegrityResultsList.get(0));
		expectedEx.expect(Exception.class);
		expectedEx.expectMessage(DataIntegrityConstants.MSG_AS_FRANCHISE_NAME_INVALID);
		I0882Message i0882Message = message;
		i0882Message.getPayload().getFranchiseDataSet().getIdoc().getMdHeader().setFranchiseName("NOT_ES");
		final List<DataIntegrityResult> actualResults = i0882Parser.parseMessageToDataIntegrityResult(i0882Message);
		assertNull(actualResults);
	}
}