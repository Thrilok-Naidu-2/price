package com.marksandspencer.extractor.json.conditiontype;

import com.marksandspencer.extractor.AbstractPriceAcceptanceTest;
import com.marksandspencer.extractor.domain.persistence.Price;
import com.marksandspencer.extractor.factory.price.ConditionTypePriceFactory;
import com.marksandspencer.extractor.repository.PriceRepository;
import org.junit.Before;
import org.junit.Ignore;
import org.junit.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.TestPropertySource;

@TestPropertySource(properties = {
        "kafka.listeningInterface=i2789"
})
@Ignore
public class DeactivatedTprProcessingAcceptanceTest extends AbstractPriceAcceptanceTest {

    private static final String BASE_DIRECTORY = "json";

    private static final String SUB_DIRECTORY = "/conditionType";

    private static final String FILENAME_PRICES_SINGLE_DEACTIVATED_TPR = BASE_DIRECTORY + SUB_DIRECTORY +  "/deactivated-tpr-single.json";

    private static final String FILENAME_PRICES_SECOND_DEACTIVATED_TPR = BASE_DIRECTORY + SUB_DIRECTORY + "/second-deactivated-tpr.json";


    @Before
    public void setup() {
        final Price price = ConditionTypePriceFactory.buildPricesForDeactivatedTpr();
        priceRepository.save(price);
    }

    @Test
    public void shouldDeleteFutureVka0sWhenThatVka0IsNotReceived() throws Exception {
        addMessageFromFile(i2789Topics.get(0), FILENAME_PRICES_SINGLE_DEACTIVATED_TPR);

        processMessages();

        expect(ConditionTypePriceFactory.buildPriceAfterSingleDeactivatedTpr());

        assertActualIsExpected();
    }

    @Test
    public void shouldDeleteAllFutureVka0sWhenNoVka0IsReceived() throws Exception {
        addMessageFromFile(i2789Topics.get(0), FILENAME_PRICES_SECOND_DEACTIVATED_TPR);

        processMessages();

        expect(ConditionTypePriceFactory.buildPriceAfterAllFutureTprsAreDeactivated());

        assertActualIsExpected();
    }


}
