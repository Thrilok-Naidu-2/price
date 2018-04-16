package com.marksandspencer.dataextract.service;

import com.marksandspencer.dataextract.domain.Price;
import com.marksandspencer.dataextract.domain.PriceByUnitOfPrice;
import com.marksandspencer.dataextract.domain.PriceHierarchy;
import com.marksandspencer.dataextract.domain.PriceInfo;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Component
public class PriceFilterPostProcessor {

	private final Logger logger = LoggerFactory.getLogger(this.getClass());

	public <T extends Price> List<T> filterPrices(List<T> pagedChunk, String salesOrg, String priceList, List<String> stores) {

		// remove unwanted hierarchies
		List<T> filteredPrices = pagedChunk.stream().map(price -> filterPriceForRequiredNodeIds(price, salesOrg, priceList, stores)).collect(Collectors.toList());

		// remove inactive unit of prices from hierarchies
		filteredPrices.forEach(price -> filterPriceByActiveUnitofPrice(price));

		// remove historic prices
		List<T>  prices  =  filteredPrices.stream().map(price -> filterPriceHierarchyForCurrentPrices(price)).collect(Collectors.toList());

		return prices;
	}


	private Price filterPriceByActiveUnitofPrice(final Price price) {
		if ( price != null ) {
			final List<PriceHierarchy> priceHierarchies = price.getPriceHierarchies().stream().map(priceHierarchy -> filterUnitOfPriceByActiveStatus(priceHierarchy)).collect(Collectors.toList());
			price.setPriceHierarchies(priceHierarchies);
		}
		return price;
	}

	private PriceHierarchy filterUnitOfPriceByActiveStatus(final PriceHierarchy priceHierarchy) {
		final List<PriceByUnitOfPrice> filteredUnitOfPriceList =  priceHierarchy.getPriceByUnitOfPriceList().stream().filter(priceByUnitOfPrice -> priceByUnitOfPrice.isActive()).collect(Collectors.toList());
		if (filteredUnitOfPriceList.size() > 1) {
			logger.error("More than one active unit of price found");
			throw new RuntimeException("Internal Server Error");
		} else {
			priceHierarchy.setPriceByUnitOfPriceList(filteredUnitOfPriceList);
		}
		return priceHierarchy;
	}


	private <T extends Price> T filterPriceForRequiredNodeIds(final T price, String salesOrg, String priceList, List<String> stores) {
		List<PriceHierarchy> newPriceHierarchyList = price.getPriceHierarchies().stream().filter(ph -> containsCorrectNodeId(ph, salesOrg, priceList, stores)).collect(Collectors.toList());
		price.setPriceHierarchies(newPriceHierarchyList);
		return price;
	}

	private boolean containsCorrectNodeId(PriceHierarchy ph, String salesOrg, String priceList, List<String> stores) {
		return (ph.getNodeId().equalsIgnoreCase(salesOrg) || ph.getNodeId().equalsIgnoreCase(priceList) || stores.stream().anyMatch(ph.getNodeId()::equalsIgnoreCase));
	}

	private <T extends Price> T filterPriceHierarchyForCurrentPrices(final T price) {
		price.getPriceHierarchies().forEach(priceHierarchy -> filterPriceByUnitPriceForCurrentPrices(priceHierarchy));
		List<PriceHierarchy> newPriceHierarchyList = price.getPriceHierarchies().stream().map(priceHierarchy -> filterPriceHierarchyForEmptyPriceInfoList(priceHierarchy)).collect(Collectors.toList());
		price.setPriceHierarchies(newPriceHierarchyList);
		return price;
	}

	private PriceHierarchy filterPriceHierarchyForEmptyPriceInfoList(final PriceHierarchy priceHierarchy) {
		priceHierarchy.getPriceByUnitOfPriceList().stream().filter(priceByUnitOfPrice -> !priceByUnitOfPrice.getPriceInfoList().isEmpty()).collect(Collectors.toList());
		return priceHierarchy;
	}

	private PriceHierarchy filterPriceByUnitPriceForCurrentPrices(final PriceHierarchy priceHierarchy) {
		priceHierarchy.setPriceByUnitOfPriceList(priceHierarchy.getPriceByUnitOfPriceList().stream().map(priceByUnitOfPrice -> filterPriceInfoForCurrentPrices(priceByUnitOfPrice)).collect(Collectors.toList()));
		return priceHierarchy;
	}

	private PriceByUnitOfPrice filterPriceInfoForCurrentPrices(PriceByUnitOfPrice priceByUnitOfPrice) {
		priceByUnitOfPrice.getPriceInfoList().stream().filter(priceInfo -> isCurrentPrice(priceInfo)).collect(Collectors.toList());
		return  priceByUnitOfPrice;
	}

	private boolean isCurrentPrice(final PriceInfo priceInfo) {
		LocalDate yesterday = LocalDate.now().minusDays(1);
		LocalDate validTo = priceInfo.getValidTo();
		if (validTo.isAfter(yesterday)) {
			return true;
		} else return false;
	}
}
