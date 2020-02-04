package com.marksandspencer.extractor.conditiontype;

import com.marksandspencer.extractor.AbstractPriceAcceptanceTest;
import com.marksandspencer.extractor.domain.persistence.Price;
import com.marksandspencer.extractor.factory.price.ConditionTypePriceFactory;
import com.marksandspencer.extractor.repository.PriceRepository;
import org.junit.Before;
import org.junit.Ignore;
import org.junit.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.TestPropertySource;

@TestPropertySource(properties = {"shouldProcessOutOfSequencePrices=true"})

public class DeactivatedTprOosProcessingAcceptanceTest extends AbstractPriceAcceptanceTest {

    private static final String BASE_DIRECTORY = "conditionType";

    private static final String FILENAME_PRICES_SINGLE_DEACTIVATED_TPR = BASE_DIRECTORY + "/deactivated-tpr-single.xml";

    private static final String FILENAME_PRICES_SECOND_DEACTIVATED_TPR = BASE_DIRECTORY + "/second-deactivated-tpr.xml";

    private static final String FILENAME_PRICES_INITIAL_TPR = BASE_DIRECTORY + "/sample-price-out-of-sequence-initial-tpr.xml";

    private static final String FILENAME_PRICES_SCENARIO1 = BASE_DIRECTORY + "/testscenario1.xml";

    private static final String FILENAME_PRICES_SCENARIO2 = BASE_DIRECTORY + "/testscenario2.xml";



    @Autowired
    private PriceRepository priceRepository;

//    @Before
//    public void setup() {
//        final Price price = ConditionTypePriceFactory.buildPricesForDeactivatedTpr();
//        priceRepository.save(price);
//    }

    @Test
    //issue
    public void shouldDeleteFutureVka0sWhenThatVka0IsNotReceived() throws Exception {
        addMessageFromFile(i0020Topics.get(0), FILENAME_PRICES_SINGLE_DEACTIVATED_TPR);
        addMessageFromFile(i0020Topics.get(0), FILENAME_PRICES_INITIAL_TPR);


        processMessages();

        expect(ConditionTypePriceFactory.buildPriceAfterSingleDeactivatedTprForOos());

        assertActualIsExpected();
    }

    @Test
    public void shouldDeleteAllFutureVka0sWhenNoVka0IsReceived() throws Exception {
        addMessageFromFile(i0020Topics.get(0), FILENAME_PRICES_SECOND_DEACTIVATED_TPR);
        addMessageFromFile(i0020Topics.get(0), FILENAME_PRICES_INITIAL_TPR);

        processMessages();

        expect(ConditionTypePriceFactory.buildPriceAfterAllFutureTprsAreDeactivated());

        assertActualIsExpected();
    }

    @Ignore
    @Test
    public void shouldTestDeactivatedTpr() throws Exception {
        addMessageFromFile(i0020Topics.get(0), FILENAME_PRICES_SCENARIO2);
        addMessageFromFile(i0020Topics.get(0), FILENAME_PRICES_SCENARIO1);

        processMessages();

        expect(ConditionTypePriceFactory.buildPriceAfterAllFutureTprsAreDeactivated());

        assertActualIsExpected();
    }


}
