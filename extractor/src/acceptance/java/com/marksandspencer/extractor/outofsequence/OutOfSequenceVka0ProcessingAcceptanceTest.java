package com.marksandspencer.extractor.outofsequence;

import com.marksandspencer.extractor.AbstractPriceAcceptanceTest;
import com.marksandspencer.extractor.domain.persistence.Price;
import com.marksandspencer.extractor.factory.messages.OutOfSequencePriceFactory;
import org.junit.Before;
import org.junit.Test;
import org.springframework.test.context.TestPropertySource;

@TestPropertySource(properties = {"shouldProcessOutOfSequencePrices=true"})
public class OutOfSequenceVka0ProcessingAcceptanceTest extends AbstractPriceAcceptanceTest {

    private static final String BASE_DIRECTORY = "outOfSequence";

    private static final String FILENAME_PRICES_VKA0_2018_TIMESTAMP_2020 = BASE_DIRECTORY + "/vka0-2018-timestamp-2020.xml";

    private static final String FILENAME_PRICES_VKA0S_2018_2019_TIMESTAMP_2019 = BASE_DIRECTORY + "/vka0s-2018-2019-timestamp-2019.xml";

    private static final String FILENAME_PRICES_VKA0_2019_2021_TIMESTAMP_2021 = BASE_DIRECTORY + "/vka0s-2019-2021-timestamp-2021.xml";

    private static final String FILENAME_PRICES_VKA0_2019_2020_TIMESTAMP_2020 = BASE_DIRECTORY + "/vka0s-2019-2020-timestamp-2020.xml";

    @Before
    public void setup() {
        mockPriceData();
    }

    private void mockPriceData() {
        Price price = OutOfSequencePriceFactory.buildVka0PriceTimestamp2018();
        priceRepository.save(price);
    }

    @Test
    public void shouldNotRestoreVka0RecordDeletedInFutureMessageWithOverlap() throws Exception {
        addMessageFromFile(i0020Topics.get(0), FILENAME_PRICES_VKA0_2018_TIMESTAMP_2020);
        addMessageFromFile(i0020Topics.get(0), FILENAME_PRICES_VKA0S_2018_2019_TIMESTAMP_2019);

        processMessages();

        expect(OutOfSequencePriceFactory.buildVka0PriceTimestamp2020());

        assertActualIsExpected();
    }

    @Test
    public void shouldNotRestoreVka0RecordDeletedInFutureMessageWithoutOverlap() throws Exception {
        addMessageFromFile(i0020Topics.get(0), FILENAME_PRICES_VKA0_2019_2021_TIMESTAMP_2021);
        addMessageFromFile(i0020Topics.get(0), FILENAME_PRICES_VKA0_2019_2020_TIMESTAMP_2020);

        processMessages();

        expect(OutOfSequencePriceFactory.buildVka0PriceTimestamp2021());

        assertActualIsExpected();
    }
}
