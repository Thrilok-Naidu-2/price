package com.marksandspencer.extractor.component;

import com.marksandspencer.extractor.domain.persistence.Price;
import com.marksandspencer.extractor.domain.persistence.PriceByCurrency;
import com.marksandspencer.extractor.domain.persistence.PriceByUnitOfPrice;
import com.marksandspencer.extractor.domain.persistence.PriceEnums;
import com.marksandspencer.extractor.domain.persistence.PriceHierarchy;
import com.marksandspencer.extractor.domain.persistence.PriceInfo;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Component
public class PriceAssembler {
	private final Logger logger = LoggerFactory.getLogger(this.getClass());

	@Autowired
	private PriceHelper priceHelper;

	public Price returnPriceWithValidDatesArrangedinSequence(final Price newPrice, final String messageId) {
		//	setOldValidFromDateToMessageCreatedTimestamp(newPrice);
		final List<PriceByUnitOfPrice> priceByUnitOfPriceList = newPrice.getPriceHierarchies().get(0).getPriceByUnitOfPriceList();

		final List<PriceByUnitOfPrice> arrangedPriceByUnitOfPriceList = priceByUnitOfPriceList.stream()
				.map(priceByUnitOfPrice -> arrangeDatesInSequence(priceByUnitOfPrice))
				.collect(Collectors.toList());

		Price updatedPrice = createPrice(newPrice, arrangedPriceByUnitOfPriceList, messageId);
		return updatedPrice;
	}

	public Price createMergedPriceInfoList(final Price price) {

		List<PriceHierarchy> mergedPriceHierarchies = price.getPriceHierarchies().stream().map(priceHierarchy -> mergerPriceHierarchy(priceHierarchy)).collect(Collectors.toList());
		Price mergedPrice = new Price();
		mergedPrice.setCreatedTimeStamp(price.getCreatedTimeStamp());
		mergedPrice.setProductId(price.getProductId());
		mergedPrice.setPriceHierarchies(mergedPriceHierarchies);
		return mergedPrice;
	}

	private PriceHierarchy mergerPriceHierarchy(final PriceHierarchy priceHierarchy) {
		List<PriceByUnitOfPrice> mergedPriceByUnitOfPrice = priceHierarchy.getPriceByUnitOfPriceList().stream().map(priceByUnitOfPrice -> mergePriceByUnitOfPrice(priceByUnitOfPrice)).collect(Collectors.toList());
		PriceHierarchy mergedPriceHierarchy = new PriceHierarchy();
		mergedPriceHierarchy.setNodeId(priceHierarchy.getNodeId());
		mergedPriceHierarchy.setLevel(priceHierarchy.getLevel());
		mergedPriceHierarchy.setPriceByUnitOfPriceList(mergedPriceByUnitOfPrice);
		return mergedPriceHierarchy;
	}

	private PriceByUnitOfPrice mergePriceByUnitOfPrice(final PriceByUnitOfPrice priceByUnitOfPrice) {
		List<PriceByCurrency> mergedPriceByCurrency =  priceByUnitOfPrice.getPriceByCurrency().stream().map(priceByCurrency -> mergePriceByCurrency(priceByCurrency)).collect(Collectors.toList());
		PriceByUnitOfPrice mergedPriceByUnitOfPrice = new PriceByUnitOfPrice();
		mergedPriceByUnitOfPrice.setActive(priceByUnitOfPrice.isActive());
		mergedPriceByUnitOfPrice.setUnitOfPrice(priceByUnitOfPrice.getUnitOfPrice());
		mergedPriceByUnitOfPrice.setPriceByCurrency(mergedPriceByCurrency);
		return  mergedPriceByUnitOfPrice;
	}

	private PriceByCurrency mergePriceByCurrency(final PriceByCurrency priceByCurrency) {
		PriceByCurrency updatedPriceByCurrency = new PriceByCurrency();
		updatedPriceByCurrency.setVkp0PriceInfoList(priceByCurrency.getVkp0PriceInfoList());
		updatedPriceByCurrency.setVka0PriceInfoList(priceByCurrency.getVka0PriceInfoList());
		updatedPriceByCurrency.setCurrency(priceByCurrency.getCurrency());

		List<PriceInfo> mergedPriceInfoList = new ArrayList<>();
		mergedPriceInfoList.addAll(priceByCurrency.getVkp0PriceInfoList());
		mergedPriceInfoList.addAll(priceByCurrency.getVka0PriceInfoList());
		updatedPriceByCurrency.setMergedPriceInfoList(mergedPriceInfoList);
		return updatedPriceByCurrency;
	}

	private PriceByUnitOfPrice arrangeDatesInSequence(final PriceByUnitOfPrice priceByUnitOfPrice) {
		final List<PriceByCurrency> arrangedPriceByCurrency = priceHelper.arrangePriceByCurrencyDatesInSequence(priceByUnitOfPrice.getPriceByCurrency());
		return createPriceByUnitOfPrice(priceByUnitOfPrice, arrangedPriceByCurrency);
	}

//	private PriceInfo getFirstPriceInfo(final PriceByUnitOfPrice priceByUnitOfPrice) {
//		// temporary information for prices presumably empty due to multicurrency fix
////		if (priceByUnitOfPrice.getPriceInfoList() == null || priceByUnitOfPrice.getPriceInfoList().size() == 0) {
////			throw new RuntimeException("Price info list is empty");
////		}
//		return priceByUnitOfPrice.getPriceByCurrency().get(0).getPriceInfoList().get(0);
//	}

//	private boolean isPriceInfoWithInaccurateValidFrom(final PriceInfo priceInfo, final LocalDate messageCreatedDate) {
//		return priceInfo.getValidFrom().isBefore(messageCreatedDate) && priceInfo.getValidTo().isAfter(messageCreatedDate);
//	}

	public Price returnPriceWithExistingAndNewDatesMerged(final Price newPrice, final Instant existingTimestamp, final PriceHierarchy existingPriceHierarchy, final String messageId) {
		//setOldValidFromDateToMessageCreatedTimestamp(newPrice);
		//	setOldValidFromDateToMessageCreatedTimestamp(existingTimestamp, existingPriceHierarchy);

		final List<PriceByUnitOfPrice> newPricesByUnitOfPrice = newPrice.getPriceHierarchies().get(0).getPriceByUnitOfPriceList();

		final List<PriceByUnitOfPrice> updatedPricesByUnitOfPrice = existingPriceHierarchy.getPriceByUnitOfPriceList().stream()
				.map(priceByUnitOfPrice -> splitAndMergeDates(priceByUnitOfPrice, newPricesByUnitOfPrice))
				.collect(Collectors.toList());

		Price updatedPrice = createPrice(newPrice, updatedPricesByUnitOfPrice, messageId);
		return updatedPrice;
	}

//	private void setOldValidFromDateToMessageCreatedTimestamp(final Price price) {
//		setOldValidFromDateToMessageCreatedTimestamp(price.getCreatedTimeStamp(), price.getPriceHierarchies().get(0));
//	}

//	private void setOldValidFromDateToMessageCreatedTimestamp(final Instant timestamp, final PriceHierarchy priceHierarchy) {
//		final LocalDate createdTimeStamp = convertInstantToLocalDate(timestamp);
//
//		priceHierarchy.getPriceByUnitOfPriceList().stream()
//				.map(this::getFirstPriceInfo)
//				.filter(priceInfo -> isPriceInfoWithInaccurateValidFrom(priceInfo, createdTimeStamp))
//				.forEach(priceInfo -> priceInfo.setValidFrom(createdTimeStamp));
//	}

	private PriceByUnitOfPrice splitAndMergeDates(final PriceByUnitOfPrice existingPriceByUnitOfPrice, final List<PriceByUnitOfPrice> newPricesByUnitOfPrice) {
		final PriceByUnitOfPrice newPriceByUnitOfPrice = filterUnitOfPriceList(existingPriceByUnitOfPrice.getUnitOfPrice(), newPricesByUnitOfPrice);

		final List<PriceByCurrency> updatedPriceByCurrencyList = priceHelper.splitAndMergePriceByCurrencyDates(existingPriceByUnitOfPrice.getPriceByCurrency(), newPriceByUnitOfPrice.getPriceByCurrency());

		return createPriceByUnitOfPrice(existingPriceByUnitOfPrice, updatedPriceByCurrencyList);
	}

	private PriceByUnitOfPrice createPriceByUnitOfPrice(final PriceByUnitOfPrice existingPriceByUnitOfPrice, final List<PriceByCurrency> updatedPriceByCurrencyList) {
		final PriceByUnitOfPrice priceByUnitOfPrice = new PriceByUnitOfPrice();
		priceByUnitOfPrice.setUnitOfPrice(existingPriceByUnitOfPrice.getUnitOfPrice());
		priceByUnitOfPrice.setActive(existingPriceByUnitOfPrice.isActive());
		priceByUnitOfPrice.setPriceByCurrency(updatedPriceByCurrencyList);

		return priceByUnitOfPrice;
	}

	private PriceByUnitOfPrice filterUnitOfPriceList(final PriceEnums.UnitOfPrice unitOfPrice, final List<PriceByUnitOfPrice> priceByUnitOfPriceList) {
		final List<PriceByUnitOfPrice> filterResultList = priceByUnitOfPriceList.stream()
				.filter(priceByUnitOfPrice -> priceByUnitOfPrice.getUnitOfPrice().equals(unitOfPrice))
				.collect(Collectors.toList());

		PriceByUnitOfPrice filterResult = null;

		if (filterResultList.size() > 0) {
			if (filterResultList.size() > 1) {
				logger.warn("More than one price by unit of price found for price creation");
			}
			filterResult = filterResultList.get(0);
		}

		return filterResult;
	}

	private Price createPrice(final Price newPrice, List<PriceByUnitOfPrice> priceByUnitOfPriceList, final String messageId) {
		Price price = new Price();
		price.setCreatedTimeStamp(newPrice.getCreatedTimeStamp());
		price.setProductId(newPrice.getProductId());

		final List<PriceByUnitOfPrice> updatedPriceByUnitOfPriceList = new ArrayList<>();

		for (PriceByUnitOfPrice priceByUnitOfPrice : priceByUnitOfPriceList) {
			final List<PriceByCurrency> priceByCurrencyList = new ArrayList<>();
			for (PriceByCurrency priceByCurrency : priceByUnitOfPrice.getPriceByCurrency()) {
				final List<PriceInfo> updatedVkp0PriceInfoList = new ArrayList<>();
				final List<PriceInfo> updatedVka0PriceInfoList = new ArrayList<>();

				for (PriceInfo priceInfo : priceByCurrency.getVkp0PriceInfoList()) {
					priceInfo.setLastUpdated(price.getCreatedTimeStamp());
					priceInfo.setMessageId(messageId);
					updatedVkp0PriceInfoList.add(priceInfo);
				}
				priceByCurrency.setVkp0PriceInfoList(updatedVkp0PriceInfoList);

				for (PriceInfo priceInfo : priceByCurrency.getVka0PriceInfoList()) {
					priceInfo.setLastUpdated(price.getCreatedTimeStamp());
					priceInfo.setMessageId(messageId);
					updatedVka0PriceInfoList.add(priceInfo);
				}

				priceByCurrency.setVka0PriceInfoList(updatedVka0PriceInfoList);

				priceByCurrencyList.add(priceByCurrency);
			}
			priceByUnitOfPrice.setPriceByCurrency(priceByCurrencyList);
			updatedPriceByUnitOfPriceList.add(priceByUnitOfPrice);
		}
		price.setPriceHierarchies(createPriceHierarchy(updatedPriceByUnitOfPriceList, newPrice.getPriceHierarchies().get(0)));
		return price;
	}

	private List<PriceHierarchy> createPriceHierarchy(List<PriceByUnitOfPrice> priceByUnitOfPriceList, final PriceHierarchy newPriceHierarchy) {
		List<PriceHierarchy> priceHierarchies = new ArrayList<>();
		PriceHierarchy priceHierarchy = new PriceHierarchy();
		priceHierarchy.setNodeId(newPriceHierarchy.getNodeId());
		priceHierarchy.setLevel(newPriceHierarchy.getLevel());
		priceHierarchy.setPriceByUnitOfPriceList(priceByUnitOfPriceList);
		priceHierarchies.add(priceHierarchy);
		return priceHierarchies;
	}

	private LocalDate convertInstantToLocalDate(Instant instant) {
		LocalDate localDate = LocalDateTime.ofInstant(instant, ZoneOffset.UTC).toLocalDate();
		return localDate;
	}

}
