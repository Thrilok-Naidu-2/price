package com.marksandspencer.extractor.processor;

import com.marksandspencer.extractor.component.OutOfSequencePriceArranger;
import com.marksandspencer.extractor.component.PriceAssembler;
import com.marksandspencer.extractor.component.PriceHelper;
import com.marksandspencer.extractor.domain.persistence.Price;
import com.marksandspencer.extractor.domain.persistence.PriceByCurrency;
import com.marksandspencer.extractor.domain.persistence.PriceByUnitOfPrice;
import com.marksandspencer.extractor.domain.persistence.PriceHierarchy;
import com.marksandspencer.extractor.domain.persistence.PriceInfo;
import com.marksandspencer.extractor.domain.persistence.ReconciliationData;
import com.marksandspencer.extractor.repository.PriceRepository;
import com.marksandspencer.extractor.repository.impl.PriceRepositoryImpl;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Component
public class OutOfSequencePriceProcessor {

	private final Logger logger = LoggerFactory.getLogger(this.getClass());

	@Autowired
	private PriceHelper priceHelper;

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
		final List<PriceByUnitOfPrice> updatedPricesByUnitOfPrice = existingPriceHierarchy.getPriceByUnitOfPriceList().stream()
				.map(priceByUnitOfPrice -> splitAndMergeDates(priceByUnitOfPrice, newPricesByUnitOfPrice, reconciliationData))
				.collect(Collectors.toList());


		Price updatedPrice = null;
		if (updatedPricesByUnitOfPrice.size() > 0) {
			updatedPrice = createPrice(newPrice, updatedPricesByUnitOfPrice, createdTimestamp);
			updatedPrice.getPriceHierarchies().get(0).setLastUpdated(existingPriceHierarchy.getLastUpdated());
		}
		return updatedPrice;
	}

	private List<PriceByCurrency> splitAndMergePriceByCurrencyDates(final List<PriceByCurrency> existingPriceByCurrencyList, final List<PriceByCurrency> newPriceByCurrencyList, ReconciliationData reconciliationData) {
		final List<PriceByCurrency> updatedPriceByCurrencyList = new ArrayList<>();
		for (final PriceByCurrency existingPriceByCurrency : existingPriceByCurrencyList) {
			final PriceByCurrency newPriceByCurrency = newPriceByCurrencyList.stream().filter(priceByCurrency -> priceByCurrency.getCurrency().equals(existingPriceByCurrency.getCurrency())).findFirst().orElse(null);
			if (newPriceByCurrency != null) {

				final List<PriceInfo> updatedVkp0Dates = adjustLayerForOutOfSequencePrices(reconciliationData, existingPriceByCurrency.getVkp0PriceInfoList(), newPriceByCurrency.getVkp0PriceInfoList());

				final List<PriceInfo> updatedVka0Dates = adjustLayerForOutOfSequencePrices(reconciliationData, existingPriceByCurrency.getVka0PriceInfoList(), newPriceByCurrency.getVka0PriceInfoList());

				newPriceByCurrency.setVkp0PriceInfoList(updatedVkp0Dates);
				newPriceByCurrency.setVka0PriceInfoList(updatedVka0Dates);

				updatedPriceByCurrencyList.add(newPriceByCurrency);

			} else {
				updatedPriceByCurrencyList.add(existingPriceByCurrency);
			}
		}
		return updatedPriceByCurrencyList;
	}

	private List<PriceInfo> adjustLayerForOutOfSequencePrices(final ReconciliationData reconciliationData, final List<PriceInfo> existingPriceInfoList, final List<PriceInfo> newPriceInfoList) {

		List<PriceInfo> pastDatesList = new ArrayList<>();
		List<PriceInfo> futureDatesList = new ArrayList<>();


		if (newPriceInfoList.isEmpty()) {
			return existingPriceInfoList;
		} else if (existingPriceInfoList.isEmpty()) {
			return newPriceInfoList;
		} else {
			PriceInfo newPriceInfo = newPriceInfoList.get(0);
			for (PriceInfo existingPriceInfo : existingPriceInfoList) {
				if (isPriceEarlierThanExisting(existingPriceInfo, newPriceInfo) || isPriceEqualToExisting(existingPriceInfo, newPriceInfo)) {
					pastDatesList.add(existingPriceInfo);
				} else {
					futureDatesList.add(existingPriceInfo);
				}
			}

			final List<PriceInfo> priceDates = outOfSequencePriceArranger.mergePriceInfoLists(newPriceInfoList, futureDatesList, reconciliationData);
			List<PriceInfo> updatedPrices = new ArrayList<>();
			if (!pastDatesList.isEmpty()) {
				updatedPrices = outOfSequencePriceArranger.mergePriceInfoLists(pastDatesList, priceDates, pastDatesList.get(0).getReconciliationData());
			} else {
				updatedPrices.addAll(priceDates);
			}
			return updatedPrices;
		}
	}

	private PriceByUnitOfPrice splitAndMergeDates(final PriceByUnitOfPrice existingPriceByUnitOfPrice, final List<PriceByUnitOfPrice> newPricesByUnitOfPrice, ReconciliationData reconciliationData) {
		final PriceByUnitOfPrice newPriceByUnitOfPrice = priceAssembler.filterUnitOfPriceList(existingPriceByUnitOfPrice.getUnitOfPrice(), newPricesByUnitOfPrice);

		final List<PriceByCurrency> updatedPriceByCurrencyList = splitAndMergePriceByCurrencyDates(existingPriceByUnitOfPrice.getPriceByCurrency(), newPriceByUnitOfPrice.getPriceByCurrency(), reconciliationData);

		return createPriceByUnitOfPrice(existingPriceByUnitOfPrice, updatedPriceByCurrencyList);
	}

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

	private Price createPrice(final Price newPrice, final List<PriceByUnitOfPrice> updatedPriceByUnitOfPriceList, final Instant createdTimestamp) {
		Price price = new Price();
		price.setCreatedTimeStamp(createdTimestamp);
		price.setProductId(newPrice.getProductId());
		price.setPriceHierarchies(createPriceHierarchy(updatedPriceByUnitOfPriceList, newPrice.getPriceHierarchies().get(0)));
		return price;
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
