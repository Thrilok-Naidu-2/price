package com.marksandspencer.helper.product;

import com.marksandspencer.extractor.domain.kafka.I0882Message;
import com.marksandspencer.extractor.util.I0882MessageCreator;
import org.junit.Before;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;

public class ParserUtilsTest {

	public I0882Message message;

	@Before
	public void getMessage() {
		message = I0882MessageCreator.createBareMinimumI0882MessageForI0016();
	}

	@Test
	public void testGetMdHeaderFromI0882MessageNotNull() {
		assertNotNull(ParserUtils.getMdHeaderFromI0882Message(message));
	}

	@Test
	public void testGetMdHeaderFromI0882MessageIsNullForMdHeaderNull() {
		message.getPayload().getFranchiseDataSet().getIdoc().setMdHeader(null);
		assertNull(ParserUtils.getMdHeaderFromI0882Message(message));
	}

	@Test
	public void testGetMdHeaderFromI0882MessageIsNullForIDocNull() {
		message.getPayload().getFranchiseDataSet().setIdoc(null);
		assertNull(ParserUtils.getMdHeaderFromI0882Message(message));
	}

	@Test
	public void testGetMdHeaderFromI0882MessageIsNullForFranchiseDataSetNull() {
		message.getPayload().setFranchiseDataSet(null);
		assertNull(ParserUtils.getMdHeaderFromI0882Message(message));
	}

	@Test
	public void testGetMdHeaderFromI0882MessageIsNullForPayloadNull() {
		message.setPayload(null);
		assertNull(ParserUtils.getMdHeaderFromI0882Message(message));
	}

	@Test
	public void testGetMessageIdocNumber() {
		assertEquals("0000001261199301", ParserUtils.getMessageIDocNumber(message));
	}

	@Test
	public void testGetMessageIdocNumberForPayloadNull() {
		message.setPayload(null);
		assertNull(ParserUtils.getMessageIDocNumber(message));
	}

	@Test
	public void testGetMessageIdocNumberForFranchiseDataSetNull() {
		message.getPayload().setFranchiseDataSet(null);
		assertNull(ParserUtils.getMessageIDocNumber(message));
	}

	@Test
	public void testGetMessageIdocNumberFoIdocNull() {
		message.getPayload().getFranchiseDataSet().setIdoc(null);
		assertNull(ParserUtils.getMessageIDocNumber(message));
	}

	@Test
	public void testGetMessageIdocNumberForIdocMetadataNull() {
		message.getPayload().getFranchiseDataSet().getIdoc().setiDocMetadata(null);
		assertNull(ParserUtils.getMessageIDocNumber(message));
	}

	@Test
	public void testGetMessageIdocNumberForIdocNumNull() {
		message.getPayload().getFranchiseDataSet().getIdoc().getiDocMetadata().setDocNum(null);
		assertNull(ParserUtils.getMessageIDocNumber(message));
	}

}
