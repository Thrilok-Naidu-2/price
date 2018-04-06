package com.marksandspencer.extractor.parser;

import com.marksandspencer.extractor.component.PriceConstants;
import com.marksandspencer.extractor.component.PriceEnumUtil;
import com.marksandspencer.extractor.configuration.AssortmentListIndicatorConfig;
import com.marksandspencer.extractor.domain.kafka.I0165Message;
import com.marksandspencer.extractor.domain.persistence.Price;
import com.marksandspencer.extractor.domain.persistence.PriceByCurrency;
import com.marksandspencer.extractor.domain.persistence.PriceByUnitOfPrice;
import com.marksandspencer.extractor.domain.persistence.PriceEnums;
import com.marksandspencer.extractor.domain.persistence.PriceHierarchy;
import com.marksandspencer.extractor.domain.persistence.PriceInfo;
import org.apache.commons.lang.StringUtils;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Component
public class StorePriceExtractor {

	@Autowired
	private AssortmentListIndicatorConfig assortmentListIndicatorConfig;

	public List<Price> parse(final I0165Message i0165Message) {
		final List<Price> priceList = new ArrayList<>();
		final List<I0165Message.Article> articles = i0165Message.getPayload().getPricing().getArticles();
		Instant createdTimeStamp = i0165Message.getHeader().getCreatedAt();
		String messageId = i0165Message.getHeader().getMessageId();
		for (I0165Message.Article article : articles) {
			if ((assortIndicatorListCheck(assortmentListIndicatorConfig.getAssortmentListIndicator()) || isAssortmentListIndicatorToParse(PriceEnumUtil.parseAssortmentListChangeIndicator(article.getAssortmentListChangeIndicator())))) {
				String siteNo  = getSiteNo(article.getSiteNo());
				Price price = createPrice(article, createdTimeStamp, siteNo, messageId);
				priceList.add(price);
			}
		}
		return priceList;
	}

	private Price createPrice(I0165Message.Article article, final Instant createdTimeStamp, String nodeId, String messageId) {
		final Price price = new Price();
		MDC.put("productID", article.getArticleNo());
		price.setProductId(article.getArticleNo());
		price.setCreatedTimeStamp(createdTimeStamp);
		final List<PriceHierarchy> priceHierarchies = createPriceHierarchy(article, nodeId, price.getCreatedTimeStamp(), messageId);
		price.setPriceHierarchies(priceHierarchies);
		return price;
	}

	private  List<PriceHierarchy> createPriceHierarchy(I0165Message.Article article, String nodeId, final Instant createdTimeStamp, final String messageId) {
		final List<PriceHierarchy> priceHierarchies = new ArrayList<>();
		final PriceHierarchy priceHierarchy = new PriceHierarchy();
		MDC.put("nodeId", nodeId);
		priceHierarchy.setNodeId(nodeId);
		priceHierarchy.setLevel(PriceEnums.Level.STORE);
		final List<I0165Message.Uom> uoms = article.getUom();

		final String activeUom = getActiveUom(article);

		final List<PriceByUnitOfPrice> priceByUnitOfPriceList = uoms.stream()
				.filter(this::isPricedUom)
				.map(uom -> createPriceByUnitOfPrice(uom, activeUom, createdTimeStamp, messageId))
				.collect(Collectors.toList());

		priceHierarchy.setPriceByUnitOfPriceList(priceByUnitOfPriceList);

		priceHierarchies.add(priceHierarchy);
		return priceHierarchies;
	}

	private boolean isPricedUom(final I0165Message.Uom uom) {
		final String uomName = uom.getStdUom();
		return uomName.equalsIgnoreCase(PriceEnums.UnitOfPrice.KGM.toString()) || uomName.equalsIgnoreCase(PriceEnums.UnitOfPrice.EA.toString());
	}

	private PriceByUnitOfPrice createPriceByUnitOfPrice(final I0165Message.Uom uom, final String activeUom, final Instant createdTimeStamp, final String messageId) {
		final PriceByUnitOfPrice priceByUnitOfPrice = new PriceByUnitOfPrice();
		priceByUnitOfPrice.setUnitOfPrice(PriceEnumUtil.parseUnitOfPrice(uom.getStdUom()));

		final boolean isActive = uom.getStdUom().equalsIgnoreCase(activeUom);
		priceByUnitOfPrice.setActive(isActive);

		final List<PriceInfo> priceInfoList = createPriceInfo(uom, createdTimeStamp, messageId);
		priceByUnitOfPrice.setPriceInfoList(priceInfoList);

		return priceByUnitOfPrice;
	}

	private String getActiveUom(final I0165Message.Article article) {
		return isKgmUnitType(article.getUnitTypeCode()) ? PriceEnums.UnitOfPrice.KGM.toString() : article.getBaseUom();
	}

	private boolean isKgmUnitType(final String unitTypeCode) {
		return PriceEnums.UnitTypeCode.CW.toString().equals(unitTypeCode);
	}

	private boolean isUomMatchingBaseUom(I0165Message.Uom uom, final String baseUom) {
		return uom.getStdUom().equalsIgnoreCase(baseUom);
	}

	private static List<PriceInfo> createPriceInfo(I0165Message.Uom uom, final Instant createdTimeStamp, final String messageId) {
		final List<PriceInfo> priceInfoList = new ArrayList<>();
		boolean markdownIndicator = false;

		List<I0165Message.Promotion> promotions = uom.getPromotion();
		try {
			for (I0165Message.Promotion promotion : promotions) {
				final PriceInfo priceInfo = new PriceInfo();
				priceInfo.setConditionTypeSap(PriceEnumUtil.parseConditionTypeSap(promotion.getConditionType()));
				if (promotion.getMarkdownIndicator() != null) {
					markdownIndicator = promotion.getMarkdownIndicator().equalsIgnoreCase("Y");
				}
				priceInfo.setConditionType(PriceEnumUtil.parseConditionType(promotion.getConditionType()));
				final List<PriceByCurrency> priceByCurrencyList = new ArrayList<>();
				List<I0165Message.Price> priceList = promotion.getPrices();
				for (I0165Message.Price price : priceList) {
					if (price.getCurrencyCode().equals(PriceConstants.CURRENCY_GBP)) {
						PriceByCurrency priceByCurrency = new PriceByCurrency();
						priceByCurrency.setAmount(new BigDecimal(price.getSellingPrice()));
						priceByCurrency.setCurrency(price.getCurrencyCode());
						priceByCurrency.setUnitQty(Integer.parseInt(price.getConditionPricingUnit()));
						priceByCurrencyList.add(priceByCurrency);
					}
				}
				priceInfo.setPriceByCurrencyList(priceByCurrencyList);
				priceInfo.setValidFrom(LocalDate.parse(promotion.getValidFromDate(), DateTimeFormatter.ISO_DATE));
				priceInfo.setValidTo(LocalDate.parse(promotion.getValidToDate(), DateTimeFormatter.ISO_DATE));
				priceInfo.setLastUpdated(createdTimeStamp);
				priceInfo.setMessageId(messageId);
				priceInfo.setMarkdownIndicator(markdownIndicator);
				if ( priceByCurrencyList.size() > 0 ) {
					priceInfoList.add(priceInfo);
				}
			}
		} catch (Exception exception) {
			throw new RuntimeException("Exception While creating price info from uomCondition", exception);
		}

		return priceInfoList;
	}

	private static String getSiteNo(final String siteNo) {
		return StringUtils.right(siteNo, 4);
	}

	private boolean assortIndicatorListCheck(List<PriceEnums.AssortmentListIndicator> assortmentListIndicator) {
		return assortmentListIndicator == null || assortmentListIndicator.isEmpty();
	}

	private boolean isAssortmentListIndicatorToParse(final PriceEnums.AssortmentListIndicator assortmentListIndicator) {
		return assortmentListIndicator == null || assortmentListIndicatorConfig.getAssortmentListIndicator().contains(assortmentListIndicator);
	}

}