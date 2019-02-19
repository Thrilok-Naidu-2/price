package com.marksandspencer.extractor.conditiontype;

import com.marksandspencer.extractor.AbstractPriceAcceptanceTest;
import com.marksandspencer.extractor.domain.persistence.Price;
import com.marksandspencer.extractor.factory.price.ConditionTypePriceFactory;
import com.marksandspencer.extractor.repository.PriceRepository;
import org.junit.Before;
import org.junit.Test;
import org.springframework.beans.factory.annotation.Autowired;

public class Vka0ProcessingAcceptanceTest extends AbstractPriceAcceptanceTest {

    private static final String BASE_DIRECTORY = "conditionType";

    private static final String FILENAME_PRICES_VKA0_2017 = BASE_DIRECTORY + "/vka0-2017.xml";

    private static final String FILENAME_PRICES_VKA0_2017_AND_2018_2019 = BASE_DIRECTORY + "/vka0-2017-and-2018-2019.xml";

    private static final String FILENAME_PRICES_VKA0_2018_AND_2020 = BASE_DIRECTORY + "/vka0-2018-and-2020.xml";

    @Autowired
    private PriceRepository priceRepository;

    @Before
    public void setup() {
        final Price price = ConditionTypePriceFactory.buildVka0Prices();
        priceRepository.save(price);
    }

    @Test
    public void shouldDeleteMissingFutureVka0sOnUpdate() throws Exception {
        addMessageFromFile(i0020Topics.get(0), FILENAME_PRICES_VKA0_2017);
        processMessages();

        expect(ConditionTypePriceFactory.buildVka0PriceFrom2017());

        assertActualIsExpected();
    }

    @Test
    public void shouldReplaceFutureVka0sOnOverlappingUpdate() throws Exception {
        addMessageFromFile(i0020Topics.get(0), FILENAME_PRICES_VKA0_2017_AND_2018_2019);
        processMessages();

        expect(ConditionTypePriceFactory.buildVka0PriceFrom2017And20182019());

        assertActualIsExpected();
    }

    @Test
    public void shouldDeleteFutureVka0sOnNonOverlappingUpdate() throws Exception {
        addMessageFromFile(i0020Topics.get(0), FILENAME_PRICES_VKA0_2018_AND_2020);
        processMessages();
        expect(ConditionTypePriceFactory.buildVka0PriceFrom2017And2018And2020());
        assertActualIsExpected();
    }
}
