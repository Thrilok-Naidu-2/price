package com.marksandspencer.extractor.conditiontype;

import com.marksandspencer.extractor.AbstractPriceAcceptanceTest;
import com.marksandspencer.extractor.domain.persistence.Price;
import com.marksandspencer.extractor.factory.price.ConditionTypePriceFactory;
import com.marksandspencer.extractor.repository.PriceRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

@DisplayName("Vka 0 Processing Acceptance Test")
public class Vka0ProcessingAcceptanceTest extends AbstractPriceAcceptanceTest {

    private static final String BASE_DIRECTORY = "conditionType";

    private static final String FILENAME_PRICES_VKA0_2017 = BASE_DIRECTORY + "/vka0-2017.xml";

    private static final String FILENAME_PRICES_VKA0_2020 = BASE_DIRECTORY + "/vka0-2020.xml";

    private static final String FILENAME_PRICES_VKA0_2017_AND_2018_2019 = BASE_DIRECTORY + "/vka0-2017-and-2018-2019.xml";

    private static final String FILENAME_PRICES_VKA0_2018_AND_2020 = BASE_DIRECTORY + "/vka0-2018-and-2020.xml";

    private static final String FILENAME_PRICES_VKA0_2018_NEW_PROMOTION = BASE_DIRECTORY + "/vka0-2018-new-promotion.xml";

    private static final String FILENAME_PRICES_VKA0_2019_NEW_PROMOTION = BASE_DIRECTORY + "/vka0-2019-new-promotion.xml";

    private static final String FILENAME_PRICES_VKA0_2020_NEW_PROMOTION = BASE_DIRECTORY + "/vka0-2020-new-promotion.xml";

    @Autowired
    private PriceRepository priceRepository;

    @BeforeEach
    public void setup() {
        final Price price = ConditionTypePriceFactory.buildVka0Prices();
        priceRepository.save(price);
    }

    @Test
    @DisplayName("Should Delete Missing Future Vka 0 s On Update")
    public void shouldDeleteMissingFutureVka0sOnUpdate() throws Exception {
        addMessageFromFile(i0020Topics.get(0), FILENAME_PRICES_VKA0_2017);
        processMessages();
        expect(ConditionTypePriceFactory.buildVka0PriceFrom2017());
        assertActualIsExpected();
    }

    @Test
    @DisplayName("Should Replace Future Vka 0 s On Overlapping Update")
    public void shouldReplaceFutureVka0sOnOverlappingUpdate() throws Exception {
        addMessageFromFile(i0020Topics.get(0), FILENAME_PRICES_VKA0_2017_AND_2018_2019);
        processMessages();
        expect(ConditionTypePriceFactory.buildVka0PriceFrom2017And20182019());
        assertActualIsExpected();
    }

    @Test
    @DisplayName("Should Delete Future Vka 0 s On Non Overlapping Update")
    public void shouldDeleteFutureVka0sOnNonOverlappingUpdate() throws Exception {
        addMessageFromFile(i0020Topics.get(0), FILENAME_PRICES_VKA0_2018_AND_2020);
        processMessages();
        expect(ConditionTypePriceFactory.buildVka0PriceFrom2017And2018And2020());
        assertActualIsExpected();
    }

    @Test
    @DisplayName("Should Add Vka 0 With New Promotion Id")
    public void shouldAddVka0WithNewPromotionId() throws Exception {
        addMessageFromFile(i0020Topics.get(0), FILENAME_PRICES_VKA0_2020_NEW_PROMOTION);
        processMessages();
        expect(ConditionTypePriceFactory.buildVka0PricesWithNewPromotionFor2020());
        assertActualIsExpected();
    }

    @Test
    @DisplayName("Should Replace Vka 0 With New Promotion Id")
    public void shouldReplaceVka0WithNewPromotionId() throws Exception {
        addMessageFromFile(i0020Topics.get(0), FILENAME_PRICES_VKA0_2019_NEW_PROMOTION);
        processMessages();
        expect(ConditionTypePriceFactory.buildVka0PricesWithNewPromotionFor2019());
        assertActualIsExpected();
    }

    @Test
    @DisplayName("Should Replace Intermediate Vka 0 With New Promotion Id")
    public void shouldReplaceIntermediateVka0WithNewPromotionId() throws Exception {
        addMessageFromFile(i0020Topics.get(0), FILENAME_PRICES_VKA0_2018_NEW_PROMOTION);
        processMessages();
        expect(ConditionTypePriceFactory.buildVka0PricesWithNewPromotionFor2018());
        assertActualIsExpected();
    }

    @Test
    @DisplayName("Should Reuse Promotion Id From New Vka 0 After Disuse")
    public void shouldReusePromotionIdFromNewVka0AfterDisuse() throws Exception {
        addMessageFromFile(i0020Topics.get(0), FILENAME_PRICES_VKA0_2019_NEW_PROMOTION);
        addMessageFromFile(i0020Topics.get(0), FILENAME_PRICES_VKA0_2020);
        processMessages();
        expect(ConditionTypePriceFactory.buildVka0PricesWithReusedPromotionIn2020());
        assertActualIsExpected();
    }

    @Test
    @DisplayName("Should Delete Future Vka 0 s When No Vka 0 s Received")
    public void shouldDeleteFutureVka0sWhenNoVka0sReceived() throws Exception {
        addMessageFromFile(i0020Topics.get(0), FILENAME_PRICES_VKA0_2018_AND_2020);
        processMessages();
        expect(ConditionTypePriceFactory.buildVka0PriceFrom2017And2018And2020());
        assertActualIsExpected();
    }
}
