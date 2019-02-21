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
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Component
public class PriceAssembler {
	private final Logger logger = LoggerFactory.getLogger(this.getClass());

	@Autowired
	private PriceHelper priceHelper;

	public PriceAssembler(PriceHelper priceHelper) {
		this.priceHelper = priceHelper;
	}

	public Price returnPriceWithValidDatesArrangedinSequence(final Price newPrice) {
		final List<PriceByUnitOfPrice> priceByUnitOfPriceList = newPrice.getPriceHierarchies().get(0).getPriceByUnitOfPriceList();

		final List<PriceByUnitOfPrice> arrangedPriceByUnitOfPriceList = priceByUnitOfPriceList.stream()
				.map(priceByUnitOfPrice -> arrangeDatesInSequence(priceByUnitOfPrice))
				.collect(Collectors.toList());

		Price updatedPrice = createPrice(newPrice, arrangedPriceByUnitOfPriceList, newPrice.getCreatedTimeStamp());
		return updatedPrice;
	}

	public Price createMergedPriceInfoList(final Price price) {
		List<PriceHierarchy> mergedPriceHierarchies = price.getPriceHierarchies().stream().map(priceHierarchy -> mergePriceHierarchy(priceHierarchy)).collect(Collectors.toList());
		Price mergedPrice = new Price();
		mergedPrice.setCreatedTimeStamp(price.getCreatedTimeStamp());
		mergedPrice.setProductId(price.getProductId());
		mergedPrice.setPriceHierarchies(mergedPriceHierarchies);
		return mergedPrice;
	}

	private PriceHierarchy mergePriceHierarchy(final PriceHierarchy priceHierarchy) {
		List<PriceByUnitOfPrice> mergedPriceByUnitOfPrice = priceHierarchy.getPriceByUnitOfPriceList().stream().map(priceByUnitOfPrice -> mergePriceByUnitOfPrice(priceByUnitOfPrice)).collect(Collectors.toList());
		PriceHierarchy mergedPriceHierarchy = new PriceHierarchy();
		mergedPriceHierarchy.setNodeId(priceHierarchy.getNodeId());
		mergedPriceHierarchy.setLastUpdated(priceHierarchy.getLastUpdated());
		mergedPriceHierarchy.setLevel(priceHierarchy.getLevel());
		mergedPriceHierarchy.setSapSiteCode(priceHierarchy.getSapSiteCode());
		mergedPriceHierarchy.setPriceByUnitOfPriceList(mergedPriceByUnitOfPrice);
		return mergedPriceHierarchy;
	}

	private PriceByUnitOfPrice mergePriceByUnitOfPrice(final PriceByUnitOfPrice priceByUnitOfPrice) {
		List<PriceByCurrency> mergedPriceByCurrency = priceByUnitOfPrice.getPriceByCurrency().stream().map(priceByCurrency -> mergePriceByCurrency(priceByCurrency)).collect(Collectors.toList());
		PriceByUnitOfPrice mergedPriceByUnitOfPrice = new PriceByUnitOfPrice();
		mergedPriceByUnitOfPrice.setActive(priceByUnitOfPrice.isActive());
		mergedPriceByUnitOfPrice.setUnitOfPrice(priceByUnitOfPrice.getUnitOfPrice());
		mergedPriceByUnitOfPrice.setPriceByCurrency(mergedPriceByCurrency);
		return mergedPriceByUnitOfPrice;
	}

	private PriceByCurrency mergePriceByCurrency(final PriceByCurrency priceByCurrency) {
		PriceByCurrency updatedPriceByCurrency = new PriceByCurrency();
		updatedPriceByCurrency.setVkp0PriceInfoList(priceByCurrency.getVkp0PriceInfoList());
		updatedPriceByCurrency.setVka0PriceInfoList(priceByCurrency.getVka0PriceInfoList());
		updatedPriceByCurrency.setCurrency(priceByCurrency.getCurrency());
		List<PriceInfo> tempVkp0List = new ArrayList<>(priceByCurrency.getVkp0PriceInfoList());
		List<PriceInfo> tempVka0List = new ArrayList<>(priceByCurrency.getVka0PriceInfoList());
		List<PriceInfo> mergedPriceInfoList = priceHelper.mergePriceInfo(tempVkp0List, tempVka0List);
		updatedPriceByCurrency.setMergedPriceInfoList(mergedPriceInfoList);
		return updatedPriceByCurrency;
	}

	private PriceByUnitOfPrice arrangeDatesInSequence(final PriceByUnitOfPrice priceByUnitOfPrice) {
		final List<PriceByCurrency> arrangedPriceByCurrency = priceHelper.arrangePriceByCurrencyDatesInSequence(priceByUnitOfPrice.getPriceByCurrency());
		return createPriceByUnitOfPrice(priceByUnitOfPrice, arrangedPriceByCurrency);
	}

	public Price returnPriceWithExistingAndNewDatesMerged(final Price newPrice, final PriceHierarchy existingPriceHierarchy) {

		final List<PriceByUnitOfPrice> newPricesByUnitOfPrice = newPrice.getPriceHierarchies().get(0).getPriceByUnitOfPriceList();
		final List<PriceByUnitOfPrice> updatedPricesByUnitOfPrice = new ArrayList<>();
		EnumSet.allOf(PriceEnums.UnitOfPrice.class).forEach(unitOfPrice -> {
			final Optional<PriceByUnitOfPrice> existingPriceByUnitOfPrice = filterUnitOfPriceList(unitOfPrice, existingPriceHierarchy.getPriceByUnitOfPriceList());
			final Optional<PriceByUnitOfPrice> newPriceByUnitOfPrice = filterUnitOfPriceList(unitOfPrice, newPricesByUnitOfPrice);
			if (existingPriceByUnitOfPrice.isPresent()) {
				if (newPriceByUnitOfPrice.isPresent()) {
					List<PriceByCurrency> updatedPriceByCurrencyList = priceHelper.splitAndMergePriceByCurrencyDates(existingPriceByUnitOfPrice.get().getPriceByCurrency(), newPriceByUnitOfPrice.get().getPriceByCurrency());
					PriceByUnitOfPrice updatedPriceByUnitOfPrice = createPriceByUnitOfPrice(existingPriceByUnitOfPrice.get(), updatedPriceByCurrencyList, newPriceByUnitOfPrice.get().isActive());
					updatedPricesByUnitOfPrice.add(updatedPriceByUnitOfPrice);
				} else {
					Optional<PriceByUnitOfPrice> newActiveUnitOfPriceFromIncomingRequest = newPricesByUnitOfPrice.stream().filter(priceByUnitOfPrice -> priceByUnitOfPrice.isActive()).findAny();
					if (newActiveUnitOfPriceFromIncomingRequest.isPresent()) {
						existingPriceByUnitOfPrice.get().setActive(false);
					}
					updatedPricesByUnitOfPrice.add(existingPriceByUnitOfPrice.get());
				}
			} else {
				if (newPriceByUnitOfPrice.isPresent()) {
					updatedPricesByUnitOfPrice.add(newPriceByUnitOfPrice.get());
				}
			}
		});

		Price updatedPrice = createPrice(newPrice, updatedPricesByUnitOfPrice, newPrice.getCreatedTimeStamp());
		return updatedPrice;
	}

	private PriceByUnitOfPrice splitAndMergeDates(final PriceByUnitOfPrice existingPriceByUnitOfPrice, final List<PriceByUnitOfPrice> newPricesByUnitOfPrice) {
		final Optional<PriceByUnitOfPrice> newPriceByUnitOfPrice = filterUnitOfPriceList(existingPriceByUnitOfPrice.getUnitOfPrice(), newPricesByUnitOfPrice);
		List<PriceByCurrency> updatedPriceByCurrencyList;
		if (newPriceByUnitOfPrice.isPresent()) {
			updatedPriceByCurrencyList = priceHelper.splitAndMergePriceByCurrencyDates(existingPriceByUnitOfPrice.getPriceByCurrency(), newPriceByUnitOfPrice.get().getPriceByCurrency());
			return createPriceByUnitOfPrice(existingPriceByUnitOfPrice, updatedPriceByCurrencyList);
		} else {
			logger.warn("More than one price by unit of price found for price creation");
			PriceByUnitOfPrice priceByUnitOfPrice = newPricesByUnitOfPrice.get(0);
			updatedPriceByCurrencyList = priceByUnitOfPrice.getPriceByCurrency();
			return createPriceByUnitOfPrice(priceByUnitOfPrice, updatedPriceByCurrencyList);
		}
	}

	private PriceByUnitOfPrice createPriceByUnitOfPrice(final PriceByUnitOfPrice priceByUnitOfPrice, final List<PriceByCurrency> updatedPriceByCurrencyList) {
		final PriceByUnitOfPrice updatedPriceByUnitOfPrice = new PriceByUnitOfPrice();
		updatedPriceByUnitOfPrice.setUnitOfPrice(priceByUnitOfPrice.getUnitOfPrice());
		updatedPriceByUnitOfPrice.setActive(priceByUnitOfPrice.isActive());
		updatedPriceByUnitOfPrice.setPriceByCurrency(updatedPriceByCurrencyList);

		return updatedPriceByUnitOfPrice;
	}

	private PriceByUnitOfPrice createPriceByUnitOfPrice(final PriceByUnitOfPrice priceByUnitOfPrice, final List<PriceByCurrency> updatedPriceByCurrencyList, boolean active) {
		final PriceByUnitOfPrice updatedPriceByUnitOfPrice = new PriceByUnitOfPrice();
		updatedPriceByUnitOfPrice.setUnitOfPrice(priceByUnitOfPrice.getUnitOfPrice());
		updatedPriceByUnitOfPrice.setActive(active);
		updatedPriceByUnitOfPrice.setPriceByCurrency(updatedPriceByCurrencyList);

		return updatedPriceByUnitOfPrice;
	}

	public Optional<PriceByUnitOfPrice> filterUnitOfPriceList(final PriceEnums.UnitOfPrice unitOfPrice, final List<PriceByUnitOfPrice> priceByUnitOfPriceList) {
		final List<PriceByUnitOfPrice> filterResultList = priceByUnitOfPriceList.stream()
				.filter(priceByUnitOfPrice -> priceByUnitOfPrice.getUnitOfPrice().equals(unitOfPrice))
				.collect(Collectors.toList());

		Optional<PriceByUnitOfPrice> filterResult = Optional.empty();

		if (filterResultList.size() > 0) {
			if (filterResultList.size() > 1) {
				logger.warn("More than one price by unit of price found for price creation");
			}
			filterResult = Optional.of(filterResultList.get(0));
		}

		return filterResult;
	}

	public Price createPrice(final Price newPrice, List<PriceByUnitOfPrice> priceByUnitOfPriceList, final Instant createdTimestamp) {
		Price price = new Price();
		price.setCreatedTimeStamp(createdTimestamp);
		price.setProductId(newPrice.getProductId());
		price.setPriceHierarchies(createPriceHierarchy(priceByUnitOfPriceList, newPrice.getPriceHierarchies().get(0)));
		return price;
	}

	private List<PriceHierarchy> createPriceHierarchy(List<PriceByUnitOfPrice> priceByUnitOfPriceList, final PriceHierarchy newPriceHierarchy) {
		List<PriceHierarchy> priceHierarchies = new ArrayList<>();
		PriceHierarchy priceHierarchy = new PriceHierarchy();
		priceHierarchy.setNodeId(newPriceHierarchy.getNodeId());
		priceHierarchy.setLevel(newPriceHierarchy.getLevel());
		priceHierarchy.setSapSiteCode(newPriceHierarchy.getSapSiteCode());
		priceHierarchy.setLastUpdated(newPriceHierarchy.getLastUpdated());
		priceHierarchy.setPriceByUnitOfPriceList(priceByUnitOfPriceList);
		priceHierarchies.add(priceHierarchy);
		return priceHierarchies;
	}

}
