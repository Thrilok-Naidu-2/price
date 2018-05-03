package com.marksandspencer.price.service.impl;

import com.marksandspencer.price.component.PriceHelper;
import com.marksandspencer.price.component.retriever.PriceRetriever;
import com.marksandspencer.price.component.retriever.PriceRetrieverFactory;
import com.marksandspencer.price.domain.Price;
import com.marksandspencer.price.domain.PriceByCurrency;
import com.marksandspencer.price.domain.PriceByUnitOfPrice;
import com.marksandspencer.price.domain.PriceEnums;
import com.marksandspencer.price.domain.PriceHierarchy;
import com.marksandspencer.price.domain.PriceInfo;
import com.marksandspencer.price.domain.PriceListing;
import com.marksandspencer.price.exception.NoPriceFoundException;
import com.marksandspencer.price.mapper.PriceMapper;
import com.marksandspencer.price.repository.PriceRepository;
import com.marksandspencer.price.service.PriceService;
import com.marksandspencer.price.utility.CommonUtils;
import com.marksandspencer.price.utility.DateUtility;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class PriceServiceImpl implements PriceService {

	private final PriceRepository priceRepository;

	private final PriceHelper priceHelper;

	private final PriceRetrieverFactory priceRetrieverFactory;

	private final Logger logger = LoggerFactory.getLogger(this.getClass());


	public PriceServiceImpl(PriceRepository priceRepository, PriceHelper priceHelper, PriceRetrieverFactory priceRetrieverFactory) {
		this.priceRepository = priceRepository;
		this.priceHelper = priceHelper;
		this.priceRetrieverFactory = priceRetrieverFactory;
	}

	@Override
	public Page<PriceListing> getPricesListings(final Pageable pageable) {
		final Page<Price> pagePrice = priceRepository.findAll(pageable);
		final Page<PriceListing> pagePriceListing = pagePrice.map(r -> new PriceListing(r.getProductId()));
		return pagePriceListing;
	}


	@Override
	public com.marksandspencer.price.domain.mapper.objects.Price getPrice(final String productId) {
		Price price = priceRepository.findByProductId(productId);
		Price filteredPrice = null;
		if (price != null) {
			filteredPrice = filterPriceByActiveUnitofPrice(price);
		} else {
			throw new NoPriceFoundException("Price for product with id " + productId + " was not found.");
		}

		com.marksandspencer.price.domain.mapper.objects.Price mappedPrice = PriceMapper.mapPrice(filteredPrice);
		return mappedPrice;
	}

	@Override
	public com.marksandspencer.price.domain.mapper.objects.Price getPrice(final String productId, final PriceEnums.Level level, final String nodeId, final LocalDate startDate, final LocalDate endDate) {
		final PriceRetriever priceRetriever = priceRetrieverFactory.getPriceRetriever(level, false);
		final Price nodePrice = priceRetriever.getPrice(productId, nodeId);
		final Price activeUnitOfPrice = filterPriceByActiveUnitofPrice(nodePrice);
		final Price filteredPrice = filterPriceListByDate(activeUnitOfPrice, startDate, endDate);
		if (filteredPrice == null) {
			throw new NoPriceFoundException("Price could not be found for product ID: " + productId + " and node ID: " + nodeId);
		}

		com.marksandspencer.price.domain.mapper.objects.Price mappedPrice = PriceMapper.mapPrice(filteredPrice);
		return mappedPrice;
	}

	@Override
	public List<com.marksandspencer.price.domain.mapper.objects.Price> getPrices(final List<String> productIds, final PriceEnums.Level level, final String nodeId, final LocalDate startDate, final LocalDate endDate) {
		final PriceRetriever priceRetriever = priceRetrieverFactory.getPriceRetriever(level, false);
		final List<Price> nodePrices = priceRetriever.getPrices(productIds, nodeId);
		nodePrices.forEach(price -> filterPriceByActiveUnitofPrice(price));
		List<com.marksandspencer.price.domain.mapper.objects.Price> mappedPrices =  new ArrayList<>();
		List<Price> prices;
		if (CommonUtils.hasEmptyObjects(startDate, endDate)) {
			prices = nodePrices;

		} else {
			prices = nodePrices.stream().map(price -> filterPriceListByDate(price, startDate, endDate)).collect(Collectors.toList());
		}

		prices.forEach( (price) -> mappedPrices.add(PriceMapper.mapPrice(price)) );
		return mappedPrices;
	}

	@Override
	public com.marksandspencer.price.domain.mapper.objects.current.Price getCurrentPrice(String productId, PriceEnums.Level level, String nodeId, LocalDate today) {
		final PriceRetriever priceRetriever = priceRetrieverFactory.getPriceRetriever(level, true);
		final List<Price> nodePrices = priceRetriever.getPrices(Arrays.asList(productId), nodeId);
		nodePrices.forEach(price -> filterPriceByActiveUnitofPrice(price));
		List<Price> prices;

		if (CommonUtils.hasEmptyObjects(today, today)) {
			prices = nodePrices;
		} else {
			prices = nodePrices.stream().map(price -> filterPriceListByDate(price, today, today)).collect(Collectors.toList());
		}

		com.marksandspencer.price.domain.mapper.objects.current.Price price = null;

		if (prices != null) {
			price = PriceMapper.mapToCurrentPrice(prices.get(0), nodeId, today);
		} else {
			price = new com.marksandspencer.price.domain.mapper.objects.current.Price();
		}

		return price;
	}

	private Price filterPriceListByDate(final Price price, final LocalDate startDate, final LocalDate endDate) {
		if (price != null && !CommonUtils.hasEmptyObjects(startDate, endDate)) {
			price.getPriceHierarchies().forEach(priceHierarchy -> processPriceByUnitOfPriceList(priceHierarchy, startDate, endDate));

		}
		return price;
	}

	private PriceHierarchy processPriceByUnitOfPriceList(PriceHierarchy priceHierarchy, final LocalDate startDate, final LocalDate endDate) {
		priceHierarchy.getPriceByUnitOfPriceList().forEach(priceByUnitOfPrice -> filterPriceByUnitOfPriceByDates(priceByUnitOfPrice, startDate, endDate));
		return priceHierarchy;
	}

	private PriceByUnitOfPrice filterPriceByUnitOfPriceByDates(final PriceByUnitOfPrice priceByUnitOfPrice, final LocalDate startDate, final LocalDate endDate) {
		final List<PriceByCurrency> priceByCurrencyList = priceByUnitOfPrice.getPriceByCurrencyList();
		final List<PriceByCurrency> filteredPriceByCurrencyList = priceByCurrencyList.stream().map(priceByCurrency -> filterPriceByCurrencyByDates(priceByCurrency, startDate, endDate)).collect(Collectors.toList());
		priceByUnitOfPrice.setPriceByCurrencyList(filteredPriceByCurrencyList);
		return priceByUnitOfPrice;
	}

	private PriceByCurrency filterPriceByCurrencyByDates(final PriceByCurrency priceByCurrency, final LocalDate startDate, final LocalDate endDate) {
		final List<PriceInfo> priceInfoList = priceByCurrency.getPriceInfoList();
		final List<PriceInfo> filteredPriceInfoList = priceInfoList.stream().filter(priceInfo -> isPriceDatingValid(priceInfo, startDate, endDate)).collect(Collectors.toList());

		priceByCurrency.setPriceInfoList(filteredPriceInfoList);
		return priceByCurrency;
	}

	private boolean isPriceDatingValid(final PriceInfo priceInfo, LocalDate startDate, LocalDate endDate) {
		return isPriceInfoStartingAfterDateAndEndingAfterDate(priceInfo, startDate, endDate) || isPriceInfoStartingBeforeDateAndEndingBeforeDate(priceInfo, startDate, endDate);
	}

	private boolean isPriceInfoStartingAfterDateAndEndingAfterDate(final PriceInfo priceInfo, final LocalDate startDate, final LocalDate endDate) {
		final LocalDate validFrom = priceInfo.getValidFrom();
		boolean startDateIsAfterOrEqualsValidFrom = DateUtility.dateIsAfterOrEqualsGivenDate(validFrom, startDate);
		boolean validFromIsAfterEndDate = DateUtility.dateIsAfterGivenDate(endDate, validFrom);
		return startDateIsAfterOrEqualsValidFrom && validFromIsAfterEndDate;
	}

	private boolean isPriceInfoStartingBeforeDateAndEndingBeforeDate(final PriceInfo priceInfo, final LocalDate startDate, final LocalDate endDate) {
		boolean validFromIsAfterOrEqualsStartDate = DateUtility.dateIsAfterOrEqualsGivenDate(startDate, priceInfo.getValidFrom());
		boolean startDateIsAfterValidTo = DateUtility.dateIsAfterGivenDate(priceInfo.getValidTo(), startDate);
		return validFromIsAfterOrEqualsStartDate && startDateIsAfterValidTo;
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

}