package com.marksandspencer.dataextract.helper;

import com.marksandspencer.dataextract.domain.PriceEnums;
import com.marksandspencer.dataextract.domain.PriceRequest;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class PriceTypeValidatorTest {

    private PriceTypeValidator priceTypeValidator = new PriceTypeValidator();

    private static final String NODE_ID_RETAIL = "05";

    private static final String NODE_ID_WHOLESALE = "88";

    private static final String NODE_ID_MIN_PRICE = "A9";

    @Test
    public void shouldValidateTrueForRetailNodeIdAtRetailLevel() {
        final PriceRequest priceRequest = buildPriceRequest(NODE_ID_RETAIL, PriceEnums.Group.RETAIL);
        assertTrue(priceTypeValidator.isValidPriceRequest(priceRequest));
    }

    @Test
    public void shouldValidateFalseForRetailNodeIdAtWholesaleLevel() {
        final PriceRequest priceRequest = buildPriceRequest(NODE_ID_RETAIL, PriceEnums.Group.WHOLESALE);
        assertFalse(priceTypeValidator.isValidPriceRequest(priceRequest));
    }

    @Test
    public void shouldValidateFalseForRetailNodeIdAtMinPriceLevel() {
        final PriceRequest priceRequest = buildPriceRequest(NODE_ID_RETAIL, PriceEnums.Group.MINIMUM_SELLING_PRICE);
        assertFalse(priceTypeValidator.isValidPriceRequest(priceRequest));
    }

    @Test
    public void shouldValidateTrueForWholesaleNodeIdAtWholesaleLevel() {
        final PriceRequest priceRequest = buildPriceRequest(NODE_ID_WHOLESALE, PriceEnums.Group.WHOLESALE);
        assertTrue(priceTypeValidator.isValidPriceRequest(priceRequest));
    }

    @Test
    public void shouldValidateFalseForWholesaleNodeIdAtRetailLevel() {
        final PriceRequest priceRequest = buildPriceRequest(NODE_ID_WHOLESALE, PriceEnums.Group.RETAIL);
        assertFalse(priceTypeValidator.isValidPriceRequest(priceRequest));
    }

    @Test
    public void shouldValidateFalseForWholesaleNodeIdAtMinPriceLevel() {
        final PriceRequest priceRequest = buildPriceRequest(NODE_ID_WHOLESALE, PriceEnums.Group.MINIMUM_SELLING_PRICE);
        assertFalse(priceTypeValidator.isValidPriceRequest(priceRequest));
    }

    @Test
    public void shouldValidateTrueForMinPriceNodeIdAtMinPriceLevel() {
        final PriceRequest priceRequest = buildPriceRequest(NODE_ID_MIN_PRICE, PriceEnums.Group.MINIMUM_SELLING_PRICE);
        assertTrue(priceTypeValidator.isValidPriceRequest(priceRequest));
    }

    @Test
    public void shouldValidateFalseForMinPriceNodeIdAtRetailLevel() {
        final PriceRequest priceRequest = buildPriceRequest(NODE_ID_MIN_PRICE, PriceEnums.Group.RETAIL);
        assertFalse(priceTypeValidator.isValidPriceRequest(priceRequest));
    }

    @Test
    public void shouldValidateFalseForMinPriceNodeIdAtWholesaleLevel() {
        final PriceRequest priceRequest = buildPriceRequest(NODE_ID_MIN_PRICE, PriceEnums.Group.WHOLESALE);
        assertFalse(priceTypeValidator.isValidPriceRequest(priceRequest));
    }

    @Test
    public void shouldThrowExceptionWhenValidatingInvalidGroup() {

        Assertions.assertThrows(RuntimeException.class, () -> {
            final PriceRequest priceRequest = buildPriceRequest(NODE_ID_RETAIL, null);
            priceTypeValidator.isValidPriceRequest(priceRequest);
        });

    }

    private PriceRequest buildPriceRequest(final String nodeId, final PriceEnums.Group group) {
        final PriceRequest priceRequest = new PriceRequest();
        priceRequest.setNodeId(nodeId);
        priceRequest.setGroup(group);

        return priceRequest;
    }


}
