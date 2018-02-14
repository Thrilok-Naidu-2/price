package com.marksandspencer.extractor.factory;

import com.marksandspencer.extractor.domain.kafka.I0036Message;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;


public class I0036MessageAssembly {




	public I0036Message assembleData() {
		final List<I0036Message.Condition> conditionList = I0036MessageCreation.createFullPriceCondition();
		return createI0036Message(conditionList);
	}

	public I0036Message assembleDataWithMultipleCurrencies() {
		final List<I0036Message.Condition> conditionList = I0036MessageCreation.createFullPriceWithMultipleConditions();
		return createI0036Message(conditionList);
	}

	public I0036Message assembleDataForPriceMarkDown() {
		final List<I0036Message.Condition> conditionList = new ArrayList<>();
		List<I0036Message.Condition> fullPriceCondition = I0036MessageCreation.createFullPriceCondition();
		List<I0036Message.Condition> markDownPriceCondition = I0036MessageCreation.createMarkDownPriceCondition();
		conditionList.addAll(fullPriceCondition);
		conditionList.addAll(markDownPriceCondition);

		final I0036Message i0036Message = createI0036Message(conditionList);
		return i0036Message;
	}

	private I0036Message createI0036Message(final List<I0036Message.Condition> conditionList) {
		final List<I0036Message.Uom> uomList = I0036MessageCreation.createUom(conditionList);
		final List<I0036Message.AssortmentList> assortmentList = I0036MessageCreation.createAssortmentList(uomList);

		final I0036Message.Payload payload = new I0036Message.Payload();
		payload.setAssortmentList(assortmentList);

		final I0036Message.Header header = new I0036Message.Header();
		header.setCreatedAt(Instant.now());

		final I0036Message i0036Message = new I0036Message();
		i0036Message.setHeader(header);
		i0036Message.setPayload(payload);
		return i0036Message;
	}

	public I0036Message assembleDataForOutlet() {
		final List<I0036Message.Condition> conditionList = new ArrayList<>();
		List<I0036Message.Condition> fullPriceCondition = I0036MessageCreation.createFullPriceCondition();
		List<I0036Message.Condition> markDownPriceCondition = I0036MessageCreation.createMarkDownPriceCondition();
		conditionList.addAll(fullPriceCondition);
		conditionList.addAll(markDownPriceCondition);

		final List<I0036Message.Uom> uomList = I0036MessageCreation.createUom(conditionList);
		final List<I0036Message.AssortmentList> assortmentList = I0036MessageCreation.createAssortmentList(uomList);

		final I0036Message.Header header = new I0036Message.Header();
		header.setCreatedAt(Instant.now());
		final I0036Message.Payload payload = new I0036Message.Payload();
		payload.setAssortmentList(assortmentList);

		final I0036Message i0036Message = new I0036Message();
		i0036Message.setHeader(header);
		i0036Message.setPayload(payload);
		return i0036Message;
	}
}

