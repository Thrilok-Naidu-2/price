package com.marksandspencer.dataextract.service;

import com.marksandspencer.dataextract.domain.Price;
import com.marksandspencer.dataextract.domain.PriceByCurrency;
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
		List<T>  prices  =  filteredPrices.stream().map(price -> filterPriceHierarchyForCurrentPrices(price)).filter(price -> !price.getPriceHierarchies().isEmpty()).collect(Collectors.toList());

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
		final List<PriceByUnitOfPrice> filteredUnitOfPriceList =  priceHierarchy.getPriceByUnitOfPriceList().stream().filter(priceByUnitOfPrice -> null != priceByUnitOfPrice.isActive() && priceByUnitOfPrice.isActive()).collect(Collectors.toList());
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
		List<PriceHierarchy> newPriceHierarchyList = price.getPriceHierarchies().stream().map(priceHierarchy -> filterOutEmptyPriceInfoList(priceHierarchy)).filter(priceHierarchy -> !priceHierarchy.getPriceByUnitOfPriceList().isEmpty()).collect(Collectors.toList());
		price.setPriceHierarchies(newPriceHierarchyList);
		return price;
	}

	private PriceHierarchy filterOutEmptyPriceInfoList(final PriceHierarchy priceHierarchy) {
		priceHierarchy.getPriceByUnitOfPriceList().stream().map(priceByUnitOfPrice -> filterOutEmptyPriceInfoList(priceByUnitOfPrice)).filter(priceByUnitOfPrice -> !priceByUnitOfPrice.getPriceByCurrency().isEmpty()).collect(Collectors.toList());
		return priceHierarchy;
	}

	private PriceByUnitOfPrice filterOutEmptyPriceInfoList(final PriceByUnitOfPrice priceByUnitOfPrice) {
		final List<PriceByCurrency> filteredPriceByCurrencyList = priceByUnitOfPrice.getPriceByCurrency().stream().filter(priceByCurrency -> !hasEmptyPriceInfoList(priceByCurrency)).collect(Collectors.toList());
		priceByUnitOfPrice.setPriceByCurrency(filteredPriceByCurrencyList);
		return priceByUnitOfPrice;
	}

	private boolean hasEmptyPriceInfoList(final PriceByCurrency priceByCurrency) {
		return priceByCurrency.getPriceInfoList().isEmpty();
	}

	private PriceHierarchy filterPriceByUnitPriceForCurrentPrices(final PriceHierarchy priceHierarchy) {
		priceHierarchy.setPriceByUnitOfPriceList(priceHierarchy.getPriceByUnitOfPriceList().stream().map(priceByUnitOfPrice -> filterByCurrentPrices(priceByUnitOfPrice)).collect(Collectors.toList()));
		return priceHierarchy;
	}

	private PriceByUnitOfPrice filterByCurrentPrices(final PriceByUnitOfPrice priceByUnitOfPrice) {
		final List<PriceByCurrency> filteredPriceByCurrencyList = priceByUnitOfPrice.getPriceByCurrency().stream().map(priceByCurrency -> filterByCurrentPrices(priceByCurrency)).collect(Collectors.toList());
		priceByUnitOfPrice.setPriceByCurrency(filteredPriceByCurrencyList);
		return priceByUnitOfPrice;
	}

	private PriceByCurrency filterByCurrentPrices(final PriceByCurrency priceByCurrency) {
		final List<PriceInfo> filteredPriceInfoList = priceByCurrency.getPriceInfoList().stream().filter(this::isCurrentPrice).collect(Collectors.toList());
		priceByCurrency.setPriceInfoList(filteredPriceInfoList);
		return priceByCurrency;
	}

	private boolean isCurrentPrice(final PriceInfo priceInfo) {
		LocalDate yesterday = LocalDate.now().minusDays(1);
		LocalDate validTo = priceInfo.getValidTo();
		if (validTo.isAfter(yesterday)) {
			return true;
		} else return false;
	}
}
