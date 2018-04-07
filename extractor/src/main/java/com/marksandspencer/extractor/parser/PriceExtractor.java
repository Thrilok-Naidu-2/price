package com.marksandspencer.extractor.parser;

import com.marksandspencer.extractor.component.PriceConstants;
import com.marksandspencer.extractor.component.PriceEnumUtil;
import com.marksandspencer.extractor.configuration.AssortmentListIndicatorConfig;
import com.marksandspencer.extractor.domain.kafka.I0020Message;
import com.marksandspencer.extractor.domain.persistence.Price;
import com.marksandspencer.extractor.domain.persistence.PriceByCurrency;
import com.marksandspencer.extractor.domain.persistence.PriceByUnitOfPrice;
import com.marksandspencer.extractor.domain.persistence.PriceEnums;
import com.marksandspencer.extractor.domain.persistence.PriceHierarchy;
import com.marksandspencer.extractor.domain.persistence.PriceInfo;
import com.marksandspencer.utils.datetime.DateUtils;
import com.marksandspencer.utils.middleware.service.M031Service;
import com.marksandspencer.utils.middleware.service.M032Service;
import org.apache.commons.collections.CollectionUtils;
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
import java.util.stream.Collectors;

@Component
@ComponentScan(value = {"com.marksandspencer.utils"})
public class PriceExtractor {

	@Autowired
	private M031Service m031Service;

	@Autowired
	private M032Service m032Service;

	@Autowired
	private AssortmentListIndicatorConfig assortmentListIndicatorConfig;


	private final Logger logger = LoggerFactory.getLogger(this.getClass());

	public List<Price> parse(final I0020Message i0020Message) {
		final List<Price> priceList = new ArrayList<>();
		final List<I0020Message.AssortmentList> assortmentLists = i0020Message.getPayload().getAssortmentList();
		Instant createdTimeStamp = i0020Message.getHeader().getCreatedAt();
		String messageId = i0020Message.getHeader().getMessageId();
		for (I0020Message.AssortmentList assortmentList : assortmentLists) {
			if ((assortIndicatorListCheck(assortmentListIndicatorConfig.getAssortmentListIndicator()) || isAssortmentListIndicatorToParse(PriceEnumUtil.parseAssortmentListChangeIndicator(assortmentList.getAssortmentListChangeIndicator())))) {
				String nodeId = null;
				try {
					nodeId = m031Service.getPriceListFromSiteRef(assortmentList.getSiteNo());
				} catch (Exception exception) {
					throw new RuntimeException("Exception While getting priceList/nodeId from M031 ", exception);
				}
				if (nodeId != null) {
					try {
						Price price = createPrice(assortmentList, createdTimeStamp, nodeId, messageId);
						if (isPriceWithPriceInfos(price)) {
							priceList.add(price);
						}
					} catch (Exception exception) {
						logger.error("Exception while creating price or setting price attributes : " + exception.getMessage());
					}
				}
			}
		}
		return priceList;
	}


	private Price createPrice(I0020Message.AssortmentList assortmentList, final Instant createdTimeStamp, String nodeId, String messageId) {
		final Price price = new Price();
		MDC.put("productID", assortmentList.getArticleNo());
		price.setProductId(assortmentList.getArticleNo());
		price.setCreatedTimeStamp(createdTimeStamp);
		final List<PriceHierarchy> priceHierarchies = createPriceHierarchy(assortmentList, nodeId, createdTimeStamp, messageId);
		price.setPriceHierarchies(priceHierarchies);
		return price;
	}

	private List<PriceHierarchy> createPriceHierarchy(I0020Message.AssortmentList assortmentList, String nodeId, final Instant createdTimeStamp, final String messageId) {
		final List<PriceHierarchy> priceHierarchies = new ArrayList<>();
		final PriceHierarchy priceHierarchy = new PriceHierarchy();
		MDC.put("nodeId", nodeId);
		priceHierarchy.setNodeId(nodeId);

		final PriceEnums.Level priceLevel = getPriceLevel(nodeId);

		priceHierarchy.setLevel(priceLevel);
		final String baseUom = assortmentList.getBaseUom();

		final List<I0020Message.Uom> uoms = assortmentList.getUoms();

		final String activeUom = getActiveUom(assortmentList);

		final List<PriceByUnitOfPrice> priceByUnitOfPriceList = uoms.stream()
				.filter(this::isPricedUom)
				.map(uom -> createPriceByUnitOfPrice(uom, activeUom, createdTimeStamp, messageId))
				.collect(Collectors.toList());

		priceHierarchy.setPriceByUnitOfPriceList(priceByUnitOfPriceList);

		priceHierarchies.add(priceHierarchy);
		return priceHierarchies;
	}

	private String getActiveUom(final I0020Message.AssortmentList assortmentList) {
		return isKgmUnitType(assortmentList.getUnitTypeCode()) ? PriceEnums.UnitOfPrice.KGM.toString() : assortmentList.getBaseUom();
	}

	private boolean isPricedUom(final I0020Message.Uom uom) {
		final String uomName = uom.getUom();
		return uomName.equalsIgnoreCase(PriceEnums.UnitOfPrice.KGM.toString()) || uomName.equalsIgnoreCase(PriceEnums.UnitOfPrice.EA.toString());
	}

	private PriceByUnitOfPrice createPriceByUnitOfPrice(final I0020Message.Uom uom, final String activeUom, final Instant createdTimeStamp, final String messageId) {
		final PriceByUnitOfPrice priceByUnitOfPrice = new PriceByUnitOfPrice();
		priceByUnitOfPrice.setUnitOfPrice(PriceEnumUtil.parseUnitOfPrice(uom.getUom()));

		final boolean active = uom.getUom().equalsIgnoreCase(activeUom);
		priceByUnitOfPrice.setActive(active);

		final List<PriceInfo> priceInfoList = createPriceInfo(uom, createdTimeStamp, messageId);
		priceByUnitOfPrice.setPriceInfoList(priceInfoList);

		return priceByUnitOfPrice;
	}

	private boolean isKgmUnitType(final String unitTypeCode) {
		return PriceEnums.UnitTypeCode.CW.toString().equals(unitTypeCode);
	}

	private PriceEnums.Level getPriceLevel(final String nodeId) {
		try {
			final boolean isOrganisationPriceLevel = m032Service.contains(nodeId);
			return isOrganisationPriceLevel ? PriceEnums.Level.ORGANISATION : PriceEnums.Level.PRICELIST;
		} catch (final Exception e) {
			throw new RuntimeException("Exception While getting price level from M032 ", e);
		}
	}

	private boolean isUomMatchingBaseUom(I0020Message.Uom uom, final String baseUom) {
		return uom.getUom().equalsIgnoreCase(baseUom);
	}

	private List<PriceInfo> createPriceInfo(I0020Message.Uom uom, final Instant createdTimeStamp, final String messageId) {
		final List<PriceInfo> priceInfoList = new ArrayList<>();
		boolean markdownIndicator = false;

		List<I0020Message.Condition> uomConditions = uom.getConditions();
		try {
			if (uomConditions != null) {
				for (I0020Message.Condition condition : uomConditions) {
					final PriceInfo priceInfo = new PriceInfo();
					priceInfo.setConditionTypeSap(PriceEnumUtil.parseConditionTypeSap(condition.getConditionType()));
					if (condition.getMarkdownIndicator() != null) {
						markdownIndicator = condition.getMarkdownIndicator().equalsIgnoreCase("Y");
					}
					priceInfo.setConditionType(PriceEnumUtil.parseConditionType(condition.getConditionType()));
					final List<PriceByCurrency> priceByCurrencyList = new ArrayList<>();
					List<I0020Message.ConditionValue> conditionValues = condition.getConditionValues();
					for (I0020Message.ConditionValue conditionValue : conditionValues) {
						if (conditionValue.getCurrencyKey().equals(PriceConstants.CURRENCY_GBP)) {
							PriceByCurrency priceByCurrency = new PriceByCurrency();
							priceByCurrency.setAmount(new BigDecimal(conditionValue.getAmount()));
							priceByCurrency.setCurrency(conditionValue.getCurrencyKey());
							priceByCurrency.setUnitQty(Integer.parseInt(conditionValue.getQuantity()));
							priceByCurrencyList.add(priceByCurrency);
						}

					}

					priceInfo.setPriceByCurrencyList(priceByCurrencyList);

					priceInfo.setValidFrom(DateUtils.parseStringIntoLocalDate(condition.getValidFromDate()));
					priceInfo.setValidTo(DateUtils.parseStringIntoLocalDate(condition.getValidToDate()));
					priceInfo.setLastUpdated(createdTimeStamp);
					priceInfo.setMessageId(messageId);
					priceInfo.setMarkdownIndicator(markdownIndicator);
					if (priceByCurrencyList.size() > 0) {
						priceInfoList.add(priceInfo);
					}
				}
			} else {
				logger.warn("No price conditions found for unit of measure: " + uom.getUom());
			}
		} catch (Exception exception) {
			throw new RuntimeException("Exception While creating price info from uomCondition : " + exception);
		}

		return priceInfoList;
	}

	/**
	 * A Check if assortmentListIndicator is a flag .i.e. MODI/DIRC or default value which is null
	 * @param assortmentListIndicator MODI/INIT/DIRC Flag
	 * @return if assortmentListIndicator is null
	 */
	private boolean assortIndicatorListCheck(List<PriceEnums.AssortmentListIndicator> assortmentListIndicator) {
		return assortmentListIndicator == null || assortmentListIndicator.isEmpty();
	}

	private boolean isAssortmentListIndicatorToParse(final PriceEnums.AssortmentListIndicator assortmentListIndicator) {
		return assortmentListIndicator == null || assortmentListIndicatorConfig.getAssortmentListIndicator().contains(assortmentListIndicator);
	}

	private boolean isPriceWithPriceInfos(final Price price) {
		return price != null && isPriceHierarchyListWithPriceInfos(price.getPriceHierarchies());
	}

	private boolean isPriceHierarchyListWithPriceInfos(final List<PriceHierarchy> priceHierarchyList) {
		return priceHierarchyList != null && priceHierarchyList.stream().anyMatch(priceHierarchy -> isPriceHierarchyWithPriceInfos(priceHierarchy));
	}

	private boolean isPriceHierarchyWithPriceInfos(final PriceHierarchy priceHierarchy) {
		return priceHierarchy != null && isPriceByUnitOfPriceListWithPriceInfos(priceHierarchy.getPriceByUnitOfPriceList());
	}

	private boolean isPriceByUnitOfPriceListWithPriceInfos(final List<PriceByUnitOfPrice> priceByUnitOfPriceList) {
		return priceByUnitOfPriceList != null && priceByUnitOfPriceList.stream().anyMatch(priceByUnitOfPrice -> isPriceByUnitOfPriceWithPriceInfos(priceByUnitOfPrice));
	}

	private boolean isPriceByUnitOfPriceWithPriceInfos(final PriceByUnitOfPrice priceByUnitOfPrice) {
		return priceByUnitOfPrice != null && !CollectionUtils.isEmpty(priceByUnitOfPrice.getPriceInfoList());
	}

}


