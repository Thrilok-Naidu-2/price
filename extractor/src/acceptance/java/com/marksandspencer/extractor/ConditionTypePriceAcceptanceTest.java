package com.marksandspencer.extractor;

import com.marksandspencer.extractor.factory.price.ConditionTypePriceFactory;
import org.junit.Test;
import org.springframework.test.context.TestPropertySource;

@TestPropertySource(properties = {"shouldProcessOutOfSequencePrices=false"})
public class ConditionTypePriceAcceptanceTest extends AbstractPriceAcceptanceTest {

    private static final String BASE_DIRECTORY = "conditionType";

    private static final String FILENAME_PRICES_VKA0 = BASE_DIRECTORY + "/single-vka0.xml";

    private static final String FILENAME_PRICES_VKP0 = BASE_DIRECTORY + "/single-vkp0.xml";

    private static final String FILENAME_PRICES_VKA0_AND_VKP0 = BASE_DIRECTORY + "/vkp0-and-vka0.xml";

    private static final String FILENAME_PRICES_VKA0_AND_VKP0_WITH_SAME_DATE_RANGE = BASE_DIRECTORY + "/vkp0-and-vka0-with-same-date-range.xml";

    private static final String FILENAME_PRICES_VKA0_WITH_DATE_RANGE_ACROSS_MULTIPLE_VKP0S = BASE_DIRECTORY + "/vka0-with-date-range-across-multiple-vkp0s.xml";

    @Test
    // 2018        2019
    // <-----VKA0----->
    //
    //
    // merged:
    // <-----VKA0----->
    public void shouldProcessVka0Price() throws Exception {
        addMessageFromFile(i0020Topic, FILENAME_PRICES_VKA0);
        processMessages();

        expect(ConditionTypePriceFactory.buildSingleVka0Price());

        assertActualIsExpected();
    }

    @Test
    // 2018        9999
    //
    // <-----VKP0----->
    //
    // merged:
    // <-----VKP0----->
    public void shouldProcessVkp0Price() throws Exception {
        addMessageFromFile(i0020Topic, FILENAME_PRICES_VKP0);
        processMessages();

        expect(ConditionTypePriceFactory.buildSingleVkp0Price());

        assertActualIsExpected();
    }

    @Test
    // 2018        2019        9999
    // <---VKA0--->
    //             <-----VKP0----->
    //
    // merged:
    // <---VKA0---><-----VKP0----->
    public void shouldProcessVka0AndVkp0Prices() throws Exception {
        addMessageFromFile(i0020Topic, FILENAME_PRICES_VKA0_AND_VKP0);
        processMessages();

        expect(ConditionTypePriceFactory.buildVka0AndVkp0Price());

        assertActualIsExpected();
    }

    @Test
    // 2018        2019
    // <---VKA0--->
    // <---VKP0--->
    //
    // merged:
    // <---VKA0--->
    public void shouldProcessVka0AndVkp0PricesWithSameDateRange() throws Exception {
        addMessageFromFile(i0020Topic, FILENAME_PRICES_VKA0_AND_VKP0_WITH_SAME_DATE_RANGE);
        processMessages();

        expect(ConditionTypePriceFactory.buildVka0AndVkp0PriceWithSameDateRange());

        assertActualIsExpected();
    }

    @Test
    // 2017        2018        2019        2020        2021
    //             <----------VKA0-------->
    // <----------VKP0--------><----------VKP0-------->
    //
    // merged:
    // <---VKP0---><-----------VKA0-------><---VKP0--->
    public void shouldProcessVka0WithDateRangeAcrossMultipleVkp0s() throws Exception {
        addMessageFromFile(i0020Topic, FILENAME_PRICES_VKA0_WITH_DATE_RANGE_ACROSS_MULTIPLE_VKP0S);
        processMessages();

        expect(ConditionTypePriceFactory.buildVka0WithDateRangeAcrossMultipleVkp0s());

        assertActualIsExpected();
    }

}
