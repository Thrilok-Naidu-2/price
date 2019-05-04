package com.marksandspencer.extractor.conditiontype;

import com.marksandspencer.extractor.AbstractPriceAcceptanceTest;
import com.marksandspencer.extractor.domain.persistence.Price;
import com.marksandspencer.extractor.factory.price.ConditionTypePriceFactory;
import com.marksandspencer.extractor.repository.PriceRepository;
import org.junit.Before;
import org.junit.Test;
import org.springframework.beans.factory.annotation.Autowired;

public class DeactivatedTprProcessingAcceptanceTest extends AbstractPriceAcceptanceTest {

    private static final String BASE_DIRECTORY = "conditionType";

    private static final String FILENAME_PRICES_VKA0_2017 = BASE_DIRECTORY + "/vka0-2017.xml";

    private static final String FILENAME_PRICES_VKA0_2020 = BASE_DIRECTORY + "/vka0-2020.xml";

    private static final String FILENAME_PRICES_VKA0_2017_AND_2018_2019 = BASE_DIRECTORY + "/vka0-2017-and-2018-2019.xml";

    private static final String FILENAME_PRICES_VKA0_2018_AND_2020 = BASE_DIRECTORY + "/vka0-2018-and-2020.xml";

    private static final String FILENAME_PRICES_VKA0_2018_NEW_PROMOTION = BASE_DIRECTORY + "/vka0-2018-new-promotion.xml";

    private static final String FILENAME_PRICES_VKA0_2019_NEW_PROMOTION = BASE_DIRECTORY + "/vka0-2019-new-promotion.xml";

    private static final String FILENAME_PRICES_VKA0_2020_NEW_PROMOTION = BASE_DIRECTORY + "/vka0-2020-new-promotion.xml";

    private static final String FILENAME_PRICES_SINGLE_DEACTIVATED_TPR = BASE_DIRECTORY + "/deactivated-tpr-single.xml";

    private static final String FILENAME_PRICES_SECOND_DEACTIVATED_TPR = BASE_DIRECTORY + "/second-deactivated-tpr.xml";



    @Autowired
    private PriceRepository priceRepository;

    @Before
    public void setup() {
        final Price price = ConditionTypePriceFactory.buildPricesForDeactivatedTpr();
        priceRepository.save(price);
    }

    @Test
    public void shouldDeleteFutureVka0sWhenThatVka0IsNotReceived() throws Exception {
        addMessageFromFile(i0020Topics.get(0), FILENAME_PRICES_SINGLE_DEACTIVATED_TPR);

        processMessages();

        expect(ConditionTypePriceFactory.buildPriceAfterSingleDeactivatedTpr());

        assertActualIsExpected();
    }

    @Test
    public void shouldDeleteAllFutureVka0sWhenNoVka0IsReceived() throws Exception {
       // addMessageFromFile(i0020Topics.get(0), FILENAME_PRICES_SINGLE_DEACTIVATED_TPR);
        addMessageFromFile(i0020Topics.get(0), FILENAME_PRICES_SECOND_DEACTIVATED_TPR);

        processMessages();

        expect(ConditionTypePriceFactory.buildPriceAfterAllFutureTprsAreDeactivated());

        assertActualIsExpected();
    }


}
