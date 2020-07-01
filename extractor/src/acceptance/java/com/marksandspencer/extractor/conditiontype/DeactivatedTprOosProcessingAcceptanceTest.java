package com.marksandspencer.extractor.conditiontype;

import com.marksandspencer.extractor.AbstractPriceAcceptanceTest;
import com.marksandspencer.extractor.factory.price.ConditionTypePriceFactory;
import com.marksandspencer.extractor.repository.PriceRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.TestPropertySource;

@TestPropertySource(properties = { "shouldProcessOutOfSequencePrices=true" })
@DisplayName("Deactivated Tpr Oos Processing Acceptance Test")
public class DeactivatedTprOosProcessingAcceptanceTest extends AbstractPriceAcceptanceTest {

    private static final String BASE_DIRECTORY = "conditionType";

    private static final String SUB_DIRECTORY = "outOfSequence";

    private static final String DEACTIVATED_TPR_DIRECTORY = "/deactivatedtpr";

    private static final String FILENAME_PRICES_SINGLE_DEACTIVATED_TPR = BASE_DIRECTORY + "/deactivated-tpr-single.xml";

    private static final String FILENAME_PRICES_SECOND_DEACTIVATED_TPR = BASE_DIRECTORY + "/second-deactivated-tpr.xml";

    private static final String FILENAME_PRICES_INITIAL_TPR = BASE_DIRECTORY + "/sample-price-out-of-sequence-initial-tpr.xml";

    private static final String FILENAME_PRICES_SCENARIO1 = BASE_DIRECTORY + "/testscenario1.xml";

    private static final String FILENAME_PRICES_SCENARIO2 = BASE_DIRECTORY + "/testscenario2.xml";

    private static final String FILENAME_PRICES_DEACTIVATED_TPR_1 = SUB_DIRECTORY + DEACTIVATED_TPR_DIRECTORY + "/test-deactivated-tpr-file1.xml";

    private static final String FILENAME_PRICES_DEACTIVATED_TPR_2 = SUB_DIRECTORY + DEACTIVATED_TPR_DIRECTORY + "/test-deactivated-tpr-file2.xml";

    private static final String FILENAME_PRICES_DEACTIVATED_TPR_3 = SUB_DIRECTORY + DEACTIVATED_TPR_DIRECTORY + "/test-deactivated-tpr-file3.xml";

    private static final String FILENAME_PRICES_DEACTIVATED_TPR_4 = SUB_DIRECTORY + DEACTIVATED_TPR_DIRECTORY + "/test-deactivated-tpr-file4.xml";

    private static final String FILENAME_PRICES_DEACTIVATED_TPR_SC2_1 = SUB_DIRECTORY + DEACTIVATED_TPR_DIRECTORY + "/test-deactivated-tpr-sc2-file1.xml";

    private static final String FILENAME_PRICES_DEACTIVATED_TPR_SC2_2 = SUB_DIRECTORY + DEACTIVATED_TPR_DIRECTORY + "/test-deactivated-tpr-sc2-file2.xml";

    private static final String FILENAME_PRICES_DEACTIVATED_TPR_SC2_3 = SUB_DIRECTORY + DEACTIVATED_TPR_DIRECTORY + "/test-deactivated-tpr-sc2-file3.xml";

    private static final String FILENAME_PRICES_DEACTIVATED_TPR_SC2_4 = SUB_DIRECTORY + DEACTIVATED_TPR_DIRECTORY + "/test-deactivated-tpr-sc2-file4.xml";

    @Autowired
    private PriceRepository priceRepository;

    // @Before
    // public void setup() {
    // final Price price = ConditionTypePriceFactory.buildPricesForDeactivatedTpr();
    // priceRepository.save(price);
    // }
    @Test
    @DisplayName("Should Delete Future Vka 0 s When That Vka 0 Is Not Received")
     // issue
    public void shouldDeleteFutureVka0sWhenThatVka0IsNotReceived() throws Exception {
        addMessageFromFile(i0020Topics.get(0), FILENAME_PRICES_SINGLE_DEACTIVATED_TPR);
        addMessageFromFile(i0020Topics.get(0), FILENAME_PRICES_INITIAL_TPR);
        processMessages();
        expect(ConditionTypePriceFactory.buildPriceAfterSingleDeactivatedTpr());
        assertActualIsExpected();
    }

    @Test
    @DisplayName("Should Delete All Future Vka 0 s When No Vka 0 Is Received")
    public void shouldDeleteAllFutureVka0sWhenNoVka0IsReceived() throws Exception {
        addMessageFromFile(i0020Topics.get(0), FILENAME_PRICES_SECOND_DEACTIVATED_TPR);
        addMessageFromFile(i0020Topics.get(0), FILENAME_PRICES_INITIAL_TPR);
        processMessages();
        expect(ConditionTypePriceFactory.buildPriceAfterAllFutureTprsAreDeactivated());
        assertActualIsExpected();
    }

    @Test
    @DisplayName("Should Test Long Promotion")
    public void shouldTestLongPromotion() throws Exception {
        addMessageFromFile(i0020Topics.get(0), FILENAME_PRICES_DEACTIVATED_TPR_SC2_1);
        addMessageFromFile(i0020Topics.get(0), FILENAME_PRICES_DEACTIVATED_TPR_SC2_2);
        addMessageFromFile(i0020Topics.get(0), FILENAME_PRICES_DEACTIVATED_TPR_SC2_3);
        addMessageFromFile(i0020Topics.get(0), FILENAME_PRICES_DEACTIVATED_TPR_SC2_4);
        processMessages();
        expect(ConditionTypePriceFactory.buildPriceForLongRunningTpr());
        assertActualIsExpected();
    }

    @Test
    @DisplayName("Should Test Deactivated Tpr")
    public void shouldTestDeactivatedTpr() throws Exception {
        addMessageFromFile(i0020Topics.get(0), FILENAME_PRICES_DEACTIVATED_TPR_1);
        addMessageFromFile(i0020Topics.get(0), FILENAME_PRICES_DEACTIVATED_TPR_2);
        addMessageFromFile(i0020Topics.get(0), FILENAME_PRICES_DEACTIVATED_TPR_3);
        addMessageFromFile(i0020Topics.get(0), FILENAME_PRICES_DEACTIVATED_TPR_4);
        processMessages();
        expect(ConditionTypePriceFactory.buildPriceWhenTprInHighPriorityListIsInvalid());
        assertActualIsExpected();
    }
}
