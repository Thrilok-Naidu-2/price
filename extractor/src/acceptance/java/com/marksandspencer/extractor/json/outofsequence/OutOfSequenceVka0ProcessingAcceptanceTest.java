package com.marksandspencer.extractor.json.outofsequence;

import com.marksandspencer.extractor.AbstractPriceAcceptanceTest;
import com.marksandspencer.extractor.domain.persistence.Price;
import com.marksandspencer.extractor.factory.messages.OutOfSequencePriceFactory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.test.context.TestPropertySource;

@TestPropertySource(properties = { "shouldProcessOutOfSequencePrices=true", "kafka.listeningInterface=i2789" })
@DisplayName("Out Of Sequence Vka 0 Processing Acceptance Test")
public class OutOfSequenceVka0ProcessingAcceptanceTest extends AbstractPriceAcceptanceTest {

    private static final String BASE_DIRECTORY = "outOfSequence";

    private static final String SUB_DIRECTORY = "/json";

    private static final String FILENAME_PRICES_VKA0_2021_TIMESTAMP_2021 = BASE_DIRECTORY + SUB_DIRECTORY + "/vka0-2021-timestamp-2021.json";

    private static final String FILENAME_PRICES_VKA0_2020_TIMESTAMP_2020 = BASE_DIRECTORY + SUB_DIRECTORY + "/vka0-2020-timestamp-2020.json";

    private static final String FILENAME_PRICES_VKA0_2019_2022_TIMESTAMP_2019 = BASE_DIRECTORY + SUB_DIRECTORY + "/vka0s-2019-2022-timestamp-2019.json";

    private static final String FILENAME_PRICES_VKA0_2019_2020_TIMESTAMP_2020 = BASE_DIRECTORY + SUB_DIRECTORY + "/vka0s-2019-2020-timestamp-2020.json";

    /*
	All the tests use the existing VKA0 price with the below sample data:
    CREATED_TIMESTAMP_START_OF_2018
	START_OF_2018 END_OF_2018
	START_OF_2019 END_OF_2019

    CREATED_TIMESTAMP_START_OF_2020
	START_OF_2020 END_OF_2020

	CREATED_TIMESTAMP_START_OF_2021
	START_OF_2021 END_OF_2021*/
    @BeforeEach
    public void setup() {
        mockPriceData();
    }

    private void mockPriceData() {
        Price price = OutOfSequencePriceFactory.buildVka0PriceTimestamp2018();
        priceRepository.save(price);
    }

    /* Created Timestamp 2021-01-01T00:00:00
        VKA0 20210101 20211231

       Created Timestamp 2020-01-01T00:00:00
        VKA0 20180101 20181231
        VKA0 20200101 20201231

        Expected: Created Timestamp 2021-01-01T00:00:00
        VKA0 20180101 20181231 LastUpdated 2018-01-01
        VKA0 20190101 20191231 LastUpdated 2018-01-01
        VKA0 20200101 20201231 LastUpdated 2020-01-01
        VKA0 20210101 20211231 LastUpdated 2021-01-01

     */
    @Test
    @DisplayName("Should Restore Past Vka 0 Record Not In Future Message")
    public void shouldRestorePastVka0RecordNotInFutureMessage() throws Exception {
        addMessageFromFile(i2789Topics.get(0), FILENAME_PRICES_VKA0_2021_TIMESTAMP_2021);
        addMessageFromFile(i2789Topics.get(0), FILENAME_PRICES_VKA0_2020_TIMESTAMP_2020);
        processMessages();
        expect(OutOfSequencePriceFactory.buildTobeRestoredVka0PriceTimestamp2021());
        assertActualIsExpected();
    }

    /* Created Timestamp 2020-01-01T00:00:00
        VKA0 20190101 20191231
        VKA0 20210101 20211231

       Created Timestamp 2019-01-01T00:00:00Condition
        VKA0 20190101 20191231
        VKA0 20220101 20221231

        Expected: Created Timestamp 2020-01-01T00:00:00
        VKA0 20180101 20181231 LastUpdated 2018-01-01
        VKA0 20190101 20191231 LastUpdated 2020-01-01
        VKA0 20210101 20211231 LastUpdated 2020-01-01
        */
    @Test
    @DisplayName("Should Not Restore Vka 0 Record Deleted In Future Message Without Overlap")
    public void shouldNotRestoreVka0RecordDeletedInFutureMessageWithoutOverlap() throws Exception {
        addMessageFromFile(i2789Topics.get(0), FILENAME_PRICES_VKA0_2019_2022_TIMESTAMP_2019);
        addMessageFromFile(i2789Topics.get(0), FILENAME_PRICES_VKA0_2019_2020_TIMESTAMP_2020);
        processMessages();
        expect(OutOfSequencePriceFactory.buildNotTobeRestoredVka0PriceTimestamp2021());
        assertActualIsExpected();
    }
}
