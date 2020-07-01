package com.marksandspencer.extractor.json.conditiontype;

import com.marksandspencer.extractor.AbstractPriceAcceptanceTest;
import com.marksandspencer.extractor.domain.persistence.Price;
import com.marksandspencer.extractor.factory.price.ConditionTypePriceFactory;
import com.marksandspencer.extractor.repository.PriceRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.TestPropertySource;

@TestPropertySource(properties = { "kafka.listeningInterface=i2789" })
@DisplayName("Vka 0 Processing Acceptance Test")
public class Vka0ProcessingAcceptanceTest extends AbstractPriceAcceptanceTest {

    private static final String BASE_DIRECTORY = "json";

    private static final String SUB_DIRECTORY = "/conditionType";

    private static final String FILENAME_PRICES_VKA0_2017 = BASE_DIRECTORY + SUB_DIRECTORY + "/vka0-2017.json";

    private static final String FILENAME_PRICES_VKA0_2020 = BASE_DIRECTORY + SUB_DIRECTORY + "/vka0-2020.json";

    private static final String FILENAME_PRICES_VKA0_2017_AND_2018_2019 = BASE_DIRECTORY + SUB_DIRECTORY + "/vka0-2017-and-2018-2019.json";

    private static final String FILENAME_PRICES_VKA0_2018_AND_2020 = BASE_DIRECTORY + SUB_DIRECTORY + "/vka0-2018-and-2020.json";

    private static final String FILENAME_PRICES_VKA0_2018_NEW_PROMOTION = BASE_DIRECTORY + SUB_DIRECTORY + "/vka0-2018-new-promotion.json";

    private static final String FILENAME_PRICES_VKA0_2019_NEW_PROMOTION = BASE_DIRECTORY + SUB_DIRECTORY + "/vka0-2019-new-promotion.json";

    private static final String FILENAME_PRICES_VKA0_2020_NEW_PROMOTION = BASE_DIRECTORY + SUB_DIRECTORY + "/vka0-2020-new-promotion.json";

    @Autowired
    private PriceRepository priceRepository;

    @BeforeEach
    public void setup() {
        final Price price = ConditionTypePriceFactory.buildVka0PricesForTpr();
        priceRepository.save(price);
    }

    @Test
    @DisplayName("Should Delete Missing Future Vka 0 s On Update")
    public void shouldDeleteMissingFutureVka0sOnUpdate() throws Exception {
        addMessageFromFile(i2789Topics.get(0), FILENAME_PRICES_VKA0_2017);
        processMessages();
        expect(ConditionTypePriceFactory.buildVka0PriceFrom2017ForTpr());
        assertActualIsExpected();
    }

    @Test
    @DisplayName("Should Replace Future Vka 0 s On Overlapping Update")
    public void shouldReplaceFutureVka0sOnOverlappingUpdate() throws Exception {
        addMessageFromFile(i2789Topics.get(0), FILENAME_PRICES_VKA0_2017_AND_2018_2019);
        processMessages();
        expect(ConditionTypePriceFactory.buildVka0PriceFrom2017And20182019ForTpr());
        assertActualIsExpected();
    }

    @Test
    @DisplayName("Should Delete Future Vka 0 s On Non Overlapping Update")
    public void shouldDeleteFutureVka0sOnNonOverlappingUpdate() throws Exception {
        addMessageFromFile(i2789Topics.get(0), FILENAME_PRICES_VKA0_2018_AND_2020);
        processMessages();
        expect(ConditionTypePriceFactory.buildVka0PriceFrom2017And2018And2020ForTpr());
        assertActualIsExpected();
    }

    @Test
    @DisplayName("Should Add Vka 0 With New Promotion Id")
    public void shouldAddVka0WithNewPromotionId() throws Exception {
        addMessageFromFile(i2789Topics.get(0), FILENAME_PRICES_VKA0_2020_NEW_PROMOTION);
        processMessages();
        expect(ConditionTypePriceFactory.buildVka0PricesWithNewPromotionFor2020ForTpr());
        assertActualIsExpected();
    }

    @Test
    @DisplayName("Should Replace Vka 0 With New Promotion Id")
    public void shouldReplaceVka0WithNewPromotionId() throws Exception {
        addMessageFromFile(i2789Topics.get(0), FILENAME_PRICES_VKA0_2019_NEW_PROMOTION);
        processMessages();
        expect(ConditionTypePriceFactory.buildVka0PricesWithNewPromotionFor2019ForTpr());
        assertActualIsExpected();
    }

    @Test
    @DisplayName("Should Replace Intermediate Vka 0 With New Promotion Id")
    public void shouldReplaceIntermediateVka0WithNewPromotionId() throws Exception {
        addMessageFromFile(i2789Topics.get(0), FILENAME_PRICES_VKA0_2018_NEW_PROMOTION);
        processMessages();
        expect(ConditionTypePriceFactory.buildVka0PricesWithNewPromotionFor2018ForTpr());
        assertActualIsExpected();
    }

    @Test
    @DisplayName("Should Reuse Promotion Id From New Vka 0 After Disuse")
    public void shouldReusePromotionIdFromNewVka0AfterDisuse() throws Exception {
        addMessageFromFile(i2789Topics.get(0), FILENAME_PRICES_VKA0_2019_NEW_PROMOTION);
        addMessageFromFile(i2789Topics.get(0), FILENAME_PRICES_VKA0_2020);
        processMessages();
        expect(ConditionTypePriceFactory.buildVka0PricesWithReusedPromotionIn2020ForTpr());
        assertActualIsExpected();
    }

    @Test
    @DisplayName("Should Delete Future Vka 0 s When No Vka 0 s Received")
    public void shouldDeleteFutureVka0sWhenNoVka0sReceived() throws Exception {
        addMessageFromFile(i2789Topics.get(0), FILENAME_PRICES_VKA0_2018_AND_2020);
        processMessages();
        expect(ConditionTypePriceFactory.buildVka0PriceFrom2017And2018And2020ForTpr());
        assertActualIsExpected();
    }
}
