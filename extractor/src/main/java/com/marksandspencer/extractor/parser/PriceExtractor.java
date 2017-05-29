package com.marksandspencer.extractor.parser;

import com.marksandspencer.extractor.domain.I0020Message;
import com.marksandspencer.extractor.domain.Price;
import com.marksandspencer.extractor.domain.PriceInfo;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

@Component
public class PriceExtractor {

	public List<Price> parse(final I0020Message i0020Message) {
		final List <Price> priceList = new ArrayList<>();
		final List<PriceInfo> priceInfoList = new ArrayList<>();
		final List<I0020Message.AssortmentList> assortmentLists = i0020Message.getPayload().getAssortmentList();
		for (I0020Message.AssortmentList assortmentList : assortmentLists ) {
			final Price price = new Price();
			price.setArticleNo(assortmentList.getArticleNo());
			price.setSiteNo(assortmentList.getSiteNo());
			final List<I0020Message.Uom> uoms = assortmentList.getUoms();
			for (I0020Message.Uom uom :uoms) {
				if (uom.uom.equalsIgnoreCase("EA")) {
					final List<I0020Message.Condition> uomConditions = uom.getConditions();
					for (I0020Message.Condition condition : uomConditions) {
						final PriceInfo priceInfo = new PriceInfo();
						if (condition.conditionType.equalsIgnoreCase("VKP0")) {
							priceInfo.setAmount(new BigDecimal(condition.getConditionValue().getAmount()));
							priceInfo.setValidFrom(formatDate(condition.getValidFromDate()));
							priceInfo.setValidTo(formatDate(condition.getValidToDate()));
							priceInfoList.add(priceInfo);
						}
					}

					price.setPriceInfoList(priceInfoList);
				}
			}
			priceList.add(price);
		}
		return priceList;
	}

	private static LocalDate formatDate(final String timestamp) {
		final LocalDate formatted = LocalDate.parse(timestamp, DateTimeFormatter.BASIC_ISO_DATE);
		return formatted;
	}


}
