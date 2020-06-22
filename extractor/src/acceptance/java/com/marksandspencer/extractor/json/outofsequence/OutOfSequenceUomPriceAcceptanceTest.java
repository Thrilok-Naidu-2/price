package com.marksandspencer.extractor.json.outofsequence;

import com.marksandspencer.extractor.AbstractPriceAcceptanceTest;
import com.marksandspencer.extractor.factory.PriceValues;
import com.marksandspencer.extractor.factory.price.UnitOfPricePriceFactory;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.test.context.TestPropertySource;

import java.time.Instant;
import java.time.temporal.ChronoUnit;

@TestPropertySource(properties = { "shouldProcessOutOfSequencePrices=true", "kafka.listeningInterface=i2789" })
@DisplayName("Out Of Sequence Uom Price Acceptance Test")
public class OutOfSequenceUomPriceAcceptanceTest extends AbstractPriceAcceptanceTest {

    private static final String BASE_DIRECTORY = "json";

    private static final String FILENAME_PRICES_KGM_UOM = BASE_DIRECTORY + "/sample-price-kgm-uom.json";

    private static final String FILENAME_PRICES_EA_UOM = BASE_DIRECTORY + "/sample-price-ea-uom.json";

    private static final String FILENAME_PRICES_EA_UOM_ONE = BASE_DIRECTORY + "/sample-price-ea-uom1.json";

    /* Created Timestamp 2018-01-02T00:00:00
           KGM VKP0 20180101 EOT

        Created Timestamp 2018-01-01T00:00:00
           EA VKP0 20180101 EOT

        Expected
        Created Timestamp 2018-01-02
            KGM VKP0 20180101 EOT
            EA VKP0 20180101 EOT

           */
    @Test
    @DisplayName("Should Save Oos Prices With Kgm And Then Ea")
    public void shouldSaveOosPricesWithKgmAndThenEa() throws Exception {
        addMessageFromFile(i2789Topics.get(0), FILENAME_PRICES_KGM_UOM);
        addMessageFromFile(i2789Topics.get(0), FILENAME_PRICES_EA_UOM);
        processMessages();
        Instant timestampOfFirstMessage = PriceValues.CREATED_TIMESTAMP_START_OF_2018;
        Instant timestampOfSecondMessage = PriceValues.CREATED_TIMESTAMP_START_OF_2018.plus(1, ChronoUnit.DAYS);
        expect(UnitOfPricePriceFactory.buildPriceForSequenceEaThenKgmUoms(timestampOfFirstMessage, timestampOfSecondMessage));
        assertActualIsExpected(PriceValues.ARTICLE_NUMBER1);
    }

    /*Created Timestamp 2018-01-03T00:00:00
           EA VKP0 20180101 EOT

      Created Timestamp 2018-01-02T00:00:00
           KGM VKP0 20180101 EOT

       Expected
        Created Timestamp 2018-01-03
            KGM VKP0 20180101 EOT
            EA VKP0 20180101 EOT
     */
    @Test
    @DisplayName("Should Save Oos Prices With Ea And Then Kgm")
    public void shouldSaveOosPricesWithEaAndThenKgm() throws Exception {
        addMessageFromFile(i2789Topics.get(0), FILENAME_PRICES_EA_UOM_ONE);
        addMessageFromFile(i2789Topics.get(0), FILENAME_PRICES_KGM_UOM);
        processMessages();
        Instant timestampOfFirstMessage = PriceValues.CREATED_TIMESTAMP_START_OF_2018.plus(1, ChronoUnit.DAYS);
        Instant timestampOfSecondMessage = PriceValues.CREATED_TIMESTAMP_START_OF_2018.plus(2, ChronoUnit.DAYS);
        expect(UnitOfPricePriceFactory.buildPriceForSequenceKgmThenEaUoms(timestampOfFirstMessage, timestampOfSecondMessage));
        assertActualIsExpected(PriceValues.ARTICLE_NUMBER1);
    }
}
