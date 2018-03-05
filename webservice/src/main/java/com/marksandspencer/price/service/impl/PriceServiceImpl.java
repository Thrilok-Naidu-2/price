package com.marksandspencer.price.service.impl;

import com.marksandspencer.price.component.PriceHelper;
import com.marksandspencer.price.domain.Price;
import com.marksandspencer.price.domain.PriceEnums;
import com.marksandspencer.price.domain.PriceListing;
import com.marksandspencer.price.domain.PriceInfo;
import com.marksandspencer.price.exception.NoPriceFoundException;
import com.marksandspencer.price.repository.PriceRepository;
import com.marksandspencer.price.service.PriceService;
import com.marksandspencer.price.utility.CommonUtils;
import com.marksandspencer.price.utility.DateUtility;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class PriceServiceImpl implements PriceService {

	private final PriceRepository priceRepository;

	private final PriceHelper priceHelper;

	public PriceServiceImpl(PriceRepository priceRepository, PriceHelper priceHelper) {
		this.priceRepository = priceRepository;
		this.priceHelper = priceHelper;
	}

	@Override
	public Page<PriceListing> getPricesListings(final Pageable pageable) {
		final Page<Price> pagePrice = priceRepository.findAll(pageable);
		final Page<PriceListing> pagePriceListing = pagePrice.map(r -> new PriceListing(r.getProductId()));
		return pagePriceListing;
	}


	@Override
	public Price getPrice(final String productId) {
		Price price = priceRepository.findByProductId(productId);
		if (price == null) {
			throw new NoPriceFoundException("Price for product with id " + productId + " was not found.");
		}
		return price;
	}

	@Override
	public Price getPrice(final String productId, final PriceEnums.Level level, final String nodeId, final LocalDate startDate, final LocalDate endDate) {
		Price priceFilteredByNodeId = null;
		if (level == PriceEnums.Level.STORE) {
			String sapSitecode = priceHelper.getSapSiteCode(nodeId);
			Price price = priceRepository.findByProductIdAndNodeId(productId, sapSitecode);
			if (price == null) {
				String priceListId = priceHelper.getPriceListId(nodeId);
				priceFilteredByNodeId = priceHelper.getPriceListPrice(productId, priceListId);
			} else {
				priceFilteredByNodeId = priceHelper.filterPriceByNodeId(price, sapSitecode);
			}
		} else if (level == PriceEnums.Level.PRICELIST) {
			priceFilteredByNodeId = priceHelper.getPriceListPrice(productId, nodeId);
		}

		return CommonUtils.hasEmptyObjects(startDate, endDate) ? priceFilteredByNodeId : filterPriceListByDate(priceFilteredByNodeId, startDate, endDate);
	}

	@Override
	public List<Price> getPrices(final List<String> productIds, final PriceEnums.Level level, final String nodeId, final LocalDate startDate, final LocalDate endDate) {
		List<Price> prices = null;
		if (level == PriceEnums.Level.STORE) {
			String sapSitecode = priceHelper.getSapSiteCode(nodeId);
			prices = priceRepository.findByProductIdInAndNodeId(productIds, sapSitecode).stream().map(price -> priceHelper.filterPriceByNodeId(price, sapSitecode)).collect(Collectors.toList());
			if (prices.size() != productIds.size()) {
				List<Price> pricelistPrice = priceHelper.getPriceListPriceForProductsNotHavingStorePrice(prices, productIds, nodeId);
				if (pricelistPrice != null & pricelistPrice.size() > 0) {
					prices.addAll(pricelistPrice);
				}
			}
		} else if (level == PriceEnums.Level.PRICELIST) {
			prices = priceRepository.findByProductIdInAndNodeId(productIds, nodeId).stream().map(price -> priceHelper.filterPriceByNodeId(price, nodeId)).collect(Collectors.toList());
		}
		if (CommonUtils.hasEmptyObjects(startDate, endDate)) {
			return prices;
		} else {
			return prices.stream().map(price -> filterPriceListByDate(price, startDate, endDate)).collect(Collectors.toList());
		}
	}

	private Price filterPriceListByDate(final Price price, final LocalDate startDate, final LocalDate endDate) {
		price.getPriceHierarchies().forEach(priceHierarchy -> priceHierarchy.setPriceInfoList(priceHierarchy.getPriceInfoList().stream().filter(priceInfo -> isPriceDatingValid(priceInfo, startDate, endDate)).collect(Collectors.toList())));
		return price;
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
}