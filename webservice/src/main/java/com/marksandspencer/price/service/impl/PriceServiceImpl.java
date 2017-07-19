package com.marksandspencer.price.service.impl;

import com.marksandspencer.price.domain.Price;
import com.marksandspencer.price.domain.PriceHierarchy;
import com.marksandspencer.price.domain.PriceInfo;
import com.marksandspencer.price.domain.PriceListing;
import com.marksandspencer.price.exception.NoPriceFoundException;
import com.marksandspencer.price.exception.PriceAlreadyExistsException;
import com.marksandspencer.price.repository.PriceRepository;
import com.marksandspencer.price.service.PriceService;
import com.marksandspencer.price.utility.CommonUtils;
import com.marksandspencer.price.utility.DateUtility;
import org.apache.commons.lang.StringUtils;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class PriceServiceImpl implements PriceService {

	private final PriceRepository priceRepository;

	public PriceServiceImpl(final PriceRepository priceRepository) {
		this.priceRepository = priceRepository;
	}

	@Override
	public Page<PriceListing> getPricesListings(final Pageable pageable) {
		final Page<Price> pagePrice = priceRepository.findAll(pageable);
		final Page<PriceListing> pagePriceListing = pagePrice.map(r -> new PriceListing(r.getProductId()));
		return pagePriceListing;
	}

	@Override
	public Price getPriceByProductId(final String productId) {
		return priceRepository.findByProductId(productId);
	}

	@Override
	public Price addPrice(final Price price) {
		if (this.existsByProductId(price.getProductId())) {
			throw new PriceAlreadyExistsException("The given price already exists");
		}
		save(price);
		return price;
	}

	@Override
	public Price updatePrice(final Price price) {
		if (this.existsByProductId(price.getProductId())) {
			price.setProductId(this.getPriceByProductId(price.getProductId()).getProductId());
			save(price);
		} else {
			throw new NoPriceFoundException("Unable to find the given Price:" + price.getProductId());
		}
		return price;
	}

	@Override
	public boolean existsByProductId(final String productId) {
		return priceRepository.findByProductId(productId) != null && StringUtils.isNotEmpty(priceRepository.findByProductId(productId).getProductId());
	}

	@Override
	public void deleteByProductId(final String productId) {
		priceRepository.delete(priceRepository.findByProductId(productId).getProductId());
	}

	private void save(final Price price) {
		priceRepository.save(price);
    }

	@Override
	public Price getPriceByProductIdAndHierarchyTypeAndValidityDates(final String productId, final PriceHierarchy.HierarchyType priceHierarchy, final String startDate, final String endDate) {
		Price price = priceRepository.findByProductIdAndHierarchyType(productId, priceHierarchy);
		if (price == null) {
			throw new NoPriceFoundException("Price for product with id " + productId + " was not found.");
		}
		Price priceFilteredByHierarchyType = filterPriceListByHierarchyType(priceRepository.findByProductIdAndHierarchyType(productId, priceHierarchy), priceHierarchy);
		return CommonUtils.hasEmptyString(startDate, endDate) ? price : filterPriceListByDate(priceFilteredByHierarchyType, startDate, endDate);
	}

	@Override
	public List<Price> getPricesByProductIdsAndHierarchyTypeAndValidityDates(final List<String> productIds, final PriceHierarchy.HierarchyType priceHierarchy, final String startDate, final String endDate) {
		List<Price> prices = priceRepository.findByProductIdInAndHierarchyType(productIds, priceHierarchy).stream().map(price -> filterPriceListByHierarchyType(price, priceHierarchy)).collect(Collectors.toList());
		if (CommonUtils.hasEmptyString(startDate, endDate)) {
			return prices;
		} else {
			return prices.stream().map(price -> filterPriceListByDate(price, startDate, endDate)).collect(Collectors.toList());
		}
	}

	private Price filterPriceListByHierarchyType(final Price price, final PriceHierarchy.HierarchyType priceHierarchyType) {
		price.setPriceHierarchies(price.getPriceHierarchies().stream().filter(priceHierarchy -> priceHierarchyType.equals(priceHierarchy.getHierarchyType())).collect(Collectors.toList()));
		return price;
	}

	private Price filterPriceListByDate(final Price price, final String startDate, final String endDate) {
		price.getPriceHierarchies().forEach(priceHierarchy -> priceHierarchy.setPriceInfoList(priceHierarchy.getPriceInfoList().stream().filter(priceInfo -> isPriceDatingValid(priceInfo, startDate, endDate)).collect(Collectors.toList())));
		return price;
	}

	private boolean isPriceDatingValid(final PriceInfo priceInfo, String startDate, String endDate) {
		return isPriceInfoStartingAfterDateAndEndingAfterDate(priceInfo, startDate, endDate) || isPriceInfoStartingBeforeDateAndEndingBeforeDate(priceInfo, startDate, endDate);
	}

	private boolean isPriceInfoStartingAfterDateAndEndingAfterDate(final PriceInfo priceInfo, final String startDate, final String endDate) {
		final String validFrom = priceInfo.getValidFrom();
		return DateUtility.dateIsAfterOrEqualsGivenDate(validFrom, startDate) && DateUtility.dateIsAfterOrEqualsGivenDate(endDate, validFrom);
	}

	private boolean isPriceInfoStartingBeforeDateAndEndingBeforeDate(final PriceInfo priceInfo, final String startDate, final String endDate) {
		return DateUtility.dateIsAfterOrEqualsGivenDate(startDate, priceInfo.getValidFrom()) && DateUtility.dateIsAfterOrEqualsGivenDate(priceInfo.getValidTo(), startDate);
	}
}
