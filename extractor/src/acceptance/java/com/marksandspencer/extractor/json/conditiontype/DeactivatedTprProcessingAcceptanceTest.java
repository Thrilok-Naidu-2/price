package com.marksandspencer.extractor.json.conditiontype;

import com.marksandspencer.extractor.AbstractPriceAcceptanceTest;
import com.marksandspencer.extractor.domain.persistence.Price;
import com.marksandspencer.extractor.factory.price.ConditionTypePriceFactory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.test.context.TestPropertySource;

@TestPropertySource(properties = { "kafka.listeningInterface=i2789" })
@DisplayName("Deactivated Tpr Processing Acceptance Test")
public class DeactivatedTprProcessingAcceptanceTest extends AbstractPriceAcceptanceTest {

    private static final String BASE_DIRECTORY = "json";

    private static final String SUB_DIRECTORY = "/conditionType";

    private static final String FILENAME_PRICES_SINGLE_DEACTIVATED_TPR = BASE_DIRECTORY + SUB_DIRECTORY + "/deactivated-tpr-single.json";

    private static final String FILENAME_PRICES_SECOND_DEACTIVATED_TPR = BASE_DIRECTORY + SUB_DIRECTORY + "/second-deactivated-tpr.json";

    @BeforeEach
    public void setup() {
        final Price price = ConditionTypePriceFactory.buildPricesForDeactivatedTpr();
        priceRepository.save(price);
    }

    @Test
    @DisplayName("Should Delete Future Vka 0 s When That Vka 0 Is Not Received")
    public void shouldDeleteFutureVka0sWhenThatVka0IsNotReceived() throws Exception {
        addMessageFromFile(i2789Topics.get(0), FILENAME_PRICES_SINGLE_DEACTIVATED_TPR);
        processMessages();
        expect(ConditionTypePriceFactory.buildPriceAfterSingleDeactivatedTprWithTprInfo());
        assertActualIsExpected();
    }

    @Test
    @DisplayName("Should Delete All Future Vka 0 s When No Vka 0 Is Received")
    public void shouldDeleteAllFutureVka0sWhenNoVka0IsReceived() throws Exception {
        addMessageFromFile(i2789Topics.get(0), FILENAME_PRICES_SECOND_DEACTIVATED_TPR);
        processMessages();
        expect(ConditionTypePriceFactory.buildPriceAfterAllFutureTprsAreDeactivated());
        assertActualIsExpected();
    }
}
