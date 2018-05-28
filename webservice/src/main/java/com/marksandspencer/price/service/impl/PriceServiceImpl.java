package com.marksandspencer.price.service.impl;

import com.marksandspencer.price.component.PriceHelper;
import com.marksandspencer.price.component.retriever.PriceRetriever;
import com.marksandspencer.price.component.retriever.PriceRetrieverFactory;
import com.marksandspencer.price.exception.NoPriceFoundException;
import com.marksandspencer.price.mapper.PriceMapper;
import com.marksandspencer.price.repository.PriceRepository;
import com.marksandspencer.price.service.PriceService;
import com.marksandspencer.price.utility.CommonUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import com.marksandspencer.price.domain.RetailPrice;
import com.marksandspencer.price.domain.PriceHierarchy;
import com.marksandspencer.price.domain.PriceListing;
import com.marksandspencer.price.domain.PriceEnums;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.ArrayList;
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
		final Page<RetailPrice> pagePrice = priceRepository.findAll(pageable);
		final Page<PriceListing> pagePriceListing = pagePrice.map(r -> new PriceListing(r.getProductId()));
		return pagePriceListing;
	}


	@Override
	public com.marksandspencer.price.domain.mapper.objects.Price getPrice(final String productId) {
        RetailPrice price = priceRepository.findByProductId(productId);
        RetailPrice filteredPrice = null;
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
        final RetailPrice nodePrice = priceRetriever.getPrice(productId, nodeId);
		final RetailPrice activeUnitOfPrice = filterPriceByActiveUnitofPrice(nodePrice);
		final RetailPrice filteredPrice = filterPriceListByDate(activeUnitOfPrice, startDate, endDate);
		if (filteredPrice == null) {
			throw new NoPriceFoundException("Price could not be found for product ID: " + productId + " and node ID: " + nodeId);
		}

		com.marksandspencer.price.domain.mapper.objects.Price mappedPrice = PriceMapper.mapPrice(filteredPrice);
		return mappedPrice;
	}

	@Override
	public List<com.marksandspencer.price.domain.mapper.objects.Price> getPrices(final List<String> productIds, final PriceEnums.Level level, final String nodeId, final LocalDate startDate, final LocalDate endDate) {
		final PriceRetriever priceRetriever = priceRetrieverFactory.getPriceRetriever(level, false);
		final List<RetailPrice> nodePrices = priceRetriever.getPrices(productIds, nodeId);
		nodePrices.forEach(price -> filterPriceByActiveUnitofPrice(price));
		List<com.marksandspencer.price.domain.mapper.objects.Price> mappedPrices =  new ArrayList<>();
		List<RetailPrice> prices;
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
        RetailPrice nodePrice = priceRetriever.getPrice(productId, nodeId);
		filterPriceByActiveUnitofPrice(nodePrice);

		if (!CommonUtils.isEmptyObject(today)) {
			nodePrice = filterPriceListByDate(nodePrice, today, today);
		}

		com.marksandspencer.price.domain.mapper.objects.current.Price price;

		if (nodePrice != null) {
			price = PriceMapper.mapToCurrentPrice(nodePrice, nodeId, today);
		} else {
			price = new com.marksandspencer.price.domain.mapper.objects.current.Price();
		}

		return price;
	}

	private RetailPrice filterPriceListByDate(final RetailPrice price, final LocalDate startDate, final LocalDate endDate) {
		if (price != null && !CommonUtils.hasEmptyObjects(startDate, endDate)) {
			price.getPriceHierarchies().forEach(priceHierarchy -> priceHelper.processPriceByUnitOfPriceList(priceHierarchy, startDate, endDate));

		}
		return price;
	}

	private RetailPrice filterPriceByActiveUnitofPrice(final RetailPrice price) {
		if ( price != null ) {
			final List<PriceHierarchy> priceHierarchies = price.getPriceHierarchies().stream().map(priceHierarchy -> priceHelper.filterUnitOfPriceByActiveStatus(priceHierarchy)).collect(Collectors.toList());
			price.setPriceHierarchies(priceHierarchies);
		}
		return price;
	}

}