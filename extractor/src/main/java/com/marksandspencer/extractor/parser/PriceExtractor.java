package com.marksandspencer.extractor.parser;

import com.marksandspencer.extractor.configuration.Constant;
import com.marksandspencer.extractor.domain.kafka.I0020Message;
import com.marksandspencer.extractor.domain.persistence.Price;
import com.marksandspencer.extractor.domain.persistence.PriceHierarchy;
import com.marksandspencer.extractor.domain.persistence.PriceInfo;
import com.marksandspencer.utils.datetime.DateUtils;
import com.marksandspencer.utils.middleware.service.M031Service;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Component
@ComponentScan(value = {"com.marksandspencer.utils"})
public class PriceExtractor {

	@Autowired
	private M031Service m031Service;

	private final Logger logger = LoggerFactory.getLogger(this.getClass());

	public List<Price> parse(final I0020Message i0020Message) {
		final List<Price> priceList = new ArrayList<>();
		final List<I0020Message.AssortmentList> assortmentLists = i0020Message.getPayload().getAssortmentList();
		Instant createdTimeStamp = i0020Message.getHeader().getCreatedAt();
		for (I0020Message.AssortmentList assortmentList : assortmentLists ) {
			final String hierarchyType = getHierarchyType(assortmentList.getSiteNo());
			if (hierarchyType != null) {
				try {
					Price price = createPrice(assortmentList, createdTimeStamp, hierarchyType);
					priceList.add(price);
				} catch (Exception exception) {
					logger.error("Exception while creating price or setting price attributes", exception);
				}
				// Here is some commented out code to show how to use the m031Service.
//				try {
//					System.out.println(m031Service.getPriceListFromSiteRef(assortmentList.getSiteNo()));
//				} catch (Exception e) {
//					e.printStackTrace();
//				}
			} /*else {
				logger.info("HierarchyType not processed : " + assortmentList.getSiteNo());
			}*/
		}
		return priceList;
	}

	private Price createPrice(I0020Message.AssortmentList assortmentList, final Instant createdTimeStamp, String hierarchyType) {
		final Price price = new Price();
		MDC.put("productID", assortmentList.getArticleNo());
		price.setProductId(assortmentList.getArticleNo());
		price.setCreatedTimeStamp(createdTimeStamp);
		final List<PriceHierarchy> priceHierarchies = createPriceHierarchy(assortmentList, hierarchyType);
		price.setPriceHierarchies(priceHierarchies);
		return price;
	}

	private  List<PriceHierarchy> createPriceHierarchy(I0020Message.AssortmentList assortmentList, String hierarchyType) {
		final List<PriceHierarchy> priceHierarchies = new ArrayList<>();
		final PriceHierarchy priceHierarchy = new PriceHierarchy();
		MDC.put("hierarchyType", hierarchyType);
		priceHierarchy.setHierarchyType(hierarchyType);
		final List<I0020Message.Uom> uoms = assortmentList.getUoms();

		final List<PriceInfo> priceInfoList = uoms.stream().filter(PriceExtractor::isEaUom).map(PriceExtractor::createPriceInfo).findFirst().orElse(null);
		priceHierarchy.setPriceInfoList(priceInfoList);

		priceHierarchies.add(priceHierarchy);
		return priceHierarchies;
	}

	private static boolean isEaUom(I0020Message.Uom uom) {
		return uom.getUom().equalsIgnoreCase(Constant.EA);
	}

	private static List<PriceInfo> createPriceInfo(I0020Message.Uom uom) {
		final List<PriceInfo> priceInfoList = new ArrayList<>();
		final String unitOfPrice = uom.getUom();
		boolean markdownIndicator = false;
		List<I0020Message.Condition> uomConditions = uom.getConditions();
		if (uomConditions != null) {
			try {
				for (I0020Message.Condition condition : uomConditions) {
					final PriceInfo priceInfo = new PriceInfo();
					priceInfo.setUnitOfPrice(unitOfPrice);
					final String priceTypeCondition = condition.getConditionType().equalsIgnoreCase(Constant.FULLPRICECONDITIONTYPE) ? Constant.RETAIL : Constant.TPR;
					if (condition.getMarkdownIndicator() != null) {
						markdownIndicator = condition.getMarkdownIndicator().equalsIgnoreCase("Y");
					}
					priceInfo.setPriceTypeCondition(priceTypeCondition);
					priceInfo.setCurrency(condition.conditionValue.getCurrencyKey());
					priceInfo.setAmount(new BigDecimal(condition.getConditionValue().getAmount()));
					priceInfo.setValidFrom(DateUtils.parseStringIntoLocalDate(condition.getValidFromDate()));
					priceInfo.setValidTo(DateUtils.parseStringIntoLocalDate(condition.getValidToDate()));
					priceInfo.setUnitQty(Integer.parseInt(condition.getConditionValue().getQuantity()));

					priceInfo.setMarkdownIndicator(markdownIndicator);
					priceInfoList.add(priceInfo);
				}
			} catch (Exception exception) {
				throw new RuntimeException("Exception While creating price info from uomCondition", exception);
			}
		}
		return priceInfoList;
	}

	private String getHierarchyType(final String siteNo) {
		String hierarchyType = null;
		if (Constant.MAINCHAIN_SITENO.equalsIgnoreCase(siteNo)) {
			hierarchyType =  Constant.MAINCHAIN;
		} else if (Constant.OUTELT_SITENO.equalsIgnoreCase(siteNo)) {
			hierarchyType = Constant.OUTLET;
		}
		return hierarchyType;
	}

}


