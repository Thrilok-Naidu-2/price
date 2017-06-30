package com.marksandspencer.extractor.parser;

import com.marksandspencer.extractor.configuration.Constant;
import com.marksandspencer.extractor.domain.kafka.I0020Message;
import com.marksandspencer.extractor.domain.persistence.Price;
import com.marksandspencer.extractor.domain.persistence.PriceHierarchy;
import com.marksandspencer.extractor.domain.persistence.PriceInfo;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

@Component
public class PriceExtractor {

	public List<Price> parse(final I0020Message i0020Message) {
		final List<Price> priceList = new ArrayList<>();

		final List<I0020Message.AssortmentList> assortmentLists = i0020Message.getPayload().getAssortmentList();
		for (I0020Message.AssortmentList assortmentList : assortmentLists ) {
			final List<PriceInfo> priceInfoList = new ArrayList<>();
			final List<PriceHierarchy> priceHierarchies = new ArrayList<>();
			final Price price = new Price();
			price.setProductId(assortmentList.getArticleNo());
			price.setCreatedTimeStamp(i0020Message.getHeader().getCreatedAt());
			final String hierarchyType = getSiteType(assortmentList.getSiteNo());
			if (hierarchyType != null && (hierarchyType.equalsIgnoreCase(PriceHierarchy.HierarchyType.MAINCHAIN.toString())
					|| hierarchyType.equalsIgnoreCase(PriceHierarchy.HierarchyType.OUTLET.toString()))) {
				final PriceHierarchy priceHierarchy = new PriceHierarchy();
				priceHierarchy.setHierarchyType(hierarchyType);
				final List<I0020Message.Uom> uoms = assortmentList.getUoms();
				for (I0020Message.Uom uom : uoms) {
					if (uom.uom.equalsIgnoreCase("EA")) {
						final List<I0020Message.Condition> uomConditions = uom.getConditions();
						for (I0020Message.Condition condition : uomConditions) {
							final PriceInfo priceInfo = new PriceInfo();
							final String priceIndicatorType = condition.conditionType.equalsIgnoreCase(Constant.FULLPRICECONDITIONTYPE) ? Constant.FULLPRICEINDICATOR : Constant.MARKDOWNPRICEINDICATOR;
							priceInfo.setPriceTypeIndicator(priceIndicatorType);
							priceInfo.setCurrency(condition.conditionValue.getCurrencyKey());
							priceInfo.setAmount(new BigDecimal(condition.getConditionValue().getAmount()));
							priceInfo.setValidFrom(formatDate(condition.getValidFromDate()));
							priceInfo.setValidTo(formatDate(condition.getValidToDate()));
							priceInfoList.add(priceInfo);
						}
						priceHierarchy.setPriceInfoList(priceInfoList);
						priceHierarchies.add(priceHierarchy);
						price.setPriceHierarchies(priceHierarchies);
					}
				}
				priceList.add(price);
			}
		}
		return priceList;
	}

	private static LocalDate formatDate(final String timestamp) {
		return LocalDate.parse(timestamp, DateTimeFormatter.BASIC_ISO_DATE);
	}

	private String getSiteType(final String siteNo) {
		String siteType = null;
		if (siteNo.equalsIgnoreCase(Constant.MAINCHAIN_SITENO)) {
			siteType =  Constant.MAINCHAIN;
		} else if (siteNo.equalsIgnoreCase(Constant.OUTELT_SITENO)) {
			siteType =  Constant.OUTLET;
		}
		return siteType;
	}

}


