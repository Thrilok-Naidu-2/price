package com.marksandspencer.extractor.parser;

import com.marksandspencer.extractor.configuration.Constant;
import com.marksandspencer.extractor.domain.kafka.I0165Message;
import com.marksandspencer.extractor.domain.persistence.Price;
import com.marksandspencer.extractor.domain.persistence.PriceHierarchy;
import com.marksandspencer.extractor.domain.persistence.PriceByCurrency;
import com.marksandspencer.extractor.domain.persistence.PriceInfo;
import org.slf4j.MDC;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

@Component
public class StorePriceExtractor {

	public List<Price> parse(final I0165Message i0165Message) {
		final List<Price> priceList = new ArrayList<>();
		final List<I0165Message.Article> articles = i0165Message.getPayload().getPricing().getArticles();
		Instant createdTimeStamp = i0165Message.getHeader().getCreatedAt();
		for (I0165Message.Article article : articles) {
			String siteNo  = article.getSiteNo();
			Price price = createPrice(article, createdTimeStamp, siteNo);
			priceList.add(price);
		}
		return priceList;
	}

	private Price createPrice(I0165Message.Article article, final Instant createdTimeStamp, String nodeId) {
		final Price price = new Price();
		MDC.put("productID", article.getArticleNo());
		price.setProductId(article.getArticleNo());
		price.setCreatedTimeStamp(createdTimeStamp);
		final List<PriceHierarchy> priceHierarchies = createPriceHierarchy(article, nodeId);
		price.setPriceHierarchies(priceHierarchies);
		return price;
	}

	private  List<PriceHierarchy> createPriceHierarchy(I0165Message.Article article, String nodeId) {
		final List<PriceHierarchy> priceHierarchies = new ArrayList<>();
		final PriceHierarchy priceHierarchy = new PriceHierarchy();
		MDC.put("nodeId", nodeId);
		priceHierarchy.setNodeId(nodeId);
		priceHierarchy.setLevel(Constant.LEVEL_STORE);
		final List<I0165Message.Uom> uoms = article.getUom();

		final List<PriceInfo> priceInfoList = uoms.stream().filter(StorePriceExtractor::isEaOrKgUom).map(StorePriceExtractor::createPriceInfo).findFirst().orElse(null);
		priceHierarchy.setPriceInfoList(priceInfoList);
		priceHierarchies.add(priceHierarchy);
		return priceHierarchies;
	}

	private static boolean isEaOrKgUom(I0165Message.Uom uom) {
		return uom.getStdUom().equalsIgnoreCase(Constant.EA) || uom.getStdUom().equalsIgnoreCase(Constant.KG);
	}

	private static List<PriceInfo> createPriceInfo(I0165Message.Uom uom) {
		final List<PriceInfo> priceInfoList = new ArrayList<>();
		final String unitOfPrice = uom.getStdUom();
		boolean markdownIndicator = false;

		List<I0165Message.Promotion> promotions = uom.getPromotion();
		try {
			for (I0165Message.Promotion promotion : promotions) {
				final PriceInfo priceInfo = new PriceInfo();
				priceInfo.setUnitOfPrice(unitOfPrice);
				final String priceTypeCondition = promotion.getConditionType().equalsIgnoreCase(Constant.FULLPRICECONDITIONTYPE) ? Constant.RETAIL : Constant.TPR;
				if (promotion.getMarkdownIndicator() != null) {
					markdownIndicator = promotion.getMarkdownIndicator().equalsIgnoreCase("Y");
				}
				priceInfo.setPriceTypeCondition(priceTypeCondition);
				final List<PriceByCurrency> priceByCurrencyList = new ArrayList<>();
				List<I0165Message.Price> priceList = promotion.getPrices();
				for (I0165Message.Price price : priceList) {
					PriceByCurrency priceByCurrency = new PriceByCurrency();
					priceByCurrency.setAmount(new BigDecimal(price.getSellingPrice()));
					priceByCurrency.setCurrency(price.getCurrencyCode());
					priceByCurrency.setUnitQty(Integer.parseInt(price.getConditionPricingUnit()));
					priceByCurrencyList.add(priceByCurrency);
				}
				priceInfo.setPriceByCurrencyList(priceByCurrencyList);
				priceInfo.setValidFrom(LocalDate.parse(promotion.getValidFromDate(), DateTimeFormatter.ISO_DATE));
				priceInfo.setValidTo(LocalDate.parse(promotion.getValidToDate(), DateTimeFormatter.ISO_DATE));

				priceInfo.setMarkdownIndicator(markdownIndicator);
				priceInfoList.add(priceInfo);
			}
		} catch (Exception exception) {
			throw new RuntimeException("Exception While creating price info from uomCondition", exception);
		}

		return priceInfoList;
	}


}