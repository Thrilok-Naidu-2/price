package com.marksandspencer.extractor.outofsequence;

import com.marksandspencer.extractor.AbstractPriceAcceptanceTest;
import com.marksandspencer.extractor.domain.persistence.Price;
import com.marksandspencer.extractor.factory.messages.OutOfSequencePriceFactory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.test.context.TestPropertySource;

@TestPropertySource(properties = { "shouldProcessOutOfSequencePrices=true" })
@DisplayName("Out Of Sequence Price Acceptance Test")
public class OutOfSequencePriceAcceptanceTest extends AbstractPriceAcceptanceTest {

    private static final String BASE_DIRECTORY = "outOfSequence";

    private static final String FILENAME_PRICES_OUT_OF_SEQUENCE_PRICELIST = BASE_DIRECTORY + "/sample-price-out-of-sequence-pricelist.xml";

    private static final String FILENAME_VKA0_PRICES_OUT_OF_SEQUENCE_PRICELIST = BASE_DIRECTORY + "/sample-vka0-price-out-of-sequence-pricelist.xml";

    private static final String FILENAME_VKA0_AND_VKP0_PRICES_OUT_OF_SEQUENCE_PRICELIST = BASE_DIRECTORY + "/sample-vka0-and-vkp0-price-out-of-sequence-pricelist.xml";

    private static final String FILENAME_MULTIPLE_VKA0_AND_VKP0_PRICES_OUT_OF_SEQUENCE_PRICELIST = BASE_DIRECTORY + "/sample-multiple-vka0-and-vkp0-price-out-of-sequence-pricelist.xml";

    private static final String FILENAME_OVERLAPPING_VKA0_AND_VKP0_PRICES_OUT_OF_SEQUENCE_PRICELIST = BASE_DIRECTORY + "/sample-overlapping-vka0-and-vkp0-price-out-of-sequence-pricelist.xml";

    private static final String FILENAME_OUT_OF_SEQUENCE_PRICES_WITH_SAME_LAST_UPDATED_DATES_AS_EXISTING = BASE_DIRECTORY + "/out-of-sequence-same_dates_different_price-pricelist.xml";

    private static final String FILENAME_OUT_OF_SEQUENCE_PRICES_WITH_SAME_DATE_RANGE_AS_EXISTING = BASE_DIRECTORY + "/out-of-sequence-with-same-date-range-as-existing-pricelist.xml";

    private static final String FILENAME_OUT_OF_SEQUENCE_PRICES_WITH_VKA0_SAME_DATE_RANGE_AS_EXISTING = BASE_DIRECTORY + "/out-of-sequence-with-vka0-same-date-range-as-existing-pricelist.xml";

    private static final String FILENAME_OUT_OF_SEQUENCE_PRICES_EARLIER_DATES_WITH_DIFF_DATE_RANGE = BASE_DIRECTORY + "/out-of-sequence-earlier-dates-with-different-date-range-pricelist.xml";

    private static final String FILENAME_PRICES_OUT_OF_SEQUENCE_DIFFERENT_HIERARCHY = BASE_DIRECTORY + "/sample-price-out-of-sequence-message-different-hierarchy.xml";

    private static final String FILENAME_PRICES_OUT_OF_SEQUENCE_OVERLAPPING_PERIOD = BASE_DIRECTORY + "/sample-price-out-of-sequence-overlapping-period.xml";

    private static final String FILENAME_PRICES_OUT_OF_SEQUENCE_MATCHING_VALID_FROM = BASE_DIRECTORY + "/sample-price-out-of-sequence-matching-valid-from.xml";

    private static final String FILENAME_PRICES_OUT_OF_SEQUENCE_NON_OVERLAPPING_PERIOD = BASE_DIRECTORY + "/sample-price-out-of-sequence-non-overlapping-period.xml";

    private static final String FILENAME_PRICES_OUT_OF_SEQUENCE_PRICELIST1 = BASE_DIRECTORY + "/sample-price-out-of-sequence-pricelist1.xml";

    private static final String FILENAME_PRICES_OUT_OF_SEQUENCE_SLOTTED_PRICES = BASE_DIRECTORY + "/sample-price-out-of-sequence-slotted-prices.xml";

    private static final String FILENAME_PRICES_OUT_OF_SEQUENCE_OVERLAPPING_PERIOD_SINGLE_DAY = BASE_DIRECTORY + "/sample-price-out-of-sequence-overlapping-period-single-day.xml";

    private static final String FILENAME_PRICES_OUT_OF_SEQUENCE_SINGLE_DAY_SLOTTED_PRICES = BASE_DIRECTORY + "/sample-price-out-of-sequence-single-day-slotted-prices.xml";

    private static final String FILENAME_PRICES_OUT_OF_SEQUENCE_PRICELIST2 = BASE_DIRECTORY + "/sample-price-out-of-sequence-pricelist2.xml";

    private static final String FILENAME_PRICES_OUT_OF_SEQUENCE_SINGLE_DAY_VKA0_SLOTTED_PRICES = BASE_DIRECTORY + "/sample-price-out-of-sequence-single-day-vka0-slotted-prices.xml";

    private static final String FILENAME_PRICES_OUT_OF_SEQUENCE_SLOTTED_VKA0_PRICES = BASE_DIRECTORY + "/sample-price-out-of-sequence-vka0-slotted-prices.xml";

    private static final String FILENAME_PRICES_OUT_OF_SEQUENCE_VKA0_NON_OVERLAPPING_PERIOD = BASE_DIRECTORY + "/sample-price-out-of-sequence-vka0-non-overlapping-period.xml";

    private static final String FILENAME_PRICES_OUT_OF_SEQUENCE_MATCHING_VKA0_VALID_FROM = BASE_DIRECTORY + "/sample-price-out-of-sequence-vka0-matching-valid-from.xml";

    private static final String FILENAME_PRICES_OUT_OF_SEQUENCE_OVERLAPPING_PERIOD_VKA0_SINGLE_DAY = BASE_DIRECTORY + "/sample-price-out-of-sequence-overlapping-period-vka0-single-day.xml";

    private static final String FILENAME_PRICES_OUT_OF_SEQUENCE_OVERLAPPING_VKA0_PERIOD = BASE_DIRECTORY + "/sample-price-out-of-sequence-overlapping-vka0-period.xml";

    /*
	All the tests use the existing price with the below sample data:
	22 Feb
	£10 22 - 23 Feb
	£30 24 - 28 Feb
	£32 01 - 05 Mar
	£33 06 - 07 Mar

	05 Mar
	£28 08 - 09 Mar
	£38 10 - EOT
	*/
    @BeforeEach
    public void setup() throws Exception {
        mockPriceData();
    }

    /*
	CreatedTimestamp : 2018-02-24T07:01:13
	£25     24 - 25 Feb
	£26     26 - 27 Feb
	£27     28 - 28 Feb
	£27.50  01 Mar - 01 Mar
	£28     02 Mar - 05 Mar
	£30     06 Mar - 07 Mar
	£31     08 Mar- 09 Mar
	£35     10 - EOT
	*/
    @Test
    @DisplayName("Should Save Out Of Sequence Price")
    public void shouldSaveOutOfSequencePrice() throws Exception {
        addMessageFromFile(i0020Topics.get(0), FILENAME_PRICES_OUT_OF_SEQUENCE_PRICELIST);
        processMessages();
        expect(OutOfSequencePriceFactory.getPriceListPrice());
        assertActualIsExpected();
    }

    /*
	CreatedTimestamp : 2018-02-24T07:01:13
	£13 26 - 27 Feb
	*/
    @Test
    @DisplayName("Should Save Vka 0 Out Of Sequence Price")
    public void shouldSaveVka0OutOfSequencePrice() throws Exception {
        addMessageFromFile(i0020Topics.get(0), FILENAME_VKA0_PRICES_OUT_OF_SEQUENCE_PRICELIST);
        processMessages();
        expect(OutOfSequencePriceFactory.getVKa0PriceListPrice());
        assertActualIsExpected();
    }

    /* CreatedTimestamp : 2018-02-24T07:01:13
	£25 24 - 25 Feb vkp0
	£13 26 - 27 Feb vka0
	£27 28 Feb - 01 Mar vkp0
	£28 02 Mar - 05 Mar vkp0
	£30 06 Mar - 07 Mar vkp0
	£31 08 Mar - 09 Mar vkp0
	£35 10 Mar - EOT vkp0
	*/
    @Test
    @DisplayName("Should Save Vka And Vkp 00 Out Of Sequence Price")
    public void shouldSaveVkaAndVkp00OutOfSequencePrice() throws Exception {
        addMessageFromFile(i0020Topics.get(0), FILENAME_VKA0_AND_VKP0_PRICES_OUT_OF_SEQUENCE_PRICELIST);
        processMessages();
        expect(OutOfSequencePriceFactory.getVKa0AndVkp0PriceListPrice());
        assertActualIsExpected();
    }

    /* CreatedTimestamp : 2018-02-24T09:01:13
	£25 24 - 25 Feb vkp0
	£13 26 - 27 Feb vka0
	£27 28 Feb - 01 Mar vkp0
	£13 02 Mar - 05 Mar vka0
	£30 06 Mar - 07 Mar vkp0
	£31 08 Mar - 09 Mar vkp0
	£35 10 Mar - EOT vkp0
	*/
    @Test
    @DisplayName("Should Save Multiple Vka And Vkp 00 Out Of Sequence Price")
    public void shouldSaveMultipleVkaAndVkp00OutOfSequencePrice() throws Exception {
        addMessageFromFile(i0020Topics.get(0), FILENAME_MULTIPLE_VKA0_AND_VKP0_PRICES_OUT_OF_SEQUENCE_PRICELIST);
        processMessages();
        expect(OutOfSequencePriceFactory.getMultipleVKa0AndVkp0PriceListPrice());
        assertActualIsExpected();
    }

    /* CreatedTimestamp : 2018-02-24T07:01:13
	£25 24 - 25 Feb vkp0
	£27 26 Feb - 27 Feb vkp0
	£13 27 - 01 Mar vka0
	£27 27 Feb - 01 Mar vkp0
	£13 02 Mar - 05 Mar vka0
	£30 06 Mar - 07 Mar vkp0
	£31 08 Mar - 09 Mar vkp0
	£35 10 Mar - EOT vkp0
	*/
    @Test
    @DisplayName("Should Save Overlapping Vka And Vkp 00 Out Of Sequence Price")
    public void shouldSaveOverlappingVkaAndVkp00OutOfSequencePrice() throws Exception {
        addMessageFromFile(i0020Topics.get(0), FILENAME_OVERLAPPING_VKA0_AND_VKP0_PRICES_OUT_OF_SEQUENCE_PRICELIST);
        processMessages();
        expect(OutOfSequencePriceFactory.getOverlappingVKa0AndVkp0PriceListPrice());
        assertActualIsExpected();
    }

    /*
	Out of sequence price :
	validFrom: 2018-02-22 validTo: 2018-02-23 lastUpdated=2018-02-21T07:01:13Z
	 */
    @Test
    @DisplayName("Test Out Of Sequence Messages With Same Last Updated Dates As Existing")
    public void testOutOfSequenceMessagesWithSameLastUpdatedDatesAsExisting() throws Exception {
        addMessageFromFile(i0020Topics.get(0), FILENAME_OUT_OF_SEQUENCE_PRICES_WITH_SAME_LAST_UPDATED_DATES_AS_EXISTING);
        processMessages();
        expect(OutOfSequencePriceFactory.buildExistingPrice());
        assertActualIsExpected();
    }

    /*
	Out of sequence price :
    validFrom: 2018-02-24 validTo: 2018-02-27 lastUpdated=2018-02021T07:01:13Z
    */
    @Test
    @DisplayName("Should Not Save Out Of Sequence Price In The Same Date Range As Existing")
    public void shouldNotSaveOutOfSequencePriceInTheSameDateRangeAsExisting() throws Exception {
        addMessageFromFile(i0020Topics.get(0), FILENAME_OUT_OF_SEQUENCE_PRICES_WITH_SAME_DATE_RANGE_AS_EXISTING);
        processMessages();
        expect(OutOfSequencePriceFactory.buildExistingPrice());
        assertActualIsExpected();
    }

    /*
	Out of sequence price :
    validFrom: 2018-03-01 validTo: 2018-03-01 lastUpdated=2018-02021T07:01:13Z VKA0
    */
    @Test
    @DisplayName("Should Save Out Of Sequence Price With Vka 0 In The Same Date Range As Existing")
    public void shouldSaveOutOfSequencePriceWithVka0InTheSameDateRangeAsExisting() throws Exception {
        addMessageFromFile(i0020Topics.get(0), FILENAME_OUT_OF_SEQUENCE_PRICES_WITH_VKA0_SAME_DATE_RANGE_AS_EXISTING);
        processMessages();
        expect(OutOfSequencePriceFactory.buildVka0SlottedBetweenExistingPrice());
        assertActualIsExpected();
    }

    /*
	Out of sequence price :
	validFrom: 2018-02-24 validTo: 2018-02-27 lastUpdated=2018-02021T07:01:13Z
	*/
    @Test
    @DisplayName("Should Not Save Out Of Sequence Price With Different Date Range As Existing")
    public void shouldNotSaveOutOfSequencePriceWithDifferentDateRangeAsExisting() throws Exception {
        addMessageFromFile(i0020Topics.get(0), FILENAME_OUT_OF_SEQUENCE_PRICES_EARLIER_DATES_WITH_DIFF_DATE_RANGE);
        processMessages();
        expect(OutOfSequencePriceFactory.buildExistingPrice());
        assertActualIsExpected();
    }

    /* CreatedTimestamp : 2018-02-21T07:01:13
		£25 24 - 27 Feb vkp0
	*/
    @Test
    @DisplayName("Should Not Save Out Of Sequence Price With Overlapping Date Range As Existing")
    public void shouldNotSaveOutOfSequencePriceWithOverlappingDateRangeAsExisting() throws Exception {
        addMessageFromFile(i0020Topics.get(0), FILENAME_OUT_OF_SEQUENCE_PRICES_EARLIER_DATES_WITH_DIFF_DATE_RANGE);
        processMessages();
        expect(OutOfSequencePriceFactory.buildExistingPrice());
        assertActualIsExpected();
    }

    /* CreatedTimestamp : 2018-02-24T07:01:13
		£25 09 Mar - EOT
	*/
    @Test
    @DisplayName("Should Drop Oos Record With Overlapping Dates")
    public void shouldDropOosRecordWithOverlappingDates() throws Exception {
        addMessageFromFile(i0020Topics.get(0), FILENAME_PRICES_OUT_OF_SEQUENCE_OVERLAPPING_PERIOD);
        processMessages();
        expect(OutOfSequencePriceFactory.buildExistingPrice());
        assertActualIsExpected();
    }

    /* CreatedTimestamp : 2018-02-24T07:01:13
	£13 25 - 28 Feb
	*/
    @Test
    @DisplayName("Should Drop Oos Record With Overlapping Vka 0 Dates")
     // issue
    public void shouldDropOosRecordWithOverlappingVka0Dates() throws Exception {
        addMessageFromFile(i0020Topics.get(0), FILENAME_VKA0_PRICES_OUT_OF_SEQUENCE_PRICELIST);
        addMessageFromFile(i0020Topics.get(0), FILENAME_PRICES_OUT_OF_SEQUENCE_OVERLAPPING_VKA0_PERIOD);
        processMessages();
        expect(OutOfSequencePriceFactory.getVKa0PriceListPrice());
        assertActualIsExpected();
    }

    /* CreatedTimestamp : 2018-02-24T07:01:13
		£25 09 Mar - 09 Mar
	*/
    @Test
    @DisplayName("Should Drop Oos Record With Overlapping Dates For Single Day")
    public void shouldDropOosRecordWithOverlappingDatesForSingleDay() throws Exception {
        addMessageFromFile(i0020Topics.get(0), FILENAME_PRICES_OUT_OF_SEQUENCE_OVERLAPPING_PERIOD_SINGLE_DAY);
        processMessages();
        expect(OutOfSequencePriceFactory.buildExistingPrice());
        assertActualIsExpected();
    }

    /*
	CreatedTimestamp : 2018-02-24T07:01:13
		£13 26 - 27 Feb
	*/
    /* CreatedTimestamp : 2018-02-24T07:01:13
		£13 27 - 27 Feb
	*/
    @Test
    @DisplayName("Should Drop Oos Record With Vka 0 Overlapping Dates For Single Day")
    public void shouldDropOosRecordWithVka0OverlappingDatesForSingleDay() throws Exception {
        addMessageFromFile(i0020Topics.get(0), FILENAME_VKA0_PRICES_OUT_OF_SEQUENCE_PRICELIST);
        addMessageFromFile(i0020Topics.get(0), FILENAME_PRICES_OUT_OF_SEQUENCE_OVERLAPPING_PERIOD_VKA0_SINGLE_DAY);
        processMessages();
        expect(OutOfSequencePriceFactory.getVKa0PriceListPrice());
        assertActualIsExpected();
    }

    /* CreatedTimestamp : 2018-02-21T07:01:13
		£25 22 Feb - EOT
	*/
    @Test
    @DisplayName("Should Drop Oos Record With Matching Valid From")
    public void shouldDropOosRecordWithMatchingValidFrom() throws Exception {
        addMessageFromFile(i0020Topics.get(0), FILENAME_PRICES_OUT_OF_SEQUENCE_MATCHING_VALID_FROM);
        processMessages();
        expect(OutOfSequencePriceFactory.buildExistingPrice());
        assertActualIsExpected();
    }

    /*
	CreatedTimestamp : 2018-02-24T07:01:13
	£13 26 - 27 Feb
	*/
    /*
	CreatedTimestamp : 2018-02-21T07:01:13
	£13 26 - 28 Feb
	*/
    @Test
    @DisplayName("Should Drop Oos Record With Matching Vka 0 Valid From")
    public void shouldDropOosRecordWithMatchingVka0ValidFrom() throws Exception {
        addMessageFromFile(i0020Topics.get(0), FILENAME_VKA0_PRICES_OUT_OF_SEQUENCE_PRICELIST);
        addMessageFromFile(i0020Topics.get(0), FILENAME_PRICES_OUT_OF_SEQUENCE_MATCHING_VKA0_VALID_FROM);
        processMessages();
        expect(OutOfSequencePriceFactory.getVKa0PriceListPrice());
        assertActualIsExpected();
    }

    /* CreatedTimestamp : 2018-02-24T07:01:13
		£28 06 Mar - 07 Mar
		£25 08 Mar - EOT
	*/
    @Test
    @DisplayName("Should Save Partial Oos Record Without Overlap Of Existing Prices")
    public void shouldSavePartialOosRecordWithoutOverlapOfExistingPrices() throws Exception {
        addMessageFromFile(i0020Topics.get(0), FILENAME_PRICES_OUT_OF_SEQUENCE_NON_OVERLAPPING_PERIOD);
        processMessages();
        expect(OutOfSequencePriceFactory.buildPricesWithNonOverLappingPeriod());
        assertActualIsExpected();
    }

    /*
	CreatedTimestamp : 2018-02-24T07:01:13
	£13 26 - 27 Feb
	*/
    /*
	CreatedTimestamp : 2018-02-21T07:01:13
	£13 08 - 08 Mar
	*/
    @Test
    @DisplayName("Should Save Partial Vka 0 Oos Record Without Overlap Of Existing Prices")
    public void shouldSavePartialVka0OosRecordWithoutOverlapOfExistingPrices() throws Exception {
        addMessageFromFile(i0020Topics.get(0), FILENAME_VKA0_PRICES_OUT_OF_SEQUENCE_PRICELIST);
        addMessageFromFile(i0020Topics.get(0), FILENAME_PRICES_OUT_OF_SEQUENCE_VKA0_NON_OVERLAPPING_PERIOD);
        processMessages();
        expect(OutOfSequencePriceFactory.buildVka0PricesWithNonOverLappingPeriod());
        assertActualIsExpected();
    }

    /* CreatedTimestamp : 2018-03-06T07:01:13
		£25 13 Mar - 15 Mar
		£35 16 Mar - EOT
	*/
    /* CreatedTimestamp : 2018-02-24T07:01:13
		£27 10 Mar - 12 Mar
		£35 13 Mar - EOT
	*/
    @Test
    @DisplayName("Should Save Oos Record Slotted Between Messages")
    public void shouldSaveOosRecordSlottedBetweenMessages() throws Exception {
        addMessageFromFile(i0020Topics.get(0), FILENAME_PRICES_OUT_OF_SEQUENCE_PRICELIST1);
        addMessageFromFile(i0020Topics.get(0), FILENAME_PRICES_OUT_OF_SEQUENCE_SLOTTED_PRICES);
        processMessages();
        expect(OutOfSequencePriceFactory.buildSlottedPrices());
        assertActualIsExpected();
    }

    /* CreatedTimestamp : 2018-03-06T07:01:13
		£25 13 Mar - 15 Mar
		£35 16 Mar - EOT
	*/
    /* CreatedTimestamp : 2018-02-24T07:01:13
		£27 10 Mar - 12 Mar VKA0
		£35 13 Mar - EOT
	*/
    @Test
    @DisplayName("Should Save Oos Vka 0 Record Slotted Between Messages")
    public void shouldSaveOosVka0RecordSlottedBetweenMessages() throws Exception {
        addMessageFromFile(i0020Topics.get(0), FILENAME_PRICES_OUT_OF_SEQUENCE_PRICELIST1);
        addMessageFromFile(i0020Topics.get(0), FILENAME_PRICES_OUT_OF_SEQUENCE_SLOTTED_VKA0_PRICES);
        processMessages();
        expect(OutOfSequencePriceFactory.buildVka0SlottedPrices());
        assertActualIsExpected();
    }

    /* CreatedTimestamp : 2018-03-06T07:01:13
		£25 11 Mar - 15 Mar
		£35 16 Mar - EOT
	*/
    /* CreatedTimestamp : 2018-02-24T07:01:13
		£27 10 Mar - 10 Mar
	*/
    @Test
    @DisplayName("Should Save Oos Record For Single Day Slotted Between Messages")
    public void shouldSaveOosRecordForSingleDaySlottedBetweenMessages() throws Exception {
        addMessageFromFile(i0020Topics.get(0), FILENAME_PRICES_OUT_OF_SEQUENCE_PRICELIST2);
        addMessageFromFile(i0020Topics.get(0), FILENAME_PRICES_OUT_OF_SEQUENCE_SINGLE_DAY_SLOTTED_PRICES);
        processMessages();
        expect(OutOfSequencePriceFactory.buildSlottedPricesForSingleDay());
        assertActualIsExpected();
    }

    /* CreatedTimestamp : 2018-03-06T07:01:13
		£25 11 Mar - 15 Mar
		£35 16 Mar - EOT
	*/
    /* CreatedTimestamp : 2018-02-24T07:01:13
		£13 10 Mar - 10 Mar  VKA0
	*/
    /* Expected 2018-03-06T07:01:13
		£10 22 - 23 Feb  Lastupdated 22Feb
		£30 24 - 28 Feb  Lastupdated 22Feb
		£32 01 - 05 Mar  Lastupdated 22Feb
		£33 06 - 07 Mar  Lastupdated 22Feb
		£28 08 - 09 Mar  Lastupdated 05Mar
		£25 11 - 15 Mar  Lastupdated 06Mar
		£35 16 - EOT     Lastupdated 06Mar
	 */
    @Test
    @DisplayName("Should Save Oos Record Without Vka 0 For Single Day Vka 0 Slotted Between Messages")
    public void shouldSaveOosRecordWithoutVka0ForSingleDayVka0SlottedBetweenMessages() throws Exception {
        addMessageFromFile(i0020Topics.get(0), FILENAME_PRICES_OUT_OF_SEQUENCE_PRICELIST2);
        addMessageFromFile(i0020Topics.get(0), FILENAME_PRICES_OUT_OF_SEQUENCE_SINGLE_DAY_VKA0_SLOTTED_PRICES);
        processMessages();
        expect(OutOfSequencePriceFactory.buildVka0SlottedPricesForSingleDayWithoutVka0());
        assertActualIsExpected();
    }

    /*
	CreatedTimestamp : 2018-02-24T07:01:13
	Z205
	£25     24 - 25 Feb
	£26     26 - 27 Feb
	£27     28 - 28 Feb
	£27.50  01 Mar - 01 Mar
	£28     02 Mar - 05 Mar
	£30     06 Mar - 07 Mar
	£31     08 Mar- 09 Mar
	£35     10 - EOT

	Z200
	£35 10 Mar- EOT

	*/
    @Test
    @DisplayName("Should Save Out Of Sequence Different Hierarchy")
    public void shouldSaveOutOfSequenceDifferentHierarchy() throws Exception {
        addMessageFromFile(i0020Topics.get(0), FILENAME_PRICES_OUT_OF_SEQUENCE_PRICELIST1);
        addMessageFromFile(i0020Topics.get(0), FILENAME_PRICES_OUT_OF_SEQUENCE_DIFFERENT_HIERARCHY);
        addMessageFromFile(i0020Topics.get(0), FILENAME_MULTIPLE_VKA0_AND_VKP0_PRICES_OUT_OF_SEQUENCE_PRICELIST);
        processMessages();
        expect(OutOfSequencePriceFactory.getPriceListForMultipleHierarchies());
        assertActualIsExpected();
    }

    private void mockPriceData() {
        Price price = OutOfSequencePriceFactory.buildExistingPrice();
        priceRepository.save(price);
    }
}
