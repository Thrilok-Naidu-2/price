package com.marksandspencer.extractor.factory.messages;

import com.marksandspencer.extractor.domain.kafka.I0020Message;
import com.marksandspencer.extractor.factory.PriceValues;

import java.util.Arrays;

public class ConditionFactory {

    private static final String CONDITION_TYPE_FULL_PRICE = "VKP0";

    public static I0020Message.Condition createConditionForFullPrice() {
        final I0020Message.Condition condition = new I0020Message.Condition();
        condition.setConditionType(CONDITION_TYPE_FULL_PRICE);
        condition.setValidFromDate(PriceValues.VALID_FROM_STRING);
        condition.setValidToDate(PriceValues.VALID_TO_STRING);

        final I0020Message.ConditionValue conditionValue = createConditionValueForFullPrice();
        condition.setConditionValues(Arrays.asList(conditionValue));

        return condition;
    }

    private static I0020Message.ConditionValue createConditionValueForFullPrice() {
        final I0020Message.ConditionValue conditionValue = new I0020Message.ConditionValue();
        conditionValue.setAmount(PriceValues.AMOUNT);
        conditionValue.setCurrencyKey(PriceValues.CURRENCY);
        conditionValue.setQuantity(PriceValues.QUANTITY);

        return conditionValue;
    }

}
