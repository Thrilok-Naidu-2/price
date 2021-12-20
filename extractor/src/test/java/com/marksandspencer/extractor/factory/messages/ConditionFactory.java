package com.marksandspencer.extractor.factory.messages;

import com.marksandspencer.extractor.domain.kafka.I0020Message;
import com.marksandspencer.extractor.factory.PriceValues;

import java.util.Arrays;

public class ConditionFactory {

    private static final String CONDITION_TYPE_FULL_PRICE = "VKP0";

    private static final String CONDITION_TYPE_MARKDOWN_PRICE = "VKA0";

    public static I0020Message.Condition createConditionForFullPrice(final String validFrom, final String validTo) {
        final I0020Message.Condition condition = getConditionForFullPrice(validFrom, validTo);

        final I0020Message.ConditionValue conditionValue = createConditionValueForFullPrice(PriceValues.CURRENCY);
        condition.setConditionValues(Arrays.asList(conditionValue));

        return condition;
    }

    public static I0020Message.Condition createConditionForDeactivationInd(final String validFrom, final String validTo) {
        final I0020Message.Condition condition = getConditionForDeactivatedInd(validFrom, validTo);

        final I0020Message.ConditionValue conditionValue = createConditionValueForMarkdownPrice(PriceValues.CURRENCY);
        condition.setConditionValues(Arrays.asList(conditionValue));

        return condition;
    }

    public static I0020Message.Condition createConditionForFullPriceWithMultipleCurrencies(final String validFrom, final String validTo) {
        final I0020Message.Condition condition = getConditionForFullPrice(validFrom, validTo);

        final I0020Message.ConditionValue conditionValueGbp = createConditionValueForFullPrice(PriceValues.CURRENCY);
        final I0020Message.ConditionValue conditionValueEur = createConditionValueForMulticurrencyPrice(PriceValues.CURRENCY_EUR);
        condition.setConditionValues(Arrays.asList(conditionValueGbp, conditionValueEur));

        return condition;
    }

    public static I0020Message.Condition createConditionForMarkdownPrice(final String validFrom, final String validTo) {
        final I0020Message.Condition condition = getConditionForMarkdownPrice(validFrom, validTo);

        final I0020Message.ConditionValue conditionValue = createConditionValueForMarkdownPrice(PriceValues.CURRENCY);
        condition.setConditionValues(Arrays.asList(conditionValue));

        return condition;
    }

    private static I0020Message.Condition getConditionForFullPrice(final String validFrom, final String validTo) {
        final I0020Message.Condition condition = new I0020Message.Condition();
        condition.setConditionType(CONDITION_TYPE_FULL_PRICE);
        condition.setValidFromDate(validFrom);
        condition.setValidToDate(validTo);

        return condition;
    }

    private static I0020Message.Condition getConditionForMarkdownPrice(final String validFrom, final String validTo) {
        final I0020Message.Condition condition = new I0020Message.Condition();
        condition.setConditionType(CONDITION_TYPE_MARKDOWN_PRICE);
        condition.setValidFromDate(validFrom);
        condition.setValidToDate(validTo);
        condition.setPromotion(PriceValues.PROMOTION);
        return condition;
    }

    private static I0020Message.Condition getConditionForDeactivatedInd(final String validFrom, final String validTo) {
        final I0020Message.Condition condition = new I0020Message.Condition();
        condition.setConditionType(CONDITION_TYPE_MARKDOWN_PRICE);
        condition.setValidFromDate(validFrom);
        condition.setValidToDate(validTo);
        condition.setPromotion(PriceValues.PROMOTION);
        condition.setPromotionDeactivationIndicator(PriceValues.PROMOTION_DEACTIVATION_IND);
        return condition;
    }

    private static I0020Message.ConditionValue createConditionValueForFullPrice(final String currency) {
        final I0020Message.ConditionValue conditionValue = new I0020Message.ConditionValue();
        conditionValue.setAmount(PriceValues.AMOUNT);
        conditionValue.setCurrencyKey(currency);
        conditionValue.setQuantity(PriceValues.QUANTITY);

        return conditionValue;
    }

    private static I0020Message.ConditionValue createConditionValueForMarkdownPrice(final String currency) {
        final I0020Message.ConditionValue conditionValue = new I0020Message.ConditionValue();
        conditionValue.setAmount(PriceValues.AMOUNT_TPR);
        conditionValue.setCurrencyKey(currency);
        conditionValue.setQuantity(PriceValues.QUANTITY);

        return conditionValue;
    }

    private static I0020Message.ConditionValue createConditionValueForMulticurrencyPrice(final String currency) {
        final I0020Message.ConditionValue conditionValue = new I0020Message.ConditionValue();
        conditionValue.setAmount(PriceValues.AMOUNT_MULTICURRENCY);
        conditionValue.setCurrencyKey(currency);
        conditionValue.setQuantity(PriceValues.QUANTITY);

        return conditionValue;
    }

}
