package com.marksandspencer.dataextract.helper;

import com.marksandspencer.dataextract.domain.PriceEnums;
import com.marksandspencer.dataextract.domain.PriceRequest;
import com.marksandspencer.dataextract.exception.PriceRuntimeException;
import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.List;

@Component
public class PriceTypeValidator {

    private List<String> wholesaleNodeIds = Arrays.asList("31", "32", "33", "34", "35", "36", "37", "38", "39", "41", "42", "43", "44", "45", "46", "47", "48", "50", "51", "52", "54", "55",
            "57", "58", "59", "60", "61", "62", "76", "77", "78", "79", "81", "82", "83", "84", "85", "86", "87", "88", "89", "90", "91", "92", "93", "96", "97", "98", "A2", "A4", "A6", "A7", "A8", "B4", "B6", "B7", "B9", "C1",
            "C2", "C3", "C4", "C5", "C7", "C8", "D1", "D3", "D5", "D7", "D9", "E4", "E8");

    private List<String> minimumSellingPriceNodeIds = Arrays.asList("A9", "B1", "B8");

    public boolean isValidPriceRequest(final PriceRequest priceRequest) {
        final PriceEnums.Group group = priceRequest.getGroup();
        final String nodeId = priceRequest.getNodeId();
        switch (group) {
            case RETAIL:
                return isValidRetailNodeId(nodeId);
            case WHOLESALE:
                return isValidWholesaleNodeId(nodeId);
            case MINIMUM_SELLING_PRICE:
                return isValidMinimumSellingPriceNodeId(nodeId);
            default:
                throw new PriceRuntimeException(group + " is not a valid price group");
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
