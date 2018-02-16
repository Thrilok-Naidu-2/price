package com.marksandspencer.extractor.parser;

import com.marksandspencer.extractor.configuration.Constant;
import com.marksandspencer.extractor.domain.kafka.I0036Message;
import com.marksandspencer.extractor.domain.persistence.Price;
import com.marksandspencer.extractor.domain.persistence.PriceByCurrency;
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
public class WholesalePriceExtractor {

	@Autowired
	private M031Service m031Service;

	private final Logger logger = LoggerFactory.getLogger(this.getClass());

	public List<Price> parse(final I0036Message i0036Message) {
		final List<Price> priceList = new ArrayList<>();
		final List<I0036Message.AssortmentList> assortmentLists = i0036Message.getPayload().getAssortmentList();
		Instant createdTimeStamp = i0036Message.getHeader().getCreatedAt();
		for (I0036Message.AssortmentList assortmentList : assortmentLists ) {
			String nodeId = null;
			try {
				nodeId = m031Service.getPriceListFromSiteRef(assortmentList.getSiteNo());
			} catch (Exception exception) {
				throw new RuntimeException("Exception While getting priceList/nodeId from M031 ", exception);
			}

			if (nodeId != null) {
				try {
					Price price = createPrice(assortmentList, createdTimeStamp, nodeId);
					priceList.add(price);
				} catch (Exception exception) {
					logger.error("Exception while creating price or setting price attributes", exception);
				}
			}
		}
		return priceList;
	}

	private Price createPrice(I0036Message.AssortmentList assortmentList, final Instant createdTimeStamp, String nodeId) {
		final Price price = new Price();
		MDC.put("productID", assortmentList.getArticleNo());
		price.setProductId(assortmentList.getArticleNo());
		price.setCreatedTimeStamp(createdTimeStamp);
		final List<PriceHierarchy> priceHierarchies = createPriceHierarchy(assortmentList, nodeId);
		price.setPriceHierarchies(priceHierarchies);
		return price;
	}

	private  List<PriceHierarchy> createPriceHierarchy(I0036Message.AssortmentList assortmentList, String nodeId) {
		final List<PriceHierarchy> priceHierarchies = new ArrayList<>();
		final PriceHierarchy priceHierarchy = new PriceHierarchy();
		MDC.put("nodeId", nodeId);
		priceHierarchy.setNodeId(nodeId);
		priceHierarchy.setLevel(Constant.LEVEL_PRICELIST);
		final List<I0036Message.Uom> uoms = assortmentList.getUoms();

		final List<PriceInfo> priceInfoList = uoms.stream().filter(WholesalePriceExtractor::isEaOrKgUom).map(WholesalePriceExtractor::createPriceInfo).findFirst().orElse(null);
		priceHierarchy.setPriceInfoList(priceInfoList);

		priceHierarchies.add(priceHierarchy);
		return priceHierarchies;
	}

	private static boolean isEaOrKgUom(I0036Message.Uom uom) {
		return uom.getUom().equalsIgnoreCase(Constant.EA) || uom.getUom().equalsIgnoreCase(Constant.KG);
	}

	private static List<PriceInfo> createPriceInfo(I0036Message.Uom uom) {
		final List<PriceInfo> priceInfoList = new ArrayList<>();
		final String unitOfPrice = uom.getUom();
		boolean markdownIndicator = false;

		List<I0036Message.Condition> uomConditions = uom.getConditions();
		try {
			for (I0036Message.Condition condition : uomConditions) {
				final PriceInfo priceInfo = new PriceInfo();
				priceInfo.setUnitOfPrice(unitOfPrice);
				final String priceTypeCondition = condition.getConditionType().equalsIgnoreCase(Constant.FULLPRICECONDITIONTYPE) ? Constant.RETAIL : Constant.TPR;
				if (condition.getMarkdownIndicator() != null) {
					markdownIndicator = condition.getMarkdownIndicator().equalsIgnoreCase("Y");
				}
				priceInfo.setPriceTypeCondition(priceTypeCondition);
				createPriceByCurrencyList(condition, priceInfo);

				priceInfo.setValidFrom(DateUtils.parseStringIntoLocalDate(condition.getValidFromDate()));
				priceInfo.setValidTo(DateUtils.parseStringIntoLocalDate(condition.getValidToDate()));

				priceInfo.setMarkdownIndicator(markdownIndicator);
				priceInfoList.add(priceInfo);
			}
		}	catch (Exception exception) {
			throw new RuntimeException("Exception While creating price info from uomCondition", exception);
		}

		return priceInfoList;
	}

	private static void createPriceByCurrencyList(final I0036Message.Condition condition, final PriceInfo priceInfo) {
		final List<PriceByCurrency> priceByCurrencyList = new ArrayList<>();
		List<I0036Message.ConditionValue> conditionValues = condition.getConditionValues();
		for (I0036Message.ConditionValue conditionValue : conditionValues) {
			PriceByCurrency priceByCurrency = new PriceByCurrency();
			priceByCurrency.setAmount(new BigDecimal(conditionValue.getAmount()));
			priceByCurrency.setCurrency(conditionValue.getCurrencyKey());
			priceByCurrency.setUnitQty(Integer.parseInt(conditionValue.getQuantity()));
			priceByCurrencyList.add(priceByCurrency);
		}
		priceInfo.setPriceByCurrencyList(priceByCurrencyList);
	}

}


