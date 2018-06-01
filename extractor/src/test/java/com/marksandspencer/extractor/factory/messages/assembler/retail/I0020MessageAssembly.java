package com.marksandspencer.extractor.factory.messages.assembler.retail;

import com.marksandspencer.extractor.domain.kafka.I0020Message;
import com.marksandspencer.extractor.domain.persistence.PriceEnums;
import com.marksandspencer.extractor.factory.PriceValues;
import com.marksandspencer.extractor.factory.messages.ConditionFactory;
import org.apache.commons.collections.ListUtils;

import java.util.Arrays;
import java.util.List;

public class I0020MessageAssembly {

	private static final PriceEnums.UnitTypeCode UNIT_TYPE_CODE_USED_FOR_KGM = PriceEnums.UnitTypeCode.CW;

	private static final PriceEnums.UnitTypeCode UNIT_TYPE_CODE_USED_FOR_EA = PriceEnums.UnitTypeCode.SL;

	private static final String MESSAGE_ID = "059e2cc936d011e78a8900001a7618f4";

	I0020MessageCreation i0020MessageCreation = new I0020MessageCreation();

	private I0020Message buildI0020Message(final String priceList, final List<I0020Message.AssortmentList> assortmentList) {
		final I0020Message.Payload payload = buildPayload(assortmentList);
		final I0020Message.Header header = buildHeader(priceList);

		final I0020Message i0020Message = new I0020Message();
		i0020Message.setHeader(header);
		i0020Message.setPayload(payload);
		return i0020Message;
	}

	public I0020Message assembleOrganisationData(final List<PriceEnums.AssortmentListIndicator> assortmentListChangeIndicator) {
		final List<I0020Message.Condition> conditionList = Arrays.asList(ConditionFactory.createConditionForFullPrice(PriceValues.START_OF_2018_STRING, PriceValues.END_OF_TIME_STRING));
		final List<I0020Message.Uom> uomList = i0020MessageCreation.createUom(PriceEnums.UnitOfPrice.EA, conditionList);
		final List<I0020Message.AssortmentList> assortmentList = i0020MessageCreation.createAssortmentList(PriceValues.ARTICLE_NUMBER, PriceValues.SITE_REFERENCE_ORGANISATION, PriceEnums.UnitOfPrice.EA, UNIT_TYPE_CODE_USED_FOR_EA, uomList, assortmentListChangeIndicator.get(0));

		return buildI0020Message(PriceValues.SITE_REFERENCE_ORGANISATION, assortmentList);
	}

	public I0020Message assembleOrganisationDataWithMultipleCurrencies(final List<PriceEnums.AssortmentListIndicator> assortmentListChangeIndicator) {
		final List<I0020Message.Condition> conditionList = Arrays.asList(ConditionFactory.createConditionForFullPriceWithMultipleCurrencies(PriceValues.START_OF_2018_STRING, PriceValues.END_OF_TIME_STRING));
		final List<I0020Message.Uom> uomList = i0020MessageCreation.createUom(PriceEnums.UnitOfPrice.EA, conditionList);
		final List<I0020Message.AssortmentList> assortmentList = i0020MessageCreation.createAssortmentList(PriceValues.ARTICLE_NUMBER, PriceValues.SITE_REFERENCE_ORGANISATION, PriceEnums.UnitOfPrice.EA, UNIT_TYPE_CODE_USED_FOR_EA, uomList, assortmentListChangeIndicator.get(0));

		return buildI0020Message(PriceValues.SITE_REFERENCE_ORGANISATION, assortmentList);
	}

	public I0020Message assembleDataWithFullPriceAndMarkdown(final List<PriceEnums.AssortmentListIndicator> assortmentListChangeIndicator) {
		final I0020Message.Condition markdownCondition = ConditionFactory.createConditionForMarkdownPrice(PriceValues.START_OF_2018_STRING, PriceValues.END_OF_2018_STRING);
		final I0020Message.Condition fullPriceCondition = ConditionFactory.createConditionForFullPrice(PriceValues.START_OF_2019_STRING, PriceValues.END_OF_TIME_STRING);
		final List<I0020Message.Condition> conditionList = Arrays.asList(markdownCondition, fullPriceCondition);
		final List<I0020Message.Uom> uomList = i0020MessageCreation.createUom(PriceEnums.UnitOfPrice.EA, conditionList);
		final List<I0020Message.AssortmentList> assortmentList = i0020MessageCreation.createAssortmentList(PriceValues.ARTICLE_NUMBER, PriceValues.SITE_REFERENCE_PRICE_LIST, PriceEnums.UnitOfPrice.EA, UNIT_TYPE_CODE_USED_FOR_EA, uomList, assortmentListChangeIndicator.get(0));

		return buildI0020Message(PriceValues.SITE_REFERENCE_PRICE_LIST, assortmentList);
	}

	public I0020Message assemblePriceListData(final List<PriceEnums.AssortmentListIndicator> assortmentListChangeIndicator) {
		final List<I0020Message.Condition> conditionList = Arrays.asList(ConditionFactory.createConditionForFullPrice(PriceValues.START_OF_2018_STRING, PriceValues.END_OF_TIME_STRING));

		final List<I0020Message.Uom> uomList = i0020MessageCreation.createUom(PriceEnums.UnitOfPrice.EA, conditionList);
		final List<I0020Message.AssortmentList> assortmentList = i0020MessageCreation.createAssortmentList(PriceValues.ARTICLE_NUMBER, PriceValues.SITE_REFERENCE_PRICE_LIST, PriceEnums.UnitOfPrice.EA, UNIT_TYPE_CODE_USED_FOR_EA, uomList, assortmentListChangeIndicator.get(0));

		return buildI0020Message(PriceValues.SITE_REFERENCE_PRICE_LIST, assortmentList);
	}

	public I0020Message assembleDataWithKgmPrices(final List<PriceEnums.AssortmentListIndicator> assortmentListChangeIndicator) {
		I0020Message.Condition condition = ConditionFactory.createConditionForFullPrice(PriceValues.START_OF_2018_STRING, PriceValues.END_OF_TIME_STRING);
		final List<I0020Message.Condition> conditionList = Arrays.asList(condition);
		final List<I0020Message.Uom> uomList = i0020MessageCreation.createUom(PriceEnums.UnitOfPrice.KGM, conditionList);
		final List<I0020Message.AssortmentList> assortmentList = i0020MessageCreation.createAssortmentList(PriceValues.ARTICLE_NUMBER, PriceValues.SITE_REFERENCE_ORGANISATION, PriceEnums.UnitOfPrice.KGM, UNIT_TYPE_CODE_USED_FOR_KGM, uomList, assortmentListChangeIndicator.get(0));

		return buildI0020Message(PriceValues.SITE_REFERENCE_ORGANISATION, assortmentList);
	}

	public I0020Message assembleDataWithEaPrices(final List<PriceEnums.AssortmentListIndicator> assortmentListChangeIndicator) {
		I0020Message.Condition condition = ConditionFactory.createConditionForFullPrice(PriceValues.START_OF_2018_STRING, PriceValues.END_OF_TIME_STRING);
		final List<I0020Message.Condition> conditionList = Arrays.asList(condition);
		final List<I0020Message.Uom> uomList = i0020MessageCreation.createUom(PriceEnums.UnitOfPrice.EA, conditionList);
		final List<I0020Message.AssortmentList> assortmentList = i0020MessageCreation.createAssortmentList(PriceValues.ARTICLE_NUMBER, PriceValues.SITE_REFERENCE_ORGANISATION, PriceEnums.UnitOfPrice.EA, UNIT_TYPE_CODE_USED_FOR_EA, uomList, assortmentListChangeIndicator.get(0));

		return buildI0020Message(PriceValues.SITE_REFERENCE_ORGANISATION, assortmentList);
	}

	public I0020Message assembleDataWithInactiveEaPrices(final List<PriceEnums.AssortmentListIndicator> assortmentListChangeIndicator) {
		I0020Message.Condition condition = ConditionFactory.createConditionForFullPrice(PriceValues.START_OF_2018_STRING, PriceValues.END_OF_TIME_STRING);
		final List<I0020Message.Condition> conditionList = Arrays.asList(condition);
		final List<I0020Message.Uom> uomList = i0020MessageCreation.createUom(PriceEnums.UnitOfPrice.EA, conditionList);
		final List<I0020Message.AssortmentList> assortmentList = i0020MessageCreation.createAssortmentList(PriceValues.ARTICLE_NUMBER, PriceValues.SITE_REFERENCE_ORGANISATION, PriceEnums.UnitOfPrice.KGM,
				UNIT_TYPE_CODE_USED_FOR_KGM, uomList, assortmentListChangeIndicator.get(0));

		return buildI0020Message(PriceValues.SITE_REFERENCE_ORGANISATION, assortmentList);
	}

	public I0020Message assembleDataWithKgmPricesWithUnitTypeCode(final List<PriceEnums.AssortmentListIndicator> assortmentListChangeIndicator, final PriceEnums.UnitTypeCode unitTypeCode) {
		I0020Message.Condition condition = ConditionFactory.createConditionForFullPrice(PriceValues.START_OF_2018_STRING, PriceValues.END_OF_TIME_STRING);
		final List<I0020Message.Condition> conditionList = Arrays.asList(condition);
		final List<I0020Message.Uom> uomList = i0020MessageCreation.createUom(PriceEnums.UnitOfPrice.KGM, conditionList);
		final List<I0020Message.AssortmentList> assortmentList = i0020MessageCreation.createAssortmentList(PriceValues.ARTICLE_NUMBER, PriceValues.SITE_REFERENCE_ORGANISATION, PriceEnums.UnitOfPrice.EA,
				unitTypeCode, uomList, assortmentListChangeIndicator.get(0));

		return buildI0020Message(PriceValues.SITE_REFERENCE_ORGANISATION, assortmentList);
	}

	public I0020Message assembleDataWithKgmAndEaPrices(final List<PriceEnums.AssortmentListIndicator> assortmentListChangeIndicator) {
		I0020Message.Condition condition = ConditionFactory.createConditionForFullPrice(PriceValues.START_OF_2018_STRING, PriceValues.END_OF_TIME_STRING);
		final List<I0020Message.Condition> conditionList = Arrays.asList(condition);
		final List<I0020Message.Uom> kgmUomList = i0020MessageCreation.createUom(PriceEnums.UnitOfPrice.KGM, conditionList);
		final List<I0020Message.Uom> eaUomList = i0020MessageCreation.createUom(PriceEnums.UnitOfPrice.EA, conditionList);
		final List<I0020Message.Uom> uomList = ListUtils.union(kgmUomList, eaUomList);
		final List<I0020Message.AssortmentList> assortmentList = i0020MessageCreation.createAssortmentList(PriceValues.ARTICLE_NUMBER, PriceValues.SITE_REFERENCE_ORGANISATION, PriceEnums.UnitOfPrice.EA,
				UNIT_TYPE_CODE_USED_FOR_KGM, uomList, assortmentListChangeIndicator.get(0));

		return buildI0020Message(PriceValues.SITE_REFERENCE_ORGANISATION, assortmentList);
	}

	public I0020Message assembleDataForPriceList(final String priceList) {
		final List<I0020Message.Condition> conditionList = Arrays.asList(ConditionFactory.createConditionForFullPrice(PriceValues.START_OF_2018_STRING, PriceValues.END_OF_TIME_STRING));
		final List<I0020Message.Uom> uomList = i0020MessageCreation.createUom(PriceEnums.UnitOfPrice.EA, conditionList);
		final List<I0020Message.AssortmentList> assortmentList = i0020MessageCreation.createAssortmentList(PriceValues.ARTICLE_NUMBER, PriceValues.SITE_REFERENCE_ORGANISATION, PriceEnums.UnitOfPrice.EA, UNIT_TYPE_CODE_USED_FOR_EA, uomList, PriceEnums.AssortmentListIndicator.DIRC);

		return buildI0020Message(priceList, assortmentList);
	}

	private I0020Message.Payload buildPayload(final List<I0020Message.AssortmentList> assortmentList) {
		final I0020Message.Payload payload = new I0020Message.Payload();
		payload.setAssortmentList(assortmentList);

		return payload;
	}

	private I0020Message.Header buildHeader(final String priceList) {
		final I0020Message.Header header = new I0020Message.Header();
		header.setCreatedAt(PriceValues.CREATED_TIMESTAMP_START_OF_2018);
		header.setMessageId(MESSAGE_ID);

		final I0020Message.IntegrationExtension integrationExtension = buildIntegrationExtension(priceList);
		header.setIntegrationExtension(integrationExtension);

		return header;
	}

	private I0020Message.IntegrationExtension buildIntegrationExtension(final String priceList) {
		final I0020Message.IntegrationExtension integrationExtension = new I0020Message.IntegrationExtension();
		integrationExtension.setReceiverPartnerNum(priceList);
		return integrationExtension;
	}

}
