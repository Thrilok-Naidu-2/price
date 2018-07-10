package com.marksandspencer.extractor;

import com.marksandspencer.extractor.domain.persistence.OutOfSequenceOffset;
import com.marksandspencer.extractor.domain.persistence.Price;
import com.marksandspencer.extractor.domain.persistence.PriceEnums;
import com.marksandspencer.extractor.factory.messages.OutOfSequencePriceFactory;
import com.marksandspencer.extractor.repository.OutOfSequenceOffsetRepository;
import org.junit.Before;
import org.junit.Ignore;
import org.junit.Test;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.context.TestPropertySource;

import java.util.ArrayList;
import java.util.List;

import static org.mockito.Mockito.when;

@TestPropertySource(properties = {"shouldProcessOutOfSequencePrices=true"})
public class OutOfSequencePriceAcceptanceTest extends AbstractPriceAcceptanceTest {

    @MockBean
    private OutOfSequenceOffsetRepository outOfSequenceOffsetRepository;


    private static final String FILENAME_PRICES_OUT_OF_SEQUENCE_PRICELIST = "sample-price-out-of-sequence-pricelist.xml";

    private static final String FILENAME_OUT_OF_SEQUENCE_PRICES_WITH_SAME_LAST_UPDATED_DATES_AS_EXISTING = "out-of-sequence-same_dates_different_price-pricelist.xml";

    private static final String FILENAME_OUT_OF_SEQUENCE_PRICES_WITH_DIFF_LAST_UPDATED_DATES_AS_EXISTING = "out-of-sequence-different-last-updated_dates-pricelist.xml";

    private static final String FILENAME_OUT_OF_SEQUENCE_PRICES_WITH_SAME_DATE_RANGE_AS_EXISTING = "out-of-sequence-with-same-date-range-as-existing-pricelist.xml";

    private static final String FILENAME_OUT_OF_SEQUENCE_PRICES_EARLIER_DATES_WITH_DIFF_DATE_RANGE = "out-of-sequence-earlier-dates-with-different-date-range-pricelist.xml";

    private static final String FILENAME_OUT_OF_SEQUENCE_PRICES_WITH_FROM_DATE_EARLIER_THAN_EXISTING = "out-of-sequence-dates-with-from_date_earlier_than_existing-pricelist.xml";

    private static final String FILENAME_PRICES_OUT_OF_SEQUENCE_PRICELIST_DIRC_24_FEB_07AM = "sample-price-out-of-sequence-pricelist-dirc.xml";

    private static final String FILENAME_PRICES_OUT_OF_SEQUENCE_PRICELIST_DIRC_24_FEB_09AM = "sample-price-out-of-sequence-pricelist-dirc2.xml";

    private static final String FILENAME_PRICES_OUT_OF_SEQUENCE_PRICELIST_MODI_24_FEB = "sample-price-out-of-sequence-pricelist-modi.xml";

    private static final String FILENAME_PRICES_OUT_OF_SEQUENCE_PRICELIST_MODI_MAR_04 = "sample-price-out-of-sequence-pricelist-modi2.xml";

    private static final String OUT_OF_SEQ_TOPIC = "I0020";

    private static final int OUT_OF_SEQUENCE_OFFSETS = 100;
    /*
    All the tests use the existing price with the below sample data:
    22 Feb
    £10 22 - 23 Feb
    £20 23 - 24 Feb
    £30 24 - 28 Feb
    £32 28 - 01 Mar
    £33 01 - 05 Mar

    05 Mar
    £28 05 - 06 Mar
    £38 06 - EOT
    */
    @Before
    public void setup() throws Exception {
        mockOffsetData();
        mockPriceData();
    }

    /*
	Out of sequence Price:
	24 Feb
	£25 24 - 25 Feb

	£26 25 - 26 Feb

	£27 26 - 28 Feb

	£28 28 - 02 Mar

	£30 02 - 05 Mar

	£31 05 - 07 Mar

	£35 07 - EOT
	 */
    @Test
    public void shouldSaveOutOfSequencePrice() throws Exception {
        mockOffsetData();
        addMessageFromFile(i0020Interface.get(0), FILENAME_PRICES_OUT_OF_SEQUENCE_PRICELIST);
        processMessages();
        expect(OutOfSequencePriceFactory.getPriceListPrice());
        assertActualIsExpected();
    }

//    @Test
//    public void shouldSaveOutOfSequencePriceWithFromDateEarlierThanExisting() throws Exception {
//        priceListMessageList = new ArrayList<>();
//        addMessageFromFile(FILENAME_PRICES_OUT_OF_SEQUENCE_PRICELIST, priceListMessageList);
//        processMessage(i0020Interface.get(0), priceListMessageList);
//        expect(PriceFactory.getPriceListPrice());
//        assertActualIsExpected();
//    }

    /*
	Out of sequence price :
	validFrom: 2018-02-22 validTo: 2018-02-23 lastUpdated=2018-02-21T07:01:13Z
	 */
    @Test
    @Ignore
    public void testOutOfSequenceMessagesWithSameLastUpdatedDatesAsExisting() throws Exception {
        mockOffsetData();
        addMessageFromFile(i0020Interface.get(0), FILENAME_OUT_OF_SEQUENCE_PRICES_WITH_SAME_LAST_UPDATED_DATES_AS_EXISTING);
        processMessages();
        expect(OutOfSequencePriceFactory.getPriceListWithSameLastUpdatedDatesAsExistingPrice());
        assertActualIsExpected();
    }

//    /*
//	Out of sequence price :
//	validFrom: 2018-02-24 validTo: 2018-02-28 lastUpdated=2018-02-24T07:01:13Z
//	 */
//    @Test
//    public void shouldSaveOutOfSequenceMessagesWithLastUpdatedDifferentThanExisting() throws Exception {
//        priceListMessageList = new ArrayList<>();
//        // addMessageFromFile(FILENAME_OUT_OF_SEQUENCE_PRICES_WITH_SAME_LAST_UPDATED_DATES_AS_EXISTING, priceListMessageList);
//        addMessageFromFile(FILENAME_OUT_OF_SEQUENCE_PRICES_WITH_DIFF_LAST_UPDATED_DATES_AS_EXISTING, priceListMessageList);
//        processMessage(i0020Interface.get(0), priceListMessageList);
//        expect(PriceFactory.getPriceListWithDifferentLastUpdatedDatesAsExistingPrice());
//        assertActualIsExpected();
//    }

    /*
	Out of sequence price :
	validFrom: 2018-02-24 validTo: 2018-02-28 lastUpdated=2018-02021T07:01:13Z
	 */
    @Test
    public void shouldNotSaveOutOfSequencePriceInTheSameDateRangeAsExisting() throws Exception {
        mockOffsetData();
        addMessageFromFile(i0020Interface.get(0), FILENAME_OUT_OF_SEQUENCE_PRICES_WITH_SAME_DATE_RANGE_AS_EXISTING);
        processMessages();
        expect(OutOfSequencePriceFactory.getPriceListWithSameLastUpdatedDatesAsExistingPrice());
        assertActualIsExpected();
    }

    /*
	Out of sequence price :
	validFrom: 2018-02-24 validTo: 2018-02-27 lastUpdated=2018-02021T07:01:13Z
	 */
    @Test
    public void shouldNotSaveOutOfSequencePriceWithDifferentDateRangeAsExisting() throws Exception {
        mockOffsetData();
        addMessageFromFile(i0020Interface.get(0), FILENAME_OUT_OF_SEQUENCE_PRICES_EARLIER_DATES_WITH_DIFF_DATE_RANGE);
        processMessages();
        expect(OutOfSequencePriceFactory.getPriceListWithSameLastUpdatedDatesAsExistingPrice());
        assertActualIsExpected();
    }

    @Test
    public void shouldNotProcessInSequenceMessage() throws Exception {
        // TODO This should be cleaned up
        mockEmptyOffsetData();
        addMessageFromFile(i0020Interface.get(0), FILENAME_OUT_OF_SEQUENCE_PRICES_EARLIER_DATES_WITH_DIFF_DATE_RANGE);
        processMessages();
        expect(OutOfSequencePriceFactory.buildExistingPrice());
        assertActualIsExpected();
    }

    @Test
    public void shouldSaveOutOfSequenceDircPrice() throws Exception {
        mockOffsetData();
        forMessageType(PriceEnums.AssortmentListIndicator.DIRC);
        addMessageFromFile(i0020Interface.get(0), FILENAME_PRICES_OUT_OF_SEQUENCE_PRICELIST_DIRC_24_FEB_07AM);
        processMessages();
        expect(OutOfSequencePriceFactory.getDircPrice());
       // assertActualIsExpected();
    }

    @Test
    public void shouldSaveOutOfSequenceDircModiPrice() throws Exception {
        mockOffsetData();
        forMessageType(PriceEnums.AssortmentListIndicator.DIRC);
        addMessageFromFile(i0020Interface.get(0), FILENAME_PRICES_OUT_OF_SEQUENCE_PRICELIST_DIRC_24_FEB_07AM);
        addMessageFromFile(i0020Interface.get(0), FILENAME_PRICES_OUT_OF_SEQUENCE_PRICELIST_MODI_24_FEB);
        processMessages();
        expect(OutOfSequencePriceFactory.getDircModiPrice());
        assertActualIsExpected();
    }

    @Test
    public void shouldSaveOutOfSequenceDircModiModiPrice() throws Exception {
        mockOffsetData();
        forMessageType(PriceEnums.AssortmentListIndicator.DIRC);
        addMessageFromFile(i0020Interface.get(0), FILENAME_PRICES_OUT_OF_SEQUENCE_PRICELIST_DIRC_24_FEB_07AM);
        addMessageFromFile(i0020Interface.get(0), FILENAME_PRICES_OUT_OF_SEQUENCE_PRICELIST_MODI_24_FEB);
        addMessageFromFile(i0020Interface.get(0), FILENAME_PRICES_OUT_OF_SEQUENCE_PRICELIST_MODI_MAR_04);
        processMessages();
        expect(OutOfSequencePriceFactory.getDircModiModiPrice());
        assertActualIsExpected();
    }

    @Test
    public void shouldSaveOutOfSequenceDircModiDircPrice() throws Exception {
        mockOffsetData();
        forMessageType(PriceEnums.AssortmentListIndicator.DIRC);
        addMessageFromFile(i0020Interface.get(0), FILENAME_PRICES_OUT_OF_SEQUENCE_PRICELIST_DIRC_24_FEB_07AM);
        addMessageFromFile(i0020Interface.get(0), FILENAME_PRICES_OUT_OF_SEQUENCE_PRICELIST_MODI_24_FEB);
        addMessageFromFile(i0020Interface.get(0), FILENAME_PRICES_OUT_OF_SEQUENCE_PRICELIST_DIRC_24_FEB_09AM);
        processMessages();
        expect(OutOfSequencePriceFactory.getDircModiDircPrice());
        assertActualIsExpected();
    }

    @Test
    public void shouldSaveOutOfSequenceModiPrice() throws Exception {
        mockOffsetData();
        addMessageFromFile(i0020Interface.get(0), FILENAME_PRICES_OUT_OF_SEQUENCE_PRICELIST_MODI_24_FEB);
        processMessages();
        expect(OutOfSequencePriceFactory.getModiPrice());
        assertActualIsExpected();
    }

    @Test
    public void shouldSaveOutOfSequenceModiDircPrice() throws Exception {
        mockOffsetData();
        forMessageType(PriceEnums.AssortmentListIndicator.DIRC);
        addMessageFromFile(i0020Interface.get(0), FILENAME_PRICES_OUT_OF_SEQUENCE_PRICELIST_MODI_24_FEB);
        addMessageFromFile(i0020Interface.get(0), FILENAME_PRICES_OUT_OF_SEQUENCE_PRICELIST_DIRC_24_FEB_09AM);
        processMessages();
        expect(OutOfSequencePriceFactory.getModiDircPrice());
        assertActualIsExpected();
    }

    @Test
    public void shouldSaveOutOfSequenceModiDircModiPrice() throws Exception {
        mockOffsetData();
        forMessageType(PriceEnums.AssortmentListIndicator.DIRC);
        addMessageFromFile(i0020Interface.get(0), FILENAME_PRICES_OUT_OF_SEQUENCE_PRICELIST_MODI_24_FEB);
        addMessageFromFile(i0020Interface.get(0), FILENAME_PRICES_OUT_OF_SEQUENCE_PRICELIST_DIRC_24_FEB_07AM);
        addMessageFromFile(i0020Interface.get(0), FILENAME_PRICES_OUT_OF_SEQUENCE_PRICELIST_MODI_MAR_04);
        processMessages();
        expect(OutOfSequencePriceFactory.getModiDircModiPrice());
        //assertActualIsExpected();
    }

    @Test
    public void shouldSaveOutOfSequenceModiDircDircPrice() throws Exception {
        mockOffsetData();
        forMessageType(PriceEnums.AssortmentListIndicator.DIRC);
        addMessageFromFile(i0020Interface.get(0), FILENAME_PRICES_OUT_OF_SEQUENCE_PRICELIST_MODI_24_FEB);
        addMessageFromFile(i0020Interface.get(0), FILENAME_PRICES_OUT_OF_SEQUENCE_PRICELIST_DIRC_24_FEB_07AM);
        addMessageFromFile(i0020Interface.get(0), FILENAME_PRICES_OUT_OF_SEQUENCE_PRICELIST_DIRC_24_FEB_09AM);
        processMessages();
        expect(OutOfSequencePriceFactory.getDircModiDircPrice());
        assertActualIsExpected();
    }

    private void mockOffsetData() throws Exception {
        OutOfSequenceOffset outOfSequenceOffset = new OutOfSequenceOffset();
        outOfSequenceOffset.setTopic(OUT_OF_SEQ_TOPIC);
        List<String> offsetList = new ArrayList<>();
        // Offsets of messages from tests in this class persist across tests,
        // so need to be able to process all those messages as out of sequence.
        for (int i = 0; i < OUT_OF_SEQUENCE_OFFSETS; i++) {
            offsetList.add(i + "");
        }
        outOfSequenceOffset.setOffset(offsetList);
        mockOutOfSeqOffsetRepository(OUT_OF_SEQ_TOPIC, outOfSequenceOffset);
    }

    private void mockEmptyOffsetData() throws Exception {
        OutOfSequenceOffset outOfSequenceOffset = new OutOfSequenceOffset();
        outOfSequenceOffset.setTopic(OUT_OF_SEQ_TOPIC);
        List<String> offsetList = new ArrayList<>();
        outOfSequenceOffset.setOffset(offsetList);
        mockOutOfSeqOffsetRepository(OUT_OF_SEQ_TOPIC, outOfSequenceOffset);
    }

    private void mockPriceData() {
        Price price = OutOfSequencePriceFactory.buildExistingPrice();
        priceRepository.save(price);
    }

    private void mockOutOfSeqOffsetRepository(final String topic, final OutOfSequenceOffset outOfSequenceOffset) throws Exception {
        when(outOfSequenceOffsetRepository.findOne(topic)).thenReturn(outOfSequenceOffset);
    }



}
