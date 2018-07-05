package com.marksandspencer.extractor.processor;

import com.marksandspencer.extractor.component.PriceHelper;
import com.marksandspencer.extractor.domain.persistence.Price;
import com.marksandspencer.extractor.domain.persistence.PriceByUnitOfPrice;
import com.marksandspencer.extractor.domain.persistence.PriceHierarchy;
import com.marksandspencer.extractor.domain.persistence.PriceInfo;
import org.jboss.logging.MDC;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;

import java.time.temporal.ChronoUnit;
import java.util.List;

public abstract class AbstractPriceUpdateProcessor {

	public static final String EMPTY_STRING = " ";

	public static final String NON_CONTIGUOUS_PRICES_FOUND = "Non contiguous prices found ";

	public static final String OVERLAPPING_PRICES_FOUND = "Overlapping prices found ";

	public static final String PRICE_INFO = " PriceInfo :";

	private final Logger logger = LoggerFactory.getLogger(this.getClass());

	@Autowired
	PriceHelper priceHelper;

	public void processPriceList(List<Price> priceList, String messageId, String topic, String offset) {
		final int priceSize = (priceList != null ? priceList.size() : 0);

		logger.info(priceSize + " prices found.");

		if (priceSize > 0) {
			logger.info("Now attempting to save all " + priceSize + " prices found");
			int index = 1;
			for (Price price : priceList) {
				MDC.put("productID", price.getProductId());
				logger.info("Storing Price " + index + " of " + priceSize + " prices found.");
				validatePrices(price);
				processLatestPrices(price, messageId, topic, offset);
				index++;
			}
		}
	}

	private void validatePrices(Price price) {
		price.getPriceHierarchies().stream().forEach(priceHierarchy -> checkForNonContiguousPriceHierarchy(priceHierarchy));
	}

	private void checkForNonContiguousPriceHierarchy(PriceHierarchy priceHierarchy) {

		priceHierarchy.getPriceByUnitOfPriceList().stream().forEach(priceByUnitOfPrice -> checkForNonContiguousPriceByUnitOfPrice(priceByUnitOfPrice));
	}

	private void checkForNonContiguousPriceByUnitOfPrice(PriceByUnitOfPrice priceByUnitOfPrice) {

		priceByUnitOfPrice.getPriceByCurrency().stream().forEach(priceByCurrency ->
		{
			priceHelper.sortList(priceByCurrency.getVkp0PriceInfoList());
			priceHelper.sortList(priceByCurrency.getVka0PriceInfoList());
			checkForNonContiguousDates(priceByCurrency.getVkp0PriceInfoList());
			checkForOverlappingDates(priceByCurrency.getVkp0PriceInfoList());
			checkForOverlappingDates(priceByCurrency.getVka0PriceInfoList());
		});

	}

	private void checkForNonContiguousDates(List<PriceInfo> priceInfoList) {
		for (int i = 0; i < priceInfoList.size() - 1; i++) {
			PriceInfo pastPriceInfo = priceInfoList.get(i);
			PriceInfo priceInfo = priceInfoList.get(i + 1);
			if (!pastPriceInfo.getValidTo().plus(1, ChronoUnit.DAYS).equals(priceInfo.getValidFrom())) {
				logger.warn(NON_CONTIGUOUS_PRICES_FOUND + pastPriceInfo.getConditionTypeSap() + PRICE_INFO + pastPriceInfo.getValidFrom()
						+ EMPTY_STRING + pastPriceInfo.getValidTo() + EMPTY_STRING + priceInfo.getConditionTypeSap() + " PriceInfo :" +
						priceInfo.getValidFrom() + EMPTY_STRING + priceInfo.getValidTo());
			}
		}
	}

	private void checkForOverlappingDates(List<PriceInfo> priceInfoList) {
		for (int i = 0; i < priceInfoList.size() - 1; i++) {
			PriceInfo pastPriceInfo = priceInfoList.get(i);
			for (int j = i + 1; j <= priceInfoList.size() - 1; j++) {
				PriceInfo priceInfo = priceInfoList.get(j);
				if (!isNotOverlapping(pastPriceInfo, priceInfo)) {
					logger.warn(OVERLAPPING_PRICES_FOUND + pastPriceInfo.getConditionTypeSap() + " PriceInfo :" + pastPriceInfo.getValidFrom() +
							EMPTY_STRING + pastPriceInfo.getValidTo() + EMPTY_STRING + priceInfo.getConditionTypeSap() +
							" PriceInfo :" + priceInfo.getValidFrom() + EMPTY_STRING + priceInfo.getValidTo());
				}
			}
		}
	}

	private boolean isNotOverlapping(final PriceInfo pastPriceInfo, final PriceInfo priceInfo) {
		return priceInfo.getValidFrom().isAfter(pastPriceInfo.getValidFrom()) && priceInfo.getValidFrom().isAfter(pastPriceInfo.getValidTo());
	}

	abstract void processLatestPrices(final Price newPrice, String messageId, String topic, String offset);

}
