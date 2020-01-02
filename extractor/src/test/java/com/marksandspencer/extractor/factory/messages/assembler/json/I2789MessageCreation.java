package com.marksandspencer.extractor.factory.messages.assembler.json;

import com.marksandspencer.extractor.domain.kafka.Payload;
import com.marksandspencer.extractor.domain.persistence.PriceEnums;
import com.marksandspencer.extractor.factory.PriceValues;

import java.util.ArrayList;
import java.util.List;


public class I2789MessageCreation {



	public List<Payload.PriceByCurrency> createPriceByCurrency(String currency, PriceEnums.ConditionType conditionType, String validFrom, String validTo, PriceEnums.UnitOfPrice unitOfPrice, String amount ) {
		List<Payload.PriceByCurrency> priceByCurrencies = new ArrayList<>();

		Payload.PriceByCurrency priceByCurrency = createIndividualPriceByCurrency(currency, conditionType, validFrom, validTo, unitOfPrice, amount, priceByCurrencies);
		priceByCurrencies.add(priceByCurrency);
		return priceByCurrencies;
	}

	public List<Payload.PriceByCurrency> createPriceByCurrencyForCatchweight(String currency, PriceEnums.ConditionType conditionType, String validFrom, String validTo, PriceEnums.UnitOfPrice unitOfPrice, String amount ) {
		List<Payload.PriceByCurrency> priceByCurrencies = new ArrayList<>();

		Payload.PriceByCurrency priceByCurrency = createIndividualPriceByCurrencyForCatchweight(currency, conditionType, validFrom, validTo, unitOfPrice, amount, priceByCurrencies);
		priceByCurrencies.add(priceByCurrency);
		return priceByCurrencies;
	}

	public List<Payload.PriceByCurrency> createPriceByCurrencyForCatchweightForNonKgmBaseUom(String currency, PriceEnums.ConditionType conditionType, String validFrom, String validTo, PriceEnums.UnitOfPrice unitOfPrice, String amount ) {
		List<Payload.PriceByCurrency> priceByCurrencies = new ArrayList<>();

		Payload.PriceByCurrency priceByCurrency = createIndividualPriceByCurrency(currency, conditionType, validFrom, validTo, unitOfPrice, amount, priceByCurrencies);
		priceByCurrencies.add(priceByCurrency);
		return priceByCurrencies;
	}

	public List<Payload.PriceByCurrency> createPriceByCurrencyWithMultipleUoms(String currency, PriceEnums.ConditionType conditionType, String validFrom, String validTo, String amount ) {
		List<Payload.PriceByCurrency> priceByCurrencies = new ArrayList<>();

		Payload.PriceByCurrency priceByCurrencyWithKgm = createIndividualPriceByCurrency(currency, conditionType, validFrom, validTo, PriceEnums.UnitOfPrice.KGM, amount, priceByCurrencies);
		priceByCurrencies.add(priceByCurrencyWithKgm);

		Payload.PriceByCurrency priceByCurrencyWithEa = createIndividualPriceByCurrency(currency, conditionType, validFrom, validTo, PriceEnums.UnitOfPrice.EA, amount, priceByCurrencies);
		priceByCurrencies.add(priceByCurrencyWithEa);

		return priceByCurrencies;
	}

	public List<Payload.PriceByCurrency> createPriceByCurrencyWithMultipleUomsForCatchweight(String currency, PriceEnums.ConditionType conditionType, String validFrom, String validTo, String amount ) {
		List<Payload.PriceByCurrency> priceByCurrencies = new ArrayList<>();

		Payload.PriceByCurrency priceByCurrencyWithKgm = createIndividualPriceByCurrencyForCatchweight(currency, conditionType, validFrom, validTo, PriceEnums.UnitOfPrice.KGM, amount, priceByCurrencies);
		priceByCurrencies.add(priceByCurrencyWithKgm);

		Payload.PriceByCurrency priceByCurrencyWithEa = createIndividualPriceByCurrency(currency, conditionType, validFrom, validTo, PriceEnums.UnitOfPrice.EA, amount, priceByCurrencies);
		priceByCurrencies.add(priceByCurrencyWithEa);

		return priceByCurrencies;
	}

	private Payload.PriceByCurrency createIndividualPriceByCurrency(final String currency, final PriceEnums.ConditionType conditionType, final String validFrom, final String validTo, final PriceEnums.UnitOfPrice unitOfPrice, final String amount, final List<Payload.PriceByCurrency> priceByCurrencies) {
		Payload.PriceByCurrency priceByCurrency = new Payload.PriceByCurrency();
		priceByCurrency.setCurrency(currency);
		Payload.PriceInfo priceInfo = createPriceInfo(conditionType, validFrom, validTo, unitOfPrice, amount);
		priceByCurrency.setPriceInfo(priceInfo);
return priceByCurrency;
	}

	private Payload.PriceByCurrency createIndividualPriceByCurrencyForCatchweight(final String currency, final PriceEnums.ConditionType conditionType, final String validFrom, final String validTo, final PriceEnums.UnitOfPrice unitOfPrice, final String amount, final List<Payload.PriceByCurrency> priceByCurrencies) {
		Payload.PriceByCurrency priceByCurrency = new Payload.PriceByCurrency();
		priceByCurrency.setCurrency(currency);
		Payload.PriceInfo priceInfo = createPriceInfoForCatchweight(conditionType, validFrom, validTo, unitOfPrice, amount);
		priceByCurrency.setPriceInfo(priceInfo);
		return priceByCurrency;
	}

	public Payload.PriceInfo createPriceInfo(PriceEnums.ConditionType conditionType, String validFrom, String validTo, PriceEnums.UnitOfPrice unitOfPrice, String amount) {
		Payload.PriceInfo priceInfo = new Payload.PriceInfo();
		priceInfo.setAmount(amount);
		priceInfo.setConditionType(conditionType);
		priceInfo.setValidFrom(validFrom);
		priceInfo.setValidTo(validTo);
		priceInfo.setUnitOfPrice(unitOfPrice);
		priceInfo.setUnitQty(PriceValues.QUANTITY);
		return priceInfo;
	}

	public Payload.PriceInfo createPriceInfoForCatchweight(PriceEnums.ConditionType conditionType, String validFrom, String validTo, PriceEnums.UnitOfPrice unitOfPrice, String amount) {
		Payload.PriceInfo priceInfo = new Payload.PriceInfo();
		priceInfo.setAmount(amount);
		priceInfo.setConditionType(conditionType);
		priceInfo.setValidFrom(validFrom);
		priceInfo.setValidTo(validTo);
		priceInfo.setUnitOfPrice(unitOfPrice);
		priceInfo.setUnitQty(PriceValues.QUANTITY);
		priceInfo.setAverageAmount(PriceValues.AVERAGE_AMOUNT);
		return priceInfo;
	}

}
