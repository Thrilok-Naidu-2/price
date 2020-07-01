package com.marksandspencer.extractor.json.outofsequence;

import com.marksandspencer.extractor.AbstractPriceAcceptanceTest;
import com.marksandspencer.extractor.domain.persistence.Price;
import com.marksandspencer.extractor.factory.messages.OutOfSequencePriceFactory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.test.context.TestPropertySource;

/* This class includes test scenarios which involve receiving messages with price history and one without history interchangeably.
  We don't distinguish our code based on assortment indicator , still these tests are good to have to test what happens when we receive
  these kind of messages
  */
@TestPropertySource(properties = { "shouldProcessOutOfSequencePrices=true", "kafka.listeningInterface=i2789" })
@DisplayName("Oos Price With Assortment Indicator Acceptance Test")
public class OosPriceWithAssortmentIndicatorAcceptanceTest extends AbstractPriceAcceptanceTest {

    private static final String BASE_DIRECTORY = "outOfSequence";

    private static final String SUB_DIRECTORY = "/json";

    private static final String FILENAME_PRICES_OUT_OF_SEQUENCE_PRICELIST_DIRC_24_FEB_07AM = BASE_DIRECTORY + SUB_DIRECTORY + "/sample-price-out-of-sequence-pricelist-dirc.json";

    private static final String FILENAME_PRICES_OUT_OF_SEQUENCE_PRICELIST_DIRC_24_FEB_09AM = BASE_DIRECTORY + SUB_DIRECTORY + "/sample-price-out-of-sequence-pricelist-dirc2.json";

    private static final String FILENAME_PRICES_OUT_OF_SEQUENCE_PRICELIST_MODI_24_FEB = BASE_DIRECTORY + SUB_DIRECTORY + "/sample-price-out-of-sequence-pricelist-modi.json";

    private static final String FILENAME_PRICES_OUT_OF_SEQUENCE_PRICELIST_MODI_MAR_04 = BASE_DIRECTORY + SUB_DIRECTORY + "/sample-price-out-of-sequence-pricelist-modi2.json";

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

    /* CreatedTimestamp : 2018-02-24T07:01:13
	£10 22 - 23 Feb vkp0
	£30 24 Feb - 28 Feb vkp0
	£32 01 Mar - 05 Mar vkp0
	£33 06 Mar - 07 Mar vkp0
	£31 08 Mar - EOT vkp0
	*/
    @Test
    @DisplayName("Should Save Out Of Sequence Dirc Price")
    public void shouldSaveOutOfSequenceDircPrice() throws Exception {
        addMessageFromFile(i2789Topics.get(0), FILENAME_PRICES_OUT_OF_SEQUENCE_PRICELIST_DIRC_24_FEB_07AM);
        processMessages();
        expect(OutOfSequencePriceFactory.getDircPrice());
        assertActualIsExpected();
    }

    /* CreatedTimestamp : 2018-02-24T07:01:13
	£10 22 - 23 Feb vkp0
	£30 24 Feb - 28 Feb vkp0
	£32 01 Mar - 05 Mar vkp0
	£33 06 Mar - 07 Mar vkp0
	£31 08 Mar - EOT vkp0

	CreatedTimestamp : 2018-02-24T08:01:13

	£25     01 Mar - 07 Mar
	£26     08 Mar- EOT
	*/
    @Test
    @DisplayName("Should Save Out Of Sequence Dirc Modi Price")
    public void shouldSaveOutOfSequenceDircModiPrice() throws Exception {
        addMessageFromFile(i2789Topics.get(0), FILENAME_PRICES_OUT_OF_SEQUENCE_PRICELIST_DIRC_24_FEB_07AM);
        addMessageFromFile(i2789Topics.get(0), FILENAME_PRICES_OUT_OF_SEQUENCE_PRICELIST_MODI_24_FEB);
        processMessages();
        expect(OutOfSequencePriceFactory.getDircModiPrice());
        assertActualIsExpected();
    }

    /* CreatedTimestamp : 2018-02-24T07:01:13
	£10 22 - 23 Feb vkp0
	£30 24 Feb - 28 Feb vkp0
	£32 01 Mar - 05 Mar vkp0
	£33 06 Mar - 07 Mar vkp0
	£31 08 Mar - EOT vkp0

	CreatedTimestamp : 2018-02-24T08:01:13

	£25     01 Mar - 07 Mar
	£26     08 Mar- EOT

	CreatedTimestamp : 2018-03-04T07:01:13

	£26     24 Feb - 07 Mar
	£27     08 Mar- EOT
	*/
    @Test
    @DisplayName("Should Save Out Of Sequence Dirc Modi Modi Price")
    public void shouldSaveOutOfSequenceDircModiModiPrice() throws Exception {
        addMessageFromFile(i2789Topics.get(0), FILENAME_PRICES_OUT_OF_SEQUENCE_PRICELIST_DIRC_24_FEB_07AM);
        addMessageFromFile(i2789Topics.get(0), FILENAME_PRICES_OUT_OF_SEQUENCE_PRICELIST_MODI_24_FEB);
        addMessageFromFile(i2789Topics.get(0), FILENAME_PRICES_OUT_OF_SEQUENCE_PRICELIST_MODI_MAR_04);
        processMessages();
        expect(OutOfSequencePriceFactory.getDircModiModiPrice());
        assertActualIsExpected();
    }

    /* CreatedTimestamp : 2018-02-24T07:01:13
	£10 22 - 23 Feb vkp0
	£30 24 Feb - 28 Feb vkp0
	£32 01 Mar - 05 Mar vkp0
	£33 06 Mar - 07 Mar vkp0
	£31 08 Mar - EOT vkp0

	CreatedTimestamp : 2018-02-24T08:01:13

	£25     01 Mar - 07 Mar
	£26     08 Mar- EOT

	CreatedTimestamp : 2018-02-24T09:01:13

	£10 22 - 23 Feb vkp0
	£30 24 Feb - 28 Feb vkp0
	£32 01 Mar - 07 Mar vkp0
	£26 08 Mar - EOT vkp0
	*/
    @Test
    @DisplayName("Should Save Out Of Sequence Dirc Modi Dirc Price")
    public void shouldSaveOutOfSequenceDircModiDircPrice() throws Exception {
        addMessageFromFile(i2789Topics.get(0), FILENAME_PRICES_OUT_OF_SEQUENCE_PRICELIST_DIRC_24_FEB_07AM);
        addMessageFromFile(i2789Topics.get(0), FILENAME_PRICES_OUT_OF_SEQUENCE_PRICELIST_MODI_24_FEB);
        addMessageFromFile(i2789Topics.get(0), FILENAME_PRICES_OUT_OF_SEQUENCE_PRICELIST_DIRC_24_FEB_09AM);
        processMessages();
        expect(OutOfSequencePriceFactory.getDircModiDircPrice());
        assertActualIsExpected();
    }

    /*
	CreatedTimestamp : 2018-02-24T08:01:13

	£25     01 Mar - 07 Mar
	£26     08 Mar- EOT
	*/
    @Test
    @DisplayName("Should Save Out Of Sequence Modi Price")
    public void shouldSaveOutOfSequenceModiPrice() throws Exception {
        addMessageFromFile(i2789Topics.get(0), FILENAME_PRICES_OUT_OF_SEQUENCE_PRICELIST_MODI_24_FEB);
        processMessages();
        expect(OutOfSequencePriceFactory.getModiPrice());
        assertActualIsExpected();
    }

    @Test
    @DisplayName("Should Save Out Of Sequence Modi Dirc Price")
    public void shouldSaveOutOfSequenceModiDircPrice() throws Exception {
        addMessageFromFile(i2789Topics.get(0), FILENAME_PRICES_OUT_OF_SEQUENCE_PRICELIST_MODI_24_FEB);
        addMessageFromFile(i2789Topics.get(0), FILENAME_PRICES_OUT_OF_SEQUENCE_PRICELIST_DIRC_24_FEB_09AM);
        processMessages();
        expect(OutOfSequencePriceFactory.getModiDircPrice());
        assertActualIsExpected();
    }

    @Test
    @DisplayName("Should Save Out Of Sequence Modi Dirc Modi Price")
    public void shouldSaveOutOfSequenceModiDircModiPrice() throws Exception {
        addMessageFromFile(i2789Topics.get(0), FILENAME_PRICES_OUT_OF_SEQUENCE_PRICELIST_MODI_24_FEB);
        addMessageFromFile(i2789Topics.get(0), FILENAME_PRICES_OUT_OF_SEQUENCE_PRICELIST_DIRC_24_FEB_07AM);
        addMessageFromFile(i2789Topics.get(0), FILENAME_PRICES_OUT_OF_SEQUENCE_PRICELIST_MODI_MAR_04);
        processMessages();
        expect(OutOfSequencePriceFactory.getModiDircModiPrice());
    }

    @Test
    @DisplayName("Should Save Out Of Sequence Modi Dirc Dirc Price")
    public void shouldSaveOutOfSequenceModiDircDircPrice() throws Exception {
        addMessageFromFile(i2789Topics.get(0), FILENAME_PRICES_OUT_OF_SEQUENCE_PRICELIST_MODI_24_FEB);
        addMessageFromFile(i2789Topics.get(0), FILENAME_PRICES_OUT_OF_SEQUENCE_PRICELIST_DIRC_24_FEB_07AM);
        addMessageFromFile(i2789Topics.get(0), FILENAME_PRICES_OUT_OF_SEQUENCE_PRICELIST_DIRC_24_FEB_09AM);
        processMessages();
        expect(OutOfSequencePriceFactory.getDircModiDircPrice());
        assertActualIsExpected();
    }

    private void mockPriceData() {
        Price price = OutOfSequencePriceFactory.buildExistingPrice();
        priceRepository.save(price);
    }
}
