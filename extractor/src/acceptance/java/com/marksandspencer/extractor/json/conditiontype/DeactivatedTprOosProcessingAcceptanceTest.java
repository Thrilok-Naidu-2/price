package com.marksandspencer.extractor.json.conditiontype;

import com.marksandspencer.extractor.AbstractPriceAcceptanceTest;
import com.marksandspencer.extractor.factory.price.ConditionTypePriceFactory;
import com.marksandspencer.extractor.repository.PriceRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.TestPropertySource;

@TestPropertySource(properties = { "shouldProcessOutOfSequencePrices=true", "kafka.listeningInterface=i2789" })
@DisplayName("Deactivated Tpr Oos Processing Acceptance Test")
public class DeactivatedTprOosProcessingAcceptanceTest extends AbstractPriceAcceptanceTest {

    private static final String BASE_DIRECTORY = "json/";

    private static final String SUB_DIRECTORY = "conditionType/";

    private static final String OOS_DIRECTORY = "outOfSequence/";

    private static final String FILENAME_PRICES_SINGLE_DEACTIVATED_TPR = BASE_DIRECTORY + SUB_DIRECTORY + "deactivated-tpr-single.json";

    private static final String FILENAME_PRICES_SECOND_DEACTIVATED_TPR = BASE_DIRECTORY + SUB_DIRECTORY + "second-deactivated-tpr.json";

    private static final String FILENAME_PRICES_INITIAL_TPR = BASE_DIRECTORY + SUB_DIRECTORY + "sample-price-out-of-sequence-initial-tpr.json";

    private static final String FILENAME_PRICES_DEACTIVATED_TPR_1 = OOS_DIRECTORY + BASE_DIRECTORY + "test-deactivated-tpr-file1.json";

    private static final String FILENAME_PRICES_DEACTIVATED_TPR_2 = OOS_DIRECTORY + BASE_DIRECTORY + "test-deactivated-tpr-file2.json";

    private static final String FILENAME_PRICES_DEACTIVATED_TPR_3 = OOS_DIRECTORY + BASE_DIRECTORY + "test-deactivated-tpr-file3.json";

    private static final String FILENAME_PRICES_DEACTIVATED_TPR_4 = OOS_DIRECTORY + BASE_DIRECTORY + "test-deactivated-tpr-file4.json";

    private static final String FILENAME_PRICES_DEACTIVATED_TPR_SC2_1 = OOS_DIRECTORY + BASE_DIRECTORY + "test-deactivated-tpr-sc2-file1.json";

    private static final String FILENAME_PRICES_DEACTIVATED_TPR_SC2_2 = OOS_DIRECTORY + BASE_DIRECTORY + "test-deactivated-tpr-sc2-file2.json";

    private static final String FILENAME_PRICES_DEACTIVATED_TPR_SC2_3 = OOS_DIRECTORY + BASE_DIRECTORY + "test-deactivated-tpr-sc2-file3.json";

    private static final String FILENAME_PRICES_DEACTIVATED_TPR_SC2_4 = OOS_DIRECTORY + BASE_DIRECTORY + "test-deactivated-tpr-sc2-file4.json";

    @Autowired
    private PriceRepository priceRepository;

    @Test
    @DisplayName("Should Delete Future Vka 0 s When That Vka 0 Is Not Received")
    public void shouldDeleteFutureVka0sWhenThatVka0IsNotReceived() throws Exception {
        addMessageFromFile(i2789Topics.get(0), FILENAME_PRICES_SINGLE_DEACTIVATED_TPR);
        addMessageFromFile(i2789Topics.get(0), FILENAME_PRICES_INITIAL_TPR);
        processMessages();
        expect(ConditionTypePriceFactory.buildPriceAfterSingleDeactivatedTprWithTprInfo());
        assertActualIsExpected();
    }

    @Test
    @DisplayName("Should Delete All Future Vka 0 s When No Vka 0 Is Received")
    public void shouldDeleteAllFutureVka0sWhenNoVka0IsReceived() throws Exception {
        addMessageFromFile(i2789Topics.get(0), FILENAME_PRICES_SECOND_DEACTIVATED_TPR);
        addMessageFromFile(i2789Topics.get(0), FILENAME_PRICES_INITIAL_TPR);
        processMessages();
        expect(ConditionTypePriceFactory.buildPriceAfterAllFutureTprsAreDeactivated());
        assertActualIsExpected();
    }

    @Test
    @DisplayName("Should Test Long Promotion")
    public void shouldTestLongPromotion() throws Exception {
        addMessageFromFile(i2789Topics.get(0), FILENAME_PRICES_DEACTIVATED_TPR_SC2_1);
        addMessageFromFile(i2789Topics.get(0), FILENAME_PRICES_DEACTIVATED_TPR_SC2_2);
        addMessageFromFile(i2789Topics.get(0), FILENAME_PRICES_DEACTIVATED_TPR_SC2_3);
        addMessageFromFile(i2789Topics.get(0), FILENAME_PRICES_DEACTIVATED_TPR_SC2_4);
        processMessages();
        expect(ConditionTypePriceFactory.buildPriceForLongRunningTpr());
        assertActualIsExpected();
    }

    @Test
    @DisplayName("Should Test Deactivated Tpr")
    public void shouldTestDeactivatedTpr() throws Exception {
        addMessageFromFile(i2789Topics.get(0), FILENAME_PRICES_DEACTIVATED_TPR_1);
        addMessageFromFile(i2789Topics.get(0), FILENAME_PRICES_DEACTIVATED_TPR_2);
        addMessageFromFile(i2789Topics.get(0), FILENAME_PRICES_DEACTIVATED_TPR_3);
        addMessageFromFile(i2789Topics.get(0), FILENAME_PRICES_DEACTIVATED_TPR_4);
        processMessages();
        expect(ConditionTypePriceFactory.buildPriceWhenTprInHighPriorityListIsInvalid());
        assertActualIsExpected();
    }
}
