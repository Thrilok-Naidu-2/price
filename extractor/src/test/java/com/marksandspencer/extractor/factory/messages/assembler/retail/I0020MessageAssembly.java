package com.marksandspencer.extractor.factory.messages.assembler.retail;

import com.marksandspencer.extractor.configuration.Constant;
import com.marksandspencer.extractor.domain.kafka.I0020Message;
import com.marksandspencer.extractor.factory.PriceValues;
import com.marksandspencer.extractor.factory.messages.ConditionFactory;
import org.apache.commons.collections.ListUtils;

import java.util.Arrays;
import java.util.List;

public class I0020MessageAssembly {

	private static final String UNIT_TYPE_CODE_USED_FOR_KGM = "CW";

	private static final String UNIT_TYPE_CODE_USED_FOR_EA = "SL";

	private static final String MESSAGE_ID = "059e2cc936d011e78a8900001a7618f4";

	I0020MessageCreation i0020MessageCreation = new I0020MessageCreation();

	private I0020Message buildI0020Message(final List<I0020Message.AssortmentList> assortmentList) {
		final I0020Message.Payload payload = buildPayload(assortmentList);
		final I0020Message.Header header = buildHeader();

		final I0020Message i0020Message = new I0020Message();
		i0020Message.setHeader(header);
		i0020Message.setPayload(payload);
		return i0020Message;
	}

	public I0020Message assembleOrganisationData(final List<String> assortmentListChangeIndicator) {
		final List<I0020Message.Condition> conditionList = Arrays.asList(ConditionFactory.createConditionForFullPrice());
		final List<I0020Message.Uom> uomList = i0020MessageCreation.createUom(Constant.EA, conditionList);
		final List<I0020Message.AssortmentList> assortmentList = i0020MessageCreation.createAssortmentList(PriceValues.ARTICLE_NUMBER, PriceValues.SITE_REFERENCE_ORGANISATION, Constant.EA, UNIT_TYPE_CODE_USED_FOR_EA, uomList, assortmentListChangeIndicator.get(0));

		return buildI0020Message(assortmentList);
	}

	public I0020Message assembleOrganisationDataWithMultipleCurrencies(final List<String> assortmentListChangeIndicator) {
		final List<I0020Message.Condition> conditionList = Arrays.asList(ConditionFactory.createConditionForFullPriceWithMultipleCurrencies());
		final List<I0020Message.Uom> uomList = i0020MessageCreation.createUom(Constant.EA, conditionList);
		final List<I0020Message.AssortmentList> assortmentList = i0020MessageCreation.createAssortmentList(PriceValues.ARTICLE_NUMBER, PriceValues.SITE_REFERENCE_ORGANISATION, Constant.EA, UNIT_TYPE_CODE_USED_FOR_EA, uomList, assortmentListChangeIndicator.get(0));

		return buildI0020Message(assortmentList);
	}

	public I0020Message assembleDataWithFullPriceAndMarkdown(final List<String> assortmentListChangeIndicator) {
		final List<I0020Message.Condition> conditionList = Arrays.asList(ConditionFactory.createConditionForFullPrice(), ConditionFactory.createConditionForMarkdownPrice());
		final List<I0020Message.Uom> uomList = i0020MessageCreation.createUom(Constant.EA, conditionList);
		final List<I0020Message.AssortmentList> assortmentList = i0020MessageCreation.createAssortmentList(PriceValues.ARTICLE_NUMBER, PriceValues.SITE_REFERENCE_ORGANISATION, Constant.EA, UNIT_TYPE_CODE_USED_FOR_EA, uomList, assortmentListChangeIndicator.get(0));

		return buildI0020Message(assortmentList);
	}

	public I0020Message assemblePriceListData(final List<String> assortmentListChangeIndicator) {
		final List<I0020Message.Condition> conditionList = Arrays.asList(ConditionFactory.createConditionForFullPrice());

		final List<I0020Message.Uom> uomList = i0020MessageCreation.createUom(Constant.EA, conditionList);
		final List<I0020Message.AssortmentList> assortmentList = i0020MessageCreation.createAssortmentList(PriceValues.ARTICLE_NUMBER, PriceValues.SITE_REFERENCE_PRICE_LIST, Constant.EA, UNIT_TYPE_CODE_USED_FOR_EA, uomList, assortmentListChangeIndicator.get(0));

		return buildI0020Message(assortmentList);
	}

	public I0020Message assembleDataWithKgmPrices(final List<String> assortmentListChangeIndicator) {
		I0020Message.Condition condition = ConditionFactory.createConditionForFullPrice();
		final List<I0020Message.Condition> conditionList = Arrays.asList(condition);
		final List<I0020Message.Uom> uomList = i0020MessageCreation.createUom(Constant.KGM, conditionList);
		final List<I0020Message.AssortmentList> assortmentList = i0020MessageCreation.createAssortmentList(PriceValues.ARTICLE_NUMBER, PriceValues.SITE_REFERENCE_ORGANISATION, Constant.KGM, UNIT_TYPE_CODE_USED_FOR_KGM, uomList, assortmentListChangeIndicator.get(0));

		return buildI0020Message(assortmentList);
	}

	public I0020Message assembleDataWithEaPrices(final List<String> assortmentListChangeIndicator) {
		I0020Message.Condition condition = ConditionFactory.createConditionForFullPrice();
		final List<I0020Message.Condition> conditionList = Arrays.asList(condition);
		final List<I0020Message.Uom> uomList = i0020MessageCreation.createUom(Constant.EA, conditionList);
		final List<I0020Message.AssortmentList> assortmentList = i0020MessageCreation.createAssortmentList(PriceValues.ARTICLE_NUMBER, PriceValues.SITE_REFERENCE_ORGANISATION, Constant.EA, UNIT_TYPE_CODE_USED_FOR_EA, uomList, assortmentListChangeIndicator.get(0));

		return buildI0020Message(assortmentList);
	}

	public I0020Message assembleDataWithInactiveEaPrices(final List<String> assortmentListChangeIndicator) {
		I0020Message.Condition condition = ConditionFactory.createConditionForFullPrice();
		final List<I0020Message.Condition> conditionList = Arrays.asList(condition);
		final List<I0020Message.Uom> uomList = i0020MessageCreation.createUom(Constant.EA, conditionList);
		final List<I0020Message.AssortmentList> assortmentList = i0020MessageCreation.createAssortmentList(PriceValues.ARTICLE_NUMBER, PriceValues.SITE_REFERENCE_ORGANISATION, com.marksandspencer.extractor.configuration.Constant.KGM,
				UNIT_TYPE_CODE_USED_FOR_KGM, uomList, assortmentListChangeIndicator.get(0));

		return buildI0020Message(assortmentList);
	}

	public I0020Message assembleDataWithKgmPricesWithUnitTypeCode(final List<String> assortmentListChangeIndicator, final String unitTypeCode) {
		I0020Message.Condition condition = ConditionFactory.createConditionForFullPrice();
		final List<I0020Message.Condition> conditionList = Arrays.asList(condition);
		final List<I0020Message.Uom> uomList = i0020MessageCreation.createUom(Constant.KGM, conditionList);
		final List<I0020Message.AssortmentList> assortmentList = i0020MessageCreation.createAssortmentList(PriceValues.ARTICLE_NUMBER, PriceValues.SITE_REFERENCE_ORGANISATION, com.marksandspencer.extractor.configuration.Constant.EA,
				unitTypeCode, uomList, assortmentListChangeIndicator.get(0));

		return buildI0020Message(assortmentList);
	}

	public I0020Message assembleDataWithKgmAndEaPrices(final List<String> assortmentListChangeIndicator) {
		I0020Message.Condition condition = ConditionFactory.createConditionForFullPrice();
		final List<I0020Message.Condition> conditionList = Arrays.asList(condition);
		final List<I0020Message.Uom> kgmUomList = i0020MessageCreation.createUom(Constant.KGM, conditionList);
		final List<I0020Message.Uom> eaUomList = i0020MessageCreation.createUom(Constant.EA, conditionList);
		final List<I0020Message.Uom> uomList = ListUtils.union(kgmUomList, eaUomList);
		final List<I0020Message.AssortmentList> assortmentList = i0020MessageCreation.createAssortmentList(PriceValues.ARTICLE_NUMBER, PriceValues.SITE_REFERENCE_ORGANISATION, com.marksandspencer.extractor.configuration.Constant.EA,
				UNIT_TYPE_CODE_USED_FOR_KGM, uomList, assortmentListChangeIndicator.get(0));

		return buildI0020Message(assortmentList);
	}

	private I0020Message.Payload buildPayload(final List<I0020Message.AssortmentList> assortmentList) {
		final I0020Message.Payload payload = new I0020Message.Payload();
		payload.setAssortmentList(assortmentList);

		return payload;
	}

	private I0020Message.Header buildHeader() {
		final I0020Message.Header header = new I0020Message.Header();
		header.setCreatedAt(PriceValues.CREATED_TIMESTAMP);
		header.setMessageId(MESSAGE_ID);

		return header;
	}

}
