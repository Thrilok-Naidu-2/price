package com.marksandspencer.dataextract.helper;

import com.marksandspencer.dataextract.domain.PriceEnums;
import com.marksandspencer.dataextract.domain.PriceRequest;
import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.List;

@Component
public class PriceTypeValidator {

    private List<String> wholesaleNodeIds = Arrays.asList("88");

    private List<String> minimumSellingPriceNodeIds = Arrays.asList("01", "02");

    public boolean isValidPriceRequest(final PriceRequest priceRequest) {
        final PriceEnums.Group group = priceRequest.getGroup();
        final String nodeId = priceRequest.getPriceListId();
        switch (group) {
            case RETAIL:
                return isValidRetailNodeId(nodeId);
            case WHOLESALE:
                return isValidWholesaleNodeId(nodeId);
            case MINIMUM_SELLING_PRICE:
                return isValidMinimumSellingPriceNodeId(nodeId);
            default:
                throw new RuntimeException(group + " is not a valid price group");
        }
    }

    private boolean isValidRetailNodeId(final String nodeId) {
        return (isValidPriceListNodeId(nodeId) || isValidOrganisationNodeId(nodeId)) && !isValidWholesaleNodeId(nodeId) && !isValidMinimumSellingPriceNodeId(nodeId);
    }

    private boolean isValidPriceListNodeId(final String nodeId) {
        return nodeId != null && nodeId.length() == 2;
    }

    private boolean isValidOrganisationNodeId(final String nodeId) {
        return nodeId != null && nodeId.length() == 4;
    }

    private boolean isValidWholesaleNodeId(final String nodeId) {
        return wholesaleNodeIds.contains(nodeId);
    }

    private boolean isValidMinimumSellingPriceNodeId(final String nodeId) {
        return minimumSellingPriceNodeIds.contains(nodeId);
    }

}
