package com.marksandspencer.extractor.json.conditiontype;

import com.marksandspencer.extractor.AbstractPriceAcceptanceTest;
import com.marksandspencer.extractor.domain.persistence.Price;
import com.marksandspencer.extractor.factory.price.ConditionTypePriceFactory;
import com.marksandspencer.extractor.repository.PriceRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.TestPropertySource;

@Disabled
@TestPropertySource(properties = {
        "spring.kafka.listeningInterface=i2789"
        })
public class Vka0ProcessingAcceptanceTest extends AbstractPriceAcceptanceTest {

    private static final String BASE_DIRECTORY = "json";

    private static final String SUB_DIRECTORY = "/conditionType";

    private static final String FILENAME_PRICES_VKA0_2017 = BASE_DIRECTORY + SUB_DIRECTORY + "/vka0-2017.json";

    private static final String FILENAME_PRICES_VKA0_2020 = BASE_DIRECTORY + SUB_DIRECTORY + "/vka0-2020.json";

    private static final String FILENAME_PRICES_VKA0_2017_AND_2018_2019 = BASE_DIRECTORY + SUB_DIRECTORY  + "/vka0-2017-and-2018-2019.json";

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
    public void shouldDeleteMissingFutureVka0sOnUpdate() throws Exception {
        addMessageFromFile(i2789Topics.get(0), FILENAME_PRICES_VKA0_2017);
        processMessages();

        expect(ConditionTypePriceFactory.buildVka0PriceFrom2017ForTpr());

        assertActualIsExpected();
    }

    @Test
    public void shouldReplaceFutureVka0sOnOverlappingUpdate() throws Exception {
        addMessageFromFile(i2789Topics.get(0), FILENAME_PRICES_VKA0_2017_AND_2018_2019);
        processMessages();

        expect(ConditionTypePriceFactory.buildVka0PriceFrom2017And20182019ForTpr());

        assertActualIsExpected();
    }

    @Test
    public void shouldDeleteFutureVka0sOnNonOverlappingUpdate() throws Exception {
        addMessageFromFile(i2789Topics.get(0), FILENAME_PRICES_VKA0_2018_AND_2020);
        processMessages();
        expect(ConditionTypePriceFactory.buildVka0PriceFrom2017And2018And2020ForTpr());
        assertActualIsExpected();
    }

    @Test
    public void shouldAddVka0WithNewPromotionId() throws Exception {
        addMessageFromFile(i2789Topics.get(0), FILENAME_PRICES_VKA0_2020_NEW_PROMOTION);
        processMessages();
        expect(ConditionTypePriceFactory.buildVka0PricesWithNewPromotionFor2020ForTpr());
        assertActualIsExpected();
    }

    @Test
    public void shouldReplaceVka0WithNewPromotionId() throws Exception {
        addMessageFromFile(i2789Topics.get(0), FILENAME_PRICES_VKA0_2019_NEW_PROMOTION);
        processMessages();
        expect(ConditionTypePriceFactory.buildVka0PricesWithNewPromotionFor2019ForTpr());
        assertActualIsExpected();
    }

    @Test
    public void shouldReplaceIntermediateVka0WithNewPromotionId() throws Exception {
        addMessageFromFile(i2789Topics.get(0), FILENAME_PRICES_VKA0_2018_NEW_PROMOTION);
        processMessages();
        expect(ConditionTypePriceFactory.buildVka0PricesWithNewPromotionFor2018ForTpr());
        assertActualIsExpected();
    }

    @Test
    public void shouldReusePromotionIdFromNewVka0AfterDisuse() throws Exception {
        addMessageFromFile(i2789Topics.get(0), FILENAME_PRICES_VKA0_2019_NEW_PROMOTION);
        addMessageFromFile(i2789Topics.get(0), FILENAME_PRICES_VKA0_2020);
        processMessages();
        expect(ConditionTypePriceFactory.buildVka0PricesWithReusedPromotionIn2020ForTpr());
        assertActualIsExpected();
    }

    @Test
    public void shouldDeleteFutureVka0sWhenNoVka0sReceived() throws Exception {
        addMessageFromFile(i2789Topics.get(0), FILENAME_PRICES_VKA0_2018_AND_2020);
        processMessages();
        expect(ConditionTypePriceFactory.buildVka0PriceFrom2017And2018And2020ForTpr());
        assertActualIsExpected();
    }

}
