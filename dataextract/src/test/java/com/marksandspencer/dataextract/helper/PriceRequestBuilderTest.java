package com.marksandspencer.dataextract.helper;

import com.marksandspencer.dataextract.domain.PriceConstants;
import com.marksandspencer.dataextract.domain.PriceEnums;
import com.marksandspencer.dataextract.domain.PriceRequest;
import com.marksandspencer.dataextract.service.ParallelPriceQueryHelper;
import com.marksandspencer.dataextract.service.PriceProcessorHelper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.hamcrest.CoreMatchers.is;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("Price Request Builder Test")
public class PriceRequestBuilderTest {

    @InjectMocks
    private PriceRequestBuilder priceRequestBuilder;

    @Mock
    private ParallelPriceQueryHelper parallelPriceQueryHelper;

    @Mock
    private PriceProcessorHelper priceProcessorHelper;

    private PriceRequest priceRequest;

    private String nodeId = "1000";

    private String nodeIds = "'1000','21'";

    private String retailUrl = "/api/v1/price/retail";

    private String costPriceUrl = "/api/v1/price/costPrice";

    @BeforeEach
    public void setup() {
        priceRequest = new PriceRequest();
    }

    @Test
    @DisplayName("Test Price Request For Retail")
    public void testPriceRequestForRetail() {
        when(parallelPriceQueryHelper.getQueryForPriceListId(nodeId, PriceEnums.PriceType.MERGED_PRICE)).thenReturn("test");
        PriceRequest actualPriceRequest = priceRequestBuilder.group(PriceEnums.Group.RETAIL).nodeId(nodeId).queryType(PriceConstants.NODEID).url(retailUrl).isStorePrice(false).build();
        PriceRequest expectedPriceRequest = createPriceRequest(false, PriceEnums.Group.RETAIL, "true", nodeId, retailUrl, PriceConstants.NODEID);
        assertPriceRequestIsAsExpected(expectedPriceRequest, actualPriceRequest);
    }

    @Test
    @DisplayName("Test Price Request For Retail Including Store Price")
    public void testPriceRequestForRetailIncludingStorePrice() {
        when(priceProcessorHelper.getStoresForPriceListAndPriceList(nodeId)).thenReturn(nodeIds);
        when(parallelPriceQueryHelper.getQueryForPriceListIdAndStoreIds(nodeIds, PriceEnums.PriceType.MERGED_PRICE)).thenReturn("test");
        PriceRequest actualPriceRequest = priceRequestBuilder.group(PriceEnums.Group.RETAIL).nodeId(nodeId).queryType(PriceConstants.NODEID).url("/api/v1/price/retail").isStorePrice(true).build();
        PriceRequest expectedPriceRequest = createPriceRequest(true, PriceEnums.Group.RETAIL, "true", nodeId, "/api/v1/price/retail", PriceConstants.NODEID);
        assertPriceRequestIsAsExpected(expectedPriceRequest, actualPriceRequest);
    }

    @Test
    @DisplayName("Test Price Request For Cost Price")
    public void testPriceRequestForCostPrice() {
        when(parallelPriceQueryHelper.getQueryForCostPrice()).thenReturn("test");
        PriceRequest actualPriceRequest = priceRequestBuilder.group(PriceEnums.Group.COSTPRICE).queryType(PriceConstants.COSTPRICE).url(costPriceUrl).isStorePrice(false).build();
        PriceRequest expectedPriceRequest = createPriceRequest(false, PriceEnums.Group.COSTPRICE, "false", null, costPriceUrl, PriceConstants.COSTPRICE);
        assertPriceRequestIsAsExpected(expectedPriceRequest, actualPriceRequest);
    }

    private void assertPriceRequestIsAsExpected(final PriceRequest expectedPriceRequest, final PriceRequest actualPriceRequest) {
        assertThat(actualPriceRequest.getGroup(), is(expectedPriceRequest.getGroup()));
        assertThat(actualPriceRequest.getUrl(), is(expectedPriceRequest.getUrl()));
        assertThat(actualPriceRequest.getNodeId(), is(expectedPriceRequest.getNodeId()));
        assertThat(actualPriceRequest.getAllowDiskUse(), is(expectedPriceRequest.getAllowDiskUse()));
        assertThat(actualPriceRequest.getDbQuery(), is(expectedPriceRequest.getDbQuery()));
        assertThat(actualPriceRequest.getQueryType(), is(expectedPriceRequest.getQueryType()));
        assertThat(actualPriceRequest.isStorePrice(), is(expectedPriceRequest.isStorePrice()));
    }

    private PriceRequest createPriceRequest(boolean isStorePrice, PriceEnums.Group group, String allowDiskUse, String nodeId, String url, String queryType) {
        PriceRequest priceRequest = new PriceRequest();
        priceRequest.setAllowDiskUse(allowDiskUse);
        priceRequest.setDbQuery("test");
        priceRequest.setStorePrice(isStorePrice);
        priceRequest.setQueryType(queryType);
        priceRequest.setUrl(url);
        priceRequest.setGroup(group);
        priceRequest.setNodeId(nodeId);
        return priceRequest;
    }
}
