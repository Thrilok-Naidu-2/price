package com.marksandspencer.extractor.factory.messages;

import com.marksandspencer.extractor.domain.kafka.I0020Message;
import com.marksandspencer.extractor.factory.PriceValues;

import java.util.Arrays;

public class ConditionFactory {

    private static final String CONDITION_TYPE_FULL_PRICE = "VKP0";

    private static final String CONDITION_TYPE_MARKDOWN_PRICE = "VKA0";

    public static I0020Message.Condition createConditionForFullPrice() {
        final I0020Message.Condition condition = getConditionForFullPrice();

        final I0020Message.ConditionValue conditionValue = createConditionValueForFullPrice(PriceValues.CURRENCY);
        condition.setConditionValues(Arrays.asList(conditionValue));

        return condition;
    }

    public static I0020Message.Condition createConditionForFullPriceWithMultipleCurrencies() {
        final I0020Message.Condition condition = getConditionForFullPrice();

        final I0020Message.ConditionValue conditionValueGbp = createConditionValueForFullPrice(PriceValues.CURRENCY);
        final I0020Message.ConditionValue conditionValueEur = createConditionValueForMarkdownPrice("EUR");
        condition.setConditionValues(Arrays.asList(conditionValueGbp, conditionValueEur));

        return condition;
    }

    public static I0020Message.Condition createConditionForMarkdownPrice() {
        final I0020Message.Condition condition = getConditionForMarkdownPrice();

        final I0020Message.ConditionValue conditionValue = createConditionValueForMarkdownPrice(PriceValues.CURRENCY);
        condition.setConditionValues(Arrays.asList(conditionValue));

        return condition;
    }

    private static I0020Message.Condition getConditionForFullPrice() {
        final I0020Message.Condition condition = new I0020Message.Condition();
        condition.setConditionType(CONDITION_TYPE_FULL_PRICE);
        condition.setValidFromDate(PriceValues.START_OF_2018_STRING);
        condition.setValidToDate(PriceValues.VALID_TO_STRING);

        return condition;
    }

    private static I0020Message.Condition getConditionForMarkdownPrice() {
        final I0020Message.Condition condition = new I0020Message.Condition();
        condition.setConditionType(CONDITION_TYPE_MARKDOWN_PRICE);
        condition.setValidFromDate(PriceValues.START_OF_2018_STRING);
        condition.setValidToDate(PriceValues.VALID_TO_STRING);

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
        conditionValue.setAmount(PriceValues.AMOUNT_MARKDOWN);
        conditionValue.setCurrencyKey(currency);
        conditionValue.setQuantity(PriceValues.QUANTITY);

        return conditionValue;
    }

}
