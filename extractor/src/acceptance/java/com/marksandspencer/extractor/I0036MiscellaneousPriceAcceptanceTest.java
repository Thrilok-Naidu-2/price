package com.marksandspencer.extractor;

import com.marksandspencer.extractor.factory.PriceValues;
import com.marksandspencer.extractor.factory.price.PriceListPriceFactory;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.test.context.TestPropertySource;

@TestPropertySource(properties = { "kafka.listeningInterface=i0036" })
@DisplayName("I 0036 Miscellaneous Price Acceptance Test")
public class I0036MiscellaneousPriceAcceptanceTest extends AbstractPriceAcceptanceTest {

    private static final String FILENAME_PRICES_PRICELIST_WHOLESALE = "sample-price-pricelist-wholesale.xml";

    private static final String FILENAME_PRICE_MULTIPLE_ARTICLES = "sample-price-with-multiple-articles.xml";

    private static final String FILENAME_LATEST_PRICE_MULTIPLE_ARTICLES = "sample-latest-price-with-multiple-articles.xml";

    private static final String FILENAME_PRICE_DIFFERENT_NODE = "sample-price-different-node.xml";

    private static final String FILENAME_LATEST_PRICE_DIFFERENT_NODE = "sample-latest-price-different-node.xml";

    private static final String FILENAME_PRICE_WITH_VKA0 = "sample-price-with-vka0.xml";

    private static final String FILENAME_PRICE_WITH_SAME_PRICES_AS_EXISTING = "sample-price-pricelist-prices-same-as-existing.xml";

    @Test
    @DisplayName("Should Save Wholesale Price")
    public void shouldSaveWholesalePrice() throws Exception {
        addMessageFromFile(i0036Topics.get(0), FILENAME_PRICES_PRICELIST_WHOLESALE);
        processMessages();
        expect(PriceListPriceFactory.buildWholesalePrice());
        assertActualIsExpected();
    }

    @Test
    @DisplayName("Should Not Update Reconciliation Data For Articles Not In New Message")
    public void shouldNotUpdateReconciliationDataForArticlesNotInNewMessage() throws Exception {
        addMessageFromFile(i0036Topics.get(0), FILENAME_PRICE_MULTIPLE_ARTICLES);
        addMessageFromFile(i0036Topics.get(0), FILENAME_PRICES_PRICELIST_WHOLESALE);
        processMessages();
        expect(PriceListPriceFactory.buildWholesalePrice());
        assertActualIsExpected();
        expect(PriceListPriceFactory.buildWholesalePriceWithMultipleArticles());
        assertActualIsExpected(PriceValues.ARTICLE_NUMBER_WHOLESALE);
    }

    @Test
    @DisplayName("Should Update Reconciliation Data For Articles Only In New Message")
    public void shouldUpdateReconciliationDataForArticlesOnlyInNewMessage() throws Exception {
        addMessageFromFile(i0036Topics.get(0), FILENAME_PRICES_PRICELIST_WHOLESALE);
        addMessageFromFile(i0036Topics.get(0), FILENAME_LATEST_PRICE_MULTIPLE_ARTICLES);
        processMessages();
        expect(PriceListPriceFactory.buildLatestWholesalePrice());
        assertActualIsExpected();
        expect(PriceListPriceFactory.buildLatestWholesalePriceWithMultipleArticles());
        assertActualIsExpected(PriceValues.ARTICLE_NUMBER_WHOLESALE);
    }

    @Test
    @DisplayName("Should Not Update Reconciliation Data For Nodes Not In New Message")
    public void shouldNotUpdateReconciliationDataForNodesNotInNewMessage() throws Exception {
        addMessageFromFile(i0036Topics.get(0), FILENAME_PRICE_DIFFERENT_NODE);
        addMessageFromFile(i0036Topics.get(0), FILENAME_PRICES_PRICELIST_WHOLESALE);
        processMessages();
        expect(PriceListPriceFactory.buildWholesalePriceWithMultipleNodes());
        assertActualIsExpected();
    }

    @Test
    @DisplayName("Should Update Reconciliation Data For Nodes Only In New Message")
    public void shouldUpdateReconciliationDataForNodesOnlyInNewMessage() throws Exception {
        addMessageFromFile(i0036Topics.get(0), FILENAME_PRICES_PRICELIST_WHOLESALE);
        addMessageFromFile(i0036Topics.get(0), FILENAME_LATEST_PRICE_DIFFERENT_NODE);
        processMessages();
        expect(PriceListPriceFactory.buildLatestWholesalePriceWithMultipleNodes());
        assertActualIsExpected();
    }

    @Test
    @DisplayName("Should Not Update Reconciliation Data When No Vka 0 In New Message")
    public void shouldNotUpdateReconciliationDataWhenNoVka0InNewMessage() throws Exception {
        addMessageFromFile(i0036Topics.get(0), FILENAME_PRICE_WITH_VKA0);
        addMessageFromFile(i0036Topics.get(0), FILENAME_PRICES_PRICELIST_WHOLESALE);
        processMessages();
        expect(PriceListPriceFactory.buildWholesalePriceWithVka0());
        assertActualIsExpected();
    }

    @Test
    @DisplayName("Should Update Reconciliation Data When Same Prices In New Message")
    public void shouldUpdateReconciliationDataWhenSamePricesInNewMessage() throws Exception {
        addMessageFromFile(i0036Topics.get(0), FILENAME_PRICES_PRICELIST_WHOLESALE);
        addMessageFromFile(i0036Topics.get(0), FILENAME_PRICE_WITH_SAME_PRICES_AS_EXISTING);
        processMessages();
        expect(PriceListPriceFactory.buildPriceSameAsExisting());
        assertActualIsExpected();
    }
}
