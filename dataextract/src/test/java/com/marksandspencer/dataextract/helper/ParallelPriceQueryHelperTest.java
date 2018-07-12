package com.marksandspencer.dataextract.helper;

import com.marksandspencer.dataextract.domain.PriceConstants;
import com.marksandspencer.dataextract.domain.PriceRequest;
import com.marksandspencer.dataextract.service.ParallelPriceQueryHelper;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.runners.MockitoJUnitRunner;

import static org.hamcrest.CoreMatchers.is;
import static org.hamcrest.MatcherAssert.assertThat;


@RunWith(MockitoJUnitRunner.class)
public class ParallelPriceQueryHelperTest {

    @InjectMocks
    ParallelPriceQueryHelper parallelPriceQueryHelper;

    PriceRequest priceRequest;

    private final String priceListId = "1000";

    private final String dbQueryForPriceListId = "{"
            + "'$unwind':'$priceHierarchies'}#"
            + "{'$match':{'priceHierarchies.nodeId':'" + priceListId + "'}}#"
            + "{'$unwind':'$priceHierarchies.priceByUnitOfPriceList'}#"
            + "{'$match':{'priceHierarchies.priceByUnitOfPriceList.active':true}}#"
            + "{'$addFields': {"
            + "'productId': '$_id',"
            + "'priceHierarchies.priceByCurrency': {"
            + "'$arrayElemAt': ["
            + "'$priceHierarchies.priceByUnitOfPriceList.priceByCurrency', 0"
            + "]"
            + "}}"
            + "}#"
            + "{'$addFields':{'priceHierarchies.priceByCurrency.priceInfoList': '$priceHierarchies.priceByCurrency.mergedPriceInfoList'}}#"
            + "{'$unwind':'$priceHierarchies.priceByCurrency.priceInfoList'}#"
            + "{'$addFields': {"
            + "'priceHierarchies.priceByCurrency.priceInfoList.validFrom': {"
            + "'$dateToString': {"
            + "'format': '%Y-%m-%d',"
            + "'date': '$priceHierarchies.priceByCurrency.priceInfoList.validFrom'"
            + "}}}}#"

            + "{'$addFields': {"
            + "'priceHierarchies.priceByCurrency.priceInfoList.validTo': {"
            + "'$dateToString': {"
            + "'format': '%Y-%m-%d',"
            + "'date': '$priceHierarchies.priceByCurrency.priceInfoList.validTo'"
            + "}}}}#"

            + "{'$project': {"
            + "'_id': 0,"
            + "'_class': 0,"
            + "'createdTimeStamp': 0,"
            + "'lastUpdated':0,"
            + "'priceHierarchies.lastUpdated': 0,"
            + "'priceHierarchies.priceByUnitOfPriceList': 0,"
            + "'priceHierarchies.priceByCurrency.vkp0PriceInfoList': 0,"
            + "'priceHierarchies.priceByCurrency.vka0PriceInfoList': 0,"
            + "'priceHierarchies.priceByCurrency.mergedPriceInfoList': 0,"
            + "'priceHierarchies.priceByCurrency.priceInfoList.lastUpdated': 0,"
            + "}}}";

    @Before
    public void setUp() {
        priceRequest = new PriceRequest();
    }

    @Test
    public void testGetDbQueryAndUpdateForGivenPriceListId() {
        givenPriceRequestWithPriceListIdOnly();

        whenInvokeGetQuery();

        thenAsserDbQueryIsAsExpected();
    }

    private void thenAsserDbQueryIsAsExpected() {
        assertThat(dbQueryForPriceListId , is(priceRequest.getDbQuery()));
    }

    private void whenInvokeGetQuery() {
        parallelPriceQueryHelper.getDbQueryAndUpdate(priceRequest);
    }

    private void givenPriceRequestWithPriceListIdOnly() {
        priceRequest.setPriceListId(priceListId);
        priceRequest.setQueryType(PriceConstants.PRICELISTID);
    }
}
