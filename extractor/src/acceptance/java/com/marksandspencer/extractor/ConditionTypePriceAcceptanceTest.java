package com.marksandspencer.extractor;

//import com.marksandspencer.extractor.factory.price.ConditionTypePriceFactory;
//import org.junit.jupiter.api.Test;

public class ConditionTypePriceAcceptanceTest extends AbstractPriceAcceptanceTest {

//    private static final String BASE_DIRECTORY = "conditionType";
//
//    private static final String FILENAME_PRICES_VKA0 = BASE_DIRECTORY + "/single-vka0.xml";
//
//    private static final String FILENAME_PRICES_VKA0_TPR = BASE_DIRECTORY + "/single-vka0-tpr.xml";
//
//    private static final String FILENAME_PRICES_VKP0 = BASE_DIRECTORY + "/single-vkp0.xml";
//
//    private static final String FILENAME_PRICES_VKA0_AND_VKP0 = BASE_DIRECTORY + "/vka0-and-vkp0.xml";
//
//    private static final String FILENAME_PRICES_VKA0_AND_VKP0_WITH_SAME_DATE_RANGE = BASE_DIRECTORY + "/vka0-and-vkp0-with-same-date-range.xml";
//
//    private static final String FILENAME_PRICES_VKA0_WITH_DATE_RANGE_ACROSS_MULTIPLE_VKP0S = BASE_DIRECTORY + "/vka0-with-date-range-across-multiple-vkp0s.xml";
//
//    private static final String FILENAME_PRICES_VKA0_WITH_VALIDFROM_AFTER_VKP0_AND_VALIDTO_BEFORE_VKP0 = BASE_DIRECTORY + "/vka0-validFrom-after-vkp0-and-validTo-before-vkp0.xml";
//
//    private static final String FILENAME_PRICES_VKA0_WITH_VALIDFROM_EQUAL_VKP0_AND_VALIDTO_BEFORE_VKP0 = BASE_DIRECTORY + "/vka0-validFrom-equal-vkp0-and-vka0-validTo-before-vkp0.xml";
//
//    private static final String FILENAME_PRICES_VKA0_BEFORE_VKP0_AND_VALIDTO_AFTER_VKP0_VALIDFROM = BASE_DIRECTORY + "/vka0-validFrom-before-vkp0-and-validTo-before-vkp0-and-validTo-after-vkp0-validFrom.xml";
//
//    private static final String FILENAME_PRICES_MULTIPLE_VKA0_ON_VKP0 = BASE_DIRECTORY + "/vkp0-and-multiple-vka0.xml";
//
//    private static final String FILENAME_PRICES_NON_OVERLAPPING_VKP0_VKA0_DATES = BASE_DIRECTORY + "/vka0-and-vkp0-with-non-overlapping-dates.xml";
//
//    private static final String FILENAME_PRICES_MULTIPLE_VKA0S_AND_VKP0_WITH_SAME_START_DATE = BASE_DIRECTORY + "/multiple-vka0-and-vkp0-with-same-start-date.xml";
//
//    private static final String FILENAME_PRICES_VKP0_AFTER_VKA0 = BASE_DIRECTORY + "/vkp0-after-vka0.xml";
//
//    private static final String FILENAME_PRICES_VKP0_OVERLAPPING_VKA0 = BASE_DIRECTORY + "/vkp0-overlapping-vka0.xml";
//
//    private static final String FILENAME_PRICES_VKA0_SHORTENED_SINGLE_DAY = BASE_DIRECTORY + "/single-vka0-shortened-single-day.xml";
//
//    private static final String FILENAME_PRICES_VKA0_SHORTENED_MULTIPLE_DAYS = BASE_DIRECTORY + "/single-vka0-shortened-multiple-days.xml";
//
//    private static final String FILENAME_PRICES_VKP0_SHORTENED_TO_ONE_DAY = BASE_DIRECTORY + "/single-vkp0-shortened-to-one-day.xml";
//
//    private static final String FILENAME_PRICES_ZMSP = BASE_DIRECTORY + "/single-zmsp.xml";
//
//    private static final String FILENAME_PRICES_ZMSP_SHORTENED_TO_ONE_DAY = BASE_DIRECTORY + "/single-zmsp-shortened-to-one-day.xml";
//
//
//
//    @Test
//    // 2018        2019
//    // <-----VKA0----->
//    //
//    //
//    // merged:
//    // <-----VKA0----->
//    public void shouldProcessVka0Price() throws Exception {
//        addMessageFromFile(i0020Topics.get(0), FILENAME_PRICES_VKA0);
//        processMessages();
//
//        expect(ConditionTypePriceFactory.buildSingleVka0Price());
//
//        assertActualIsExpected();
//    }
//
//    @Test
//    // 2018        2019
//    // <-----VKA0----->
//    //
//    //
//    // merged:
//    // <-----VKA0----->
//    public void shouldProcessVka0PriceForTprWithWasPrice() throws Exception {
//        addMessageFromFile(i0020Topics.get(0), FILENAME_PRICES_VKA0_TPR);
//
//        processMessages();
//
//        expect(ConditionTypePriceFactory.buildSingleVka0PriceForTprWithWasPrice());
//
//        assertActualIsExpected();
//    }
//
//    @Test
//    // 2018        9999
//    //
//    // <-----VKP0----->
//    //
//    // merged:
//    // <-----VKP0----->
//    public void shouldProcessVkp0Price() throws Exception {
//        addMessageFromFile(i0020Topics.get(0), FILENAME_PRICES_VKP0);
//        processMessages();
//
//        expect(ConditionTypePriceFactory.buildSingleVkp0Price());
//
//        assertActualIsExpected();
//    }
//
//    @Test
//    // 2018        2019        9999
//    // <---VKA0--->
//    //             <-----VKP0----->
//    //
//    // merged:
//    // <---VKA0---><-----VKP0----->
//    public void shouldProcessVka0AndVkp0Prices() throws Exception {
//        addMessageFromFile(i0020Topics.get(0), FILENAME_PRICES_VKA0_AND_VKP0);
//        processMessages();
//
//        expect(ConditionTypePriceFactory.buildVka0AndVkp0Price());
//
//        assertActualIsExpected();
//    }
//
//    @Test
//    // 2018        2019
//    // <---VKA0--->
//    // <---VKP0--->
//    //
//    // merged:
//    // <---VKA0--->
//    public void shouldProcessVka0AndVkp0PricesWithSameDateRange() throws Exception {
//        addMessageFromFile(i0020Topics.get(0), FILENAME_PRICES_VKA0_AND_VKP0_WITH_SAME_DATE_RANGE);
//        processMessages();
//
//        expect(ConditionTypePriceFactory.buildVka0AndVkp0PriceWithSameDateRange());
//
//        assertActualIsExpected();
//    }
//
//    @Test
//    // 2017        2018        2019        2020        2021
//    //             <----------VKA0-------->
//    // <----------VKP0--------><----------VKP0-------->
//    //
//    // merged:
//    // <---VKP0---><-----------VKA0-------><---VKP0--->
//    public void shouldProcessVka0WithDateRangeAcrossMultipleVkp0s() throws Exception {
//        addMessageFromFile(i0020Topics.get(0), FILENAME_PRICES_VKA0_WITH_DATE_RANGE_ACROSS_MULTIPLE_VKP0S);
//        processMessages();
//
//        expect(ConditionTypePriceFactory.buildVka0WithDateRangeAcrossMultipleVkp0s());
//
//        assertActualIsExpected();
//    }
//
//
//    @Test
//    // 2017        2018        2019        2020
//    //             <----VKA0-->
//    // <----------VKP0------------------------>
//    //
//    // merged:
//    // <---VKP0---><--VKA0-----><---VKP0------>
//    public void shouldProcessVka0WithFromDateAfterVkp0AndToDateBeforeVkp0() throws Exception {
//        addMessageFromFile(i0020Topics.get(0), FILENAME_PRICES_VKA0_WITH_VALIDFROM_AFTER_VKP0_AND_VALIDTO_BEFORE_VKP0);
//        processMessages();
//
//        expect(ConditionTypePriceFactory.buildVka0WithToDateBeforeVkp0AndFromDateAfterVkP0());
//
//        assertActualIsExpected();
//    }
//
//    //@Test
//    // 2018        2019        2020
//    // <---VKA0-->
//    // <----------VKP0------------------------>
//    //
//    // merged:
//    // <---VKA0---><--VKP0-------------------->
//    public void shouldProcessVka0WithFromDateEqualToVkp0AndToDateBeforeVkp0() throws Exception {
//        addMessageFromFile(i0020Topics.get(0), FILENAME_PRICES_VKA0_WITH_VALIDFROM_EQUAL_VKP0_AND_VALIDTO_BEFORE_VKP0);
//        processMessages();
//
//        expect(ConditionTypePriceFactory.buildVka0WithFromDateEqualToVkp0AndToDateBeforeVkP0());
//
//        assertActualIsExpected();
//    }
//
//    @Test
//    // 2017      2018      2019        2020
//    // <---VKA0----------->
//    //          <----------VKP0------->
//    //
//    // merged:
//    // <---VKA0------------><--VKP0------->
//    public void shouldProcessVkaEarlierThanVkp0AndValidToAfterVkp0ValidFrom() throws Exception {
//        addMessageFromFile(i0020Topics.get(0), FILENAME_PRICES_VKA0_BEFORE_VKP0_AND_VALIDTO_AFTER_VKP0_VALIDFROM);
//        processMessages();
//
//        expect(ConditionTypePriceFactory.buildVka0BeforeVkp0AndValidToAfterVkp0ValidFrom());
//
//        assertActualIsExpected();
//    }
//
//    @Test
//    // 2017        2018        2019        2020
//    //             <----VKA0--><---VKA0--->
//    // <----------VKP0------------------------>
//    //
//    // merged:
//    // <---VKP0---><---VKA0---><---VKA0---><------VKP0------>
//    public void shouldProcessMultipleVka0PricesOnTopOfVkp0() throws Exception {
//        addMessageFromFile(i0020Topics.get(0), FILENAME_PRICES_MULTIPLE_VKA0_ON_VKP0);
//        processMessages();
//
//        expect(ConditionTypePriceFactory.buildMultipleVka0PricesOnVkp0Price());
//        assertActualIsExpected();
//    }
//
//    @Test
//    // 2018        2019           2020     2021
//    // (Message 1)
//    //             <----VKA0--><---VKA0---><---------VKP0----->
//    // (Message 2)
//    // <----------VKP0---------------------------------------->
//    //
//    // merged:
//    // <---VKP0---><---VKA0---><---VKA0---><------VKP0-------->
//    public void shouldProcessNewVkp0ForEntireDateRangeofOldVka0Vkp0() throws Exception {
//        addMessageFromFile(i0020Topics.get(0), FILENAME_PRICES_NON_OVERLAPPING_VKP0_VKA0_DATES);
//        addMessageFromFile(i0020Topics.get(0), FILENAME_PRICES_VKP0);
//        processMessages();
//
//        expect(ConditionTypePriceFactory.buildNewVkp0OverEntireDateRangeOfOldVka0AndVkp0());
//        assertActualIsExpected();
//    }
//
//
//    @Test
//    // 2018            2019
//    // <VKA0>
//    // <---VKA0-------->
//    // <---------VKP0--------------------------->
//
//    // merged:
//    // <VKA0><VKA0---------><------VKP0-------->
//    public void shouldProcessVkp0AndMultipleVka0sHavingSameStartDate() throws Exception {
//        addMessageFromFile(i0020Topics.get(0), FILENAME_PRICES_MULTIPLE_VKA0S_AND_VKP0_WITH_SAME_START_DATE);
//        processMessages();
//
//        expect(ConditionTypePriceFactory.buildOverLappingVkA0());
//        assertActualIsExpected();
//    }
//
//
//    @Test
//    // 2017   2018     2019
//    // (Message 1)
//    // <---VKA0--------><--VKP0-------------->
//    // (Message 2)
//    //        <-VKP0---><--VKP0-------------->
//
//    // merged:
//    // <VKA0-----------><-----VKP0----------->
//    public void shouldProcessVkp0OverlappingVka0() throws Exception {
//        addMessageFromFile(i0020Topics.get(0), FILENAME_PRICES_VKP0_AFTER_VKA0);
//        addMessageFromFile(i0020Topics.get(0), FILENAME_PRICES_VKP0_OVERLAPPING_VKA0);
//
//        processMessages();
//
//        expect(ConditionTypePriceFactory.buildVkp0OverLappingVka0());
//        assertActualIsExpected();
//    }
//
//    @Test
//    // 2018     2019
//    // (Message 1)
//    // <--VKA0-->
//    // (Message 2)
//    // <-VKA0->
//
//    // output:
//    // <-VKA0->
//    public void shouldShortenExistingVka0PriceByOneDay() throws Exception {
//        addMessageFromFile(i0020Topics.get(0), FILENAME_PRICES_VKA0);
//        addMessageFromFile(i0020Topics.get(0), FILENAME_PRICES_VKA0_SHORTENED_SINGLE_DAY);
//
//        processMessages();
//
//        expect(ConditionTypePriceFactory.buildShortenedVka0Price(1));
//        assertActualIsExpected();
//    }
//
//    @Test
//    public void shouldShortenExistingVka0PriceByMultipleDays() throws Exception {
//        addMessageFromFile(i0020Topics.get(0), FILENAME_PRICES_VKA0);
//        addMessageFromFile(i0020Topics.get(0), FILENAME_PRICES_VKA0_SHORTENED_MULTIPLE_DAYS);
//
//        processMessages();
//
//        expect(ConditionTypePriceFactory.buildShortenedVka0Price(2));
//        assertActualIsExpected();
//    }
//
//    @Test
//    public void shouldShortenVkp0ToOneDay() throws Exception {
//        addMessageFromFile(i0020Topics.get(0), FILENAME_PRICES_VKP0);
//        addMessageFromFile(i0020Topics.get(0), FILENAME_PRICES_VKP0_SHORTENED_TO_ONE_DAY);
//
//        processMessages();
//
//        expect(ConditionTypePriceFactory.buildShortenedVkp0Price(1));
//        assertActualIsExpected();
//    }
//
//    @Test
//    // 2018        9999
//    // <-----ZMSP----->
//    //
//    //
//    // merged:
//    // <-----ZMSP----->
//    public void shouldProcessZmspPrice() throws Exception {
//        addMessageFromFile(i0020Topics.get(0), FILENAME_PRICES_ZMSP);
//        processMessages();
//
//        expect(ConditionTypePriceFactory.buildSingleZmspPrice());
//
//        assertActualIsExpected();
//    }
//
//    @Test
//    public void shouldShortenZmspToOneDay() throws Exception {
//        addMessageFromFile(i0020Topics.get(0), FILENAME_PRICES_ZMSP);
//        addMessageFromFile(i0020Topics.get(0), FILENAME_PRICES_ZMSP_SHORTENED_TO_ONE_DAY);
//
//        processMessages();
//
//        expect(ConditionTypePriceFactory.buildShortenedZmspPrice(1));
//        assertActualIsExpected();
//    }

}

