package com.marksandspencer.extractor.processor;

import com.marksandspencer.extractor.component.OutOfSequencePriceArranger;
import com.marksandspencer.extractor.component.PriceArranger;
import com.marksandspencer.extractor.component.PriceAssembler;
import com.marksandspencer.extractor.component.PriceHelper;
import com.marksandspencer.extractor.domain.persistence.Price;
import com.marksandspencer.extractor.domain.persistence.PriceByCurrency;
import com.marksandspencer.extractor.domain.persistence.PriceByUnitOfPrice;
import com.marksandspencer.extractor.domain.persistence.PriceEnums;
import com.marksandspencer.extractor.domain.persistence.PriceHierarchy;
import com.marksandspencer.extractor.domain.persistence.PriceInfo;
import com.marksandspencer.extractor.domain.persistence.ReconciliationData;
import com.marksandspencer.extractor.repository.PriceRepository;
import com.marksandspencer.extractor.repository.impl.PriceRepositoryImpl;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Component
public class OutOfSequencePriceProcessor {

	private final Logger logger = LoggerFactory.getLogger(this.getClass());

	@Autowired
	private PriceHelper priceHelper;

	@Autowired
	private PriceArranger priceArranger;

	@Autowired
	private PriceRepositoryImpl priceRepositoryImpl;

	@Autowired
	private PriceRepository priceRepository;

	@Autowired
	private PriceAssembler priceAssembler;

	@Autowired
	private OutOfSequencePriceArranger outOfSequencePriceArranger;

	public void processPrice(final Price existingPrice, Price newPrice, ReconciliationData reconciliationData) {

		Price updatedNewPrice = priceAssembler.returnPriceWithValidDatesArrangedinSequence(newPrice);

		updateExistingPrice(updatedNewPrice, existingPrice, reconciliationData);
	}

	private void updateExistingPrice(final Price updatedNewPrice, final Price existingPrice, final ReconciliationData reconciliationData) {
		List<PriceHierarchy> priceHierarchies = priceHelper.filterExistingPriceByNodeId(existingPrice, updatedNewPrice);
		if (priceHierarchies.size() > 0) {
			Price priceWithMergedDates = returnPriceWithExistingAndNewDatesMerged(updatedNewPrice, priceHierarchies.get(0), reconciliationData, existingPrice.getCreatedTimeStamp());

			if (priceWithMergedDates != null) {
				Price mergedPriceInfoPrice = priceAssembler.createMergedPriceInfoList(priceWithMergedDates);
				priceRepositoryImpl.removePriceHierarchy(updatedNewPrice.getProductId(), priceHierarchies.get(0).getNodeId());
				priceRepositoryImpl.updateHierarchy(mergedPriceInfoPrice);
			}
		} else {
			updatedNewPrice.setCreatedTimeStamp(existingPrice.getCreatedTimeStamp());
			Price mergedPrice = priceAssembler.createMergedPriceInfoList(updatedNewPrice);
			priceRepositoryImpl.updateHierarchy(mergedPrice);
		}
		logger.info("Price Updated Successfully");
	}

	private Price returnPriceWithExistingAndNewDatesMerged(final Price newPrice, final PriceHierarchy existingPriceHierarchy, final ReconciliationData reconciliationData, final Instant createdTimestamp) {
		final List<PriceByUnitOfPrice> newPricesByUnitOfPrice = newPrice.getPriceHierarchies().get(0).getPriceByUnitOfPriceList();
		List<PriceByUnitOfPrice> existingPricesByUnitOfPrice = existingPriceHierarchy.getPriceByUnitOfPriceList();
		final List<PriceByUnitOfPrice> updatedPricesByUnitOfPrice = new ArrayList<>();

		final PriceEnums.UnitOfPrice activeUnitOfPrice = priceAssembler.getActiveUnitOfPrice(existingPricesByUnitOfPrice);
		EnumSet.allOf(PriceEnums.UnitOfPrice.class).forEach(unitOfPrice -> {
			final Optional<PriceByUnitOfPrice> existingPriceByUnitOfPrice = priceAssembler.filterUnitOfPriceList(unitOfPrice, existingPricesByUnitOfPrice);
			final Optional<PriceByUnitOfPrice> newPriceByUnitOfPrice = priceAssembler.filterUnitOfPriceList(unitOfPrice, newPricesByUnitOfPrice);
			PriceByUnitOfPrice updatedPriceByUnitOfPrice = updateMatchingUnitOfPrice(activeUnitOfPrice, newPriceByUnitOfPrice, existingPriceByUnitOfPrice, reconciliationData, createdTimestamp);
			if (null != updatedPriceByUnitOfPrice) {
				updatedPricesByUnitOfPrice.add(updatedPriceByUnitOfPrice);
			}
		});
			Price updatedPrice = null;
		//Price updatedPrice = priceAssembler.createPrice(newPrice, updatedPricesByUnitOfPrice, newPrice.getCreatedTimeStamp());
//		return updatedPrice
			if (updatedPricesByUnitOfPrice.size() > 0) {
				updatedPrice = priceAssembler.createPrice(newPrice, updatedPricesByUnitOfPrice, createdTimestamp);
				updatedPrice.getPriceHierarchies().get(0).setLastUpdated(existingPriceHierarchy.getLastUpdated());
			}

		return updatedPrice;
	}

	private PriceByUnitOfPrice updateMatchingUnitOfPrice(PriceEnums.UnitOfPrice activeUoM, Optional<PriceByUnitOfPrice> existingPriceByUnitOfPrice, Optional<PriceByUnitOfPrice> newPriceByUnitOfPrice, ReconciliationData reconciliationData, Instant createdTimestamp) {
		PriceByUnitOfPrice updatedPriceByUnitOfPrice = null;
		if (existingPriceByUnitOfPrice.isPresent()) {
			PriceByUnitOfPrice existingPriceByUnitOfPriceInstance = existingPriceByUnitOfPrice.get();
			if (activeUoM != null) {
				existingPriceByUnitOfPriceInstance.setActive(existingPriceByUnitOfPriceInstance.getUnitOfPrice() == activeUoM);
			}
			if (newPriceByUnitOfPrice.isPresent()) {
				List<PriceByCurrency> mergedPriceByCurrencyList = splitAndMergePriceByCurrencyDates(existingPriceByUnitOfPriceInstance.getPriceByCurrency(), newPriceByUnitOfPrice.get().getPriceByCurrency(), reconciliationData, createdTimestamp);
				updatedPriceByUnitOfPrice  = createPriceByUnitOfPrice(existingPriceByUnitOfPriceInstance, mergedPriceByCurrencyList);
			} else {
				updatedPriceByUnitOfPrice = existingPriceByUnitOfPriceInstance;
			}
		} else if (newPriceByUnitOfPrice.isPresent()) {
			updatedPriceByUnitOfPrice = newPriceByUnitOfPrice.get();
		}
		return updatedPriceByUnitOfPrice;
	}


//	private Price returnPriceWithExistingAndNewDatesMerged(final Price newPrice, final PriceHierarchy existingPriceHierarchy, final ReconciliationData reconciliationData, final Instant createdTimestamp) {
//		final List<PriceByUnitOfPrice> newPricesByUnitOfPrice = newPrice.getPriceHierarchies().get(0).getPriceByUnitOfPriceList();
//		final List<PriceByUnitOfPrice> updatedPricesByUnitOfPrice = existingPriceHierarchy.getPriceByUnitOfPriceList().stream()
//				.map(priceByUnitOfPrice -> splitAndMergeDates(priceByUnitOfPrice, newPricesByUnitOfPrice, reconciliationData))
//				.collect(Collectors.toList());
//
//
//		Price updatedPrice = null;
//		if (updatedPricesByUnitOfPrice.size() > 0) {
//			updatedPrice = priceAssembler.createPrice(newPrice, updatedPricesByUnitOfPrice, createdTimestamp);
//			updatedPrice.getPriceHierarchies().get(0).setLastUpdated(existingPriceHierarchy.getLastUpdated());
//		}
//		return updatedPrice;
//	}

	public List<PriceByCurrency> splitAndMergePriceByCurrencyDates(final List<PriceByCurrency> existingPriceByCurrencyList, final List<PriceByCurrency> newPriceByCurrencyList, ReconciliationData reconciliationData, Instant createdTimestamp) {
		List<PriceByCurrency> mergedCurrenciesList = new ArrayList<>();
		boolean isDifferentCurrencyType = true;
		String currency = "";
		for (final PriceByCurrency existingPriceByCurrency : existingPriceByCurrencyList) {
			final PriceByCurrency newPriceByCurrency = newPriceByCurrencyList.stream().filter(priceByCurrency -> priceByCurrency.getCurrency().equals(existingPriceByCurrency.getCurrency())).findFirst().orElse(null);
			if (newPriceByCurrency != null) {
				isDifferentCurrencyType = false;
			} else {
				currency = newPriceByCurrencyList.stream().filter(priceByCurrency -> !priceByCurrency.getCurrency().equals(existingPriceByCurrency.getCurrency())).findFirst().toString();
			}

			final List<PriceByCurrency> newPricesWithExistingCurrencies = newPriceByCurrencyList.stream().filter(priceByCurrency ->  isCurrencyInList(priceByCurrency.getCurrency(), existingPriceByCurrencyList)).collect(Collectors.toList());
			final List<PriceByCurrency> newPricesWithoutExistingCurrencies = newPriceByCurrencyList.stream().filter(priceByCurrency1 ->  !isCurrencyInList(priceByCurrency1.getCurrency(), existingPriceByCurrencyList)).collect(Collectors.toList());
			final List<PriceByCurrency> existingPricesWithoutNewCurrencies = existingPriceByCurrencyList.stream().filter(existingPriceByCurrency1 ->  !isCurrencyInList(existingPriceByCurrency1.getCurrency(), newPriceByCurrencyList)).collect(Collectors.toList());

			mergedCurrenciesList = mergePriceByCurrencyLists(newPricesWithExistingCurrencies, existingPriceByCurrencyList, reconciliationData, createdTimestamp);
			mergedCurrenciesList.addAll(newPricesWithoutExistingCurrencies);
			mergedCurrenciesList.addAll(existingPricesWithoutNewCurrencies);

		}
		if (isDifferentCurrencyType) {
			MDC.put("currency", currency);
			if (null != newPriceByCurrencyList && newPriceByCurrencyList.size() > 0 && null != newPriceByCurrencyList.get(0).getMergedPriceInfoList() && newPriceByCurrencyList.get(0).getMergedPriceInfoList().size() > 0) {
				MDC.put("createdTime", "" + newPriceByCurrencyList.get(0).getMergedPriceInfoList().get(0).getReconciliationData().getLastUpdated());
			}
			logger.warn("Prices with currency type different from the existing currency type found");
			MDC.remove("currency");
			MDC.remove("createdTime");
		}
		return mergedCurrenciesList;
	}

	private List<PriceByCurrency> mergePriceByCurrencyLists(List<PriceByCurrency> newPriceByCurrencyList, List<PriceByCurrency> existingPriceByCurrencyList, ReconciliationData reconciliationData, Instant createdTimestamp) {

		List<PriceByCurrency> pricesByCurrencyList = new ArrayList<>();
		for (PriceByCurrency newPriceByCurrency : newPriceByCurrencyList) {
			PriceByCurrency existingPriceByCurrency = searchExistingPriceForNewCurrency(newPriceByCurrency.getCurrency(), existingPriceByCurrencyList);
			List<PriceInfo> updatedVkp0Dates = outOfSequencePriceArranger.mergePriceInfoLists(existingPriceByCurrency.getVkp0PriceInfoList(), newPriceByCurrency.getVkp0PriceInfoList(),  reconciliationData);
			List<PriceInfo> vka0PriceInfo1 = newPriceByCurrency.getVka0PriceInfoList();
			List<PriceInfo> vka0PriceInfo2 = existingPriceByCurrency.getVka0PriceInfoList();
			List<PriceInfo> updatedVka0Dates = outOfSequencePriceArranger.mergeVka0PriceInfoLists(vka0PriceInfo2, vka0PriceInfo1, createdTimestamp);

//			List<PriceInfo> updatedVka0Dates = outOfSequencePriceArranger.mergeVka0PriceInfoLists(newPriceByCurrency.getVka0PriceInfoList(), existingPriceByCurrency.getVka0PriceInfoList(), createdTimestamp);
			newPriceByCurrency.setVkp0PriceInfoList(updatedVkp0Dates);
			newPriceByCurrency.setVka0PriceInfoList(updatedVka0Dates);
			pricesByCurrencyList.add(newPriceByCurrency);
		}
		return pricesByCurrencyList;
	}

//	private List<PriceByCurrency> mergePriceByCurrencyLists(List<PriceByCurrency> newPriceByCurrencyList, List<PriceByCurrency> existingPriceByCurrencyList, ReconciliationData reconciliationData) {
//
//		List<PriceByCurrency> pricesByCurrencyList = new ArrayList<>();
//		for (PriceByCurrency newPriceByCurrency : newPriceByCurrencyList) {
//			PriceByCurrency existingPriceByCurrency = searchExistingPriceForNewCurrency(newPriceByCurrency.getCurrency(), existingPriceByCurrencyList);
//			List<PriceInfo> updatedVkp0Dates = adjustLayerForOutOfSequencePrices(reconciliationData, existingPriceByCurrency.getVkp0PriceInfoList(), newPriceByCurrency.getVkp0PriceInfoList(), true);
//			List<PriceInfo> updatedVka0Dates = adjustLayerForOutOfSequencePrices(reconciliationData, existingPriceByCurrency.getVka0PriceInfoList(), newPriceByCurrency.getVka0PriceInfoList(), false);
//			newPriceByCurrency.setVkp0PriceInfoList(updatedVkp0Dates);
//			newPriceByCurrency.setVka0PriceInfoList(updatedVka0Dates);
//			pricesByCurrencyList.add(newPriceByCurrency);
//		}
//		return pricesByCurrencyList;
//	}

	private PriceByCurrency searchExistingPriceForNewCurrency(String newCurrency, List<PriceByCurrency> existingPriceInfoList) {
		return existingPriceInfoList.stream().filter(existingPriceByCurrency -> existingPriceByCurrency.getCurrency().equals(newCurrency)).findFirst().get();

	}

	private boolean isCurrencyInList(String newCurrency, List<PriceByCurrency> existingPriceInfoList) {
		return existingPriceInfoList.stream().filter(existingPriceByCurrency -> existingPriceByCurrency.getCurrency().equals(newCurrency)).findFirst().isPresent();

	}

//	private List<PriceInfo> adjustLayerForOutOfSequencePrices(final ReconciliationData reconciliationData, final List<PriceInfo> existingPriceInfoList, final List<PriceInfo> newPriceInfoList, final boolean shouldMergePricesIntoFuture) {
//
//		List<PriceInfo> pastDatesList = new ArrayList<>();
//		List<PriceInfo> futureDatesList = new ArrayList<>();
//
//
//		if (newPriceInfoList.isEmpty()) {
//			return existingPriceInfoList;
//		} else if (existingPriceInfoList.isEmpty()) {
//			return newPriceInfoList;
//		} else {
//			PriceInfo newPriceInfo = newPriceInfoList.get(0);
//			for (PriceInfo existingPriceInfo : existingPriceInfoList) {
//				if (isPriceEarlierThanExisting(existingPriceInfo, newPriceInfo) || isPriceEqualToExisting(existingPriceInfo, newPriceInfo)) {
//					pastDatesList.add(existingPriceInfo);
//				} else {
//					futureDatesList.add(existingPriceInfo);
//				}
//			}
//
//			final List<PriceInfo> priceDates = outOfSequencePriceArranger.mergePriceInfoLists(newPriceInfoList, futureDatesList, reconciliationData, shouldMergePricesIntoFuture);
//			List<PriceInfo> updatedPrices = new ArrayList<>();
//			if (!pastDatesList.isEmpty()) {
//				updatedPrices = outOfSequencePriceArranger.mergePriceInfoLists(pastDatesList, priceDates, pastDatesList.get(0).getReconciliationData(), shouldMergePricesIntoFuture);
//			} else {
//				updatedPrices.addAll(priceDates);
//			}
//			return updatedPrices;
//		}
//	}

//	private PriceByUnitOfPrice splitAndMergeDates(final PriceByUnitOfPrice existingPriceByUnitOfPrice, final List<PriceByUnitOfPrice> newPricesByUnitOfPrice, ReconciliationData reconciliationData) {
//		final Optional<PriceByUnitOfPrice> newPriceByUnitOfPrice = priceAssembler.filterUnitOfPriceList(existingPriceByUnitOfPrice.getUnitOfPrice(), newPricesByUnitOfPrice);
//		List<PriceByCurrency> updatedPriceByCurrencyList;
//		if (newPriceByUnitOfPrice.isPresent()) {
//			updatedPriceByCurrencyList = splitAndMergePriceByCurrencyDates(existingPriceByUnitOfPrice.getPriceByCurrency(), newPriceByUnitOfPrice.get().getPriceByCurrency(), reconciliationData);
//		} else {
//			updatedPriceByCurrencyList = existingPriceByUnitOfPrice.getPriceByCurrency();
//		}
//
//		return createPriceByUnitOfPrice(existingPriceByUnitOfPrice, updatedPriceByCurrencyList);
//	}

	private PriceByUnitOfPrice createPriceByUnitOfPrice(final PriceByUnitOfPrice existingPriceByUnitOfPrice, final List<PriceByCurrency> updatedPriceByCurrencyList) {
		final PriceByUnitOfPrice priceByUnitOfPrice = new PriceByUnitOfPrice();
		priceByUnitOfPrice.setUnitOfPrice(existingPriceByUnitOfPrice.getUnitOfPrice());
		priceByUnitOfPrice.setActive(existingPriceByUnitOfPrice.isActive());
		priceByUnitOfPrice.setPriceByCurrency(updatedPriceByCurrencyList);

		return priceByUnitOfPrice;
	}

	private boolean isPriceEarlierThanExisting(final PriceInfo newPriceInfo, final PriceInfo existingPriceInfo) {
		return newPriceInfo.getReconciliationData().getLastUpdated().isBefore(existingPriceInfo.getReconciliationData().getLastUpdated());
	}

	private boolean isPriceEqualToExisting(final PriceInfo newPriceInfo, final PriceInfo existingPriceInfo) {
		return newPriceInfo.getReconciliationData().getLastUpdated().isBefore(existingPriceInfo.getReconciliationData().getLastUpdated());
	}

	private List<PriceHierarchy> createPriceHierarchy(List<PriceByUnitOfPrice> updatedPriceByUnitOfPriceList, final PriceHierarchy newPriceHierarchy) {
		List<PriceHierarchy> priceHierarchies = new ArrayList<>();
		PriceHierarchy priceHierarchy = new PriceHierarchy();
		priceHierarchy.setNodeId(newPriceHierarchy.getNodeId());
		priceHierarchy.setLastUpdated(newPriceHierarchy.getLastUpdated());
		priceHierarchy.setLevel(newPriceHierarchy.getLevel());
		priceHierarchy.setPriceByUnitOfPriceList(updatedPriceByUnitOfPriceList);
		priceHierarchies.add(priceHierarchy);
		return priceHierarchies;
	}

}
