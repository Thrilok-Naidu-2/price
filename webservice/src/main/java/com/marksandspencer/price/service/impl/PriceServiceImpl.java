package com.marksandspencer.price.service.impl;

import com.marksandspencer.price.component.PriceHelper;
import com.marksandspencer.price.component.retriever.PriceRetriever;
import com.marksandspencer.price.component.retriever.PriceRetrieverFactory;
import com.marksandspencer.price.configuration.Constant;
import com.marksandspencer.price.configuration.PriceConfig;
import com.marksandspencer.price.domain.PriceByCurrency;
import com.marksandspencer.price.domain.PriceByUnitOfPrice;
import com.marksandspencer.price.domain.PriceEnums;
import com.marksandspencer.price.domain.PriceHierarchy;
import com.marksandspencer.price.domain.PriceInfo;
import com.marksandspencer.price.domain.PriceListingByStartDate;
import com.marksandspencer.price.domain.RetailPrice;
import com.marksandspencer.price.exception.NoPriceFoundException;
import com.marksandspencer.price.mapper.PriceMapper;
import com.marksandspencer.price.repository.PriceRepository;
import com.marksandspencer.price.repository.PriceRepositoryImpl;
import com.marksandspencer.price.service.PriceService;
import com.marksandspencer.price.utility.CommonUtils;
import com.marksandspencer.price.utility.DateUtility;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import static org.apache.commons.lang3.StringUtils.isNotEmpty;

@Service
public class PriceServiceImpl implements PriceService {

	private final PriceRepository priceRepository;

    private PriceRepositoryImpl priceRepositoryImpl;

	private final PriceHelper priceHelper;

	private final PriceRetrieverFactory priceRetrieverFactory;

	private final Logger logger = LoggerFactory.getLogger(this.getClass());

	private PriceConfig priceConfig;

	public PriceServiceImpl(PriceRepository priceRepository, PriceHelper priceHelper, PriceRetrieverFactory priceRetrieverFactory, PriceConfig priceConfig, PriceRepositoryImpl priceRepositoryImpl) {
		this.priceRepository = priceRepository;
		this.priceHelper = priceHelper;
		this.priceRetrieverFactory = priceRetrieverFactory;
		this.priceConfig = priceConfig;
		this.priceRepositoryImpl = priceRepositoryImpl;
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
		boolean isStore = PriceEnums.Level.STORE == level;
		final String sapSiteCode = isStore ? CommonUtils.isSapSiteCode(nodeId) ? nodeId : priceRetriever.getMappedSiteCode(nodeId) : null;
		final String gln = isStore ? CommonUtils.isSapSiteCode(nodeId) ? priceRetriever.getMappedGln(sapSiteCode) : nodeId : null;
		if (filteredPrice == null) {
			throw new NoPriceFoundException("Price could not be found for product ID: " + productId + " and node ID: " + nodeId);
		}

        com.marksandspencer.price.domain.mapper.objects.Price mappedPrice = isStore ? PriceMapper.mapStorePrice(filteredPrice, gln, sapSiteCode) : PriceMapper.mapPrice(filteredPrice);
		return mappedPrice;
	}

	@Override
	public List<com.marksandspencer.price.domain.mapper.objects.Price> getPrices(final List<String> productIds, final PriceEnums.Level level, final String nodeId, final LocalDate startDate, final LocalDate endDate) {
		final PriceRetriever priceRetriever = priceRetrieverFactory.getPriceRetriever(level, false);
		final List<RetailPrice> nodePrices = priceRetriever.getPrices(productIds, nodeId);
		boolean isStore = PriceEnums.Level.STORE == level;
		final String sapSiteCode = isStore ? CommonUtils.isSapSiteCode(nodeId) ? nodeId : priceRetriever.getMappedSiteCode(nodeId) : null;
		final String gln = isStore ? CommonUtils.isSapSiteCode(nodeId) && PriceEnums.Level.STORE == level ? priceRetriever.getMappedGln(sapSiteCode) : nodeId : null;
		nodePrices.forEach(price -> filterPriceByActiveUnitofPrice(price));
		List<com.marksandspencer.price.domain.mapper.objects.Price> mappedPrices =  new ArrayList<>();
		List<RetailPrice> prices;
		if (CommonUtils.hasEmptyObjects(startDate, endDate)) {
			prices = nodePrices;

		} else {
			prices = nodePrices.stream().map(price -> filterPriceListByDate(price, startDate, endDate)).collect(Collectors.toList());
		}

		if (isStore) {
			prices.forEach((price) -> mappedPrices.add(PriceMapper.mapStorePrice(price, gln, sapSiteCode)));
		} else {
			prices.forEach((price) -> mappedPrices.add(PriceMapper.mapPrice(price)));
		}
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
        final String sapSiteCode = CommonUtils.isSapSiteCode(nodeId) ? nodeId : priceRetriever.getMappedSiteCode(nodeId);
        final String gln = CommonUtils.isSapSiteCode(nodeId) ? priceRetriever.getMappedGln(sapSiteCode) : nodeId;

		if (nodePrice != null) {
            price = PriceMapper.mapToCurrentPrice(nodePrice, gln, today, sapSiteCode);
		} else {
			price = new com.marksandspencer.price.domain.mapper.objects.current.Price();
		}

		return price;
	}

	private RetailPrice filterPriceListByDate(final RetailPrice price, final LocalDate startDate, final LocalDate endDate) {
		if (price != null && !CommonUtils.hasEmptyObjects(startDate, endDate)) {
			price.getPriceHierarchies().forEach(priceHierarchy -> processPriceByUnitOfPriceList(priceHierarchy, startDate, endDate));

		}
		return price;
	}

	private RetailPrice filterPriceByActiveUnitofPrice(final RetailPrice price) {
		if ( price != null ) {
			final List<PriceHierarchy> priceHierarchies = price.getPriceHierarchies().stream().map(priceHierarchy -> filterUnitOfPriceByActiveStatus(priceHierarchy)).collect(Collectors.toList());
			price.setPriceHierarchies(priceHierarchies);
		}
		return price;
	}


	public PriceHierarchy processPriceByUnitOfPriceList(PriceHierarchy priceHierarchy, final LocalDate startDate, final LocalDate endDate) {
		priceHierarchy.getPriceByUnitOfPriceList().forEach(priceByUnitOfPrice -> filterPriceByUnitOfPriceByDates(priceByUnitOfPrice, startDate, endDate));
		return priceHierarchy;
	}

	public PriceByUnitOfPrice filterPriceByUnitOfPriceByDates(final PriceByUnitOfPrice priceByUnitOfPrice, final LocalDate startDate, final LocalDate endDate) {
		final List<PriceByCurrency> priceByCurrencyList = priceByUnitOfPrice.getPriceByCurrency();
		final List<PriceByCurrency> filteredPriceByCurrencyList = priceByCurrencyList.stream().map(priceByCurrency -> filterPriceByCurrencyByDates(priceByCurrency, startDate, endDate)).collect(Collectors.toList());
		priceByUnitOfPrice.setPriceByCurrency(filteredPriceByCurrencyList);
		return priceByUnitOfPrice;
	}

	public PriceByCurrency filterPriceByCurrencyByDates(final PriceByCurrency priceByCurrency, final LocalDate startDate, final LocalDate endDate) {
		final List<PriceInfo> priceInfoList = priceByCurrency.getPriceInfoList();
		final List<PriceInfo> filteredPriceInfoList = priceInfoList.stream().filter(priceInfo -> isPriceDatingValid(priceInfo, startDate, endDate)).collect(Collectors.toList());

		priceByCurrency.setPriceInfoList(filteredPriceInfoList);
		return priceByCurrency;
	}

	public boolean isPriceDatingValid(final PriceInfo priceInfo, LocalDate startDate, LocalDate endDate) {
		return isPriceInfoStartingAfterDateAndEndingAfterDate(priceInfo, startDate, endDate) || isPriceInfoStartingBeforeDateAndEndingBeforeDate(priceInfo, startDate, endDate);
	}

	public boolean isPriceInfoStartingAfterDateAndEndingAfterDate(final PriceInfo priceInfo, final LocalDate startDate, final LocalDate endDate) {
		final LocalDate validFrom = priceInfo.getValidFrom();
		boolean startDateIsAfterOrEqualsValidFrom = DateUtility.dateIsAfterOrEqualsGivenDate(validFrom, startDate);
		boolean validFromIsAfterEndDate = DateUtility.dateIsAfterGivenDate(endDate, validFrom);
		return startDateIsAfterOrEqualsValidFrom && validFromIsAfterEndDate;
	}

	public boolean isPriceInfoStartingBeforeDateAndEndingBeforeDate(final PriceInfo priceInfo, final LocalDate startDate, final LocalDate endDate) {
		boolean validFromIsAfterOrEqualsStartDate = DateUtility.dateIsAfterOrEqualsGivenDate(startDate, priceInfo.getValidFrom());
		boolean startDateIsAfterValidTo = DateUtility.dateIsAfterGivenDate(priceInfo.getValidTo(), startDate);
		return validFromIsAfterOrEqualsStartDate && startDateIsAfterValidTo;
	}

	public PriceHierarchy filterUnitOfPriceByActiveStatus(final PriceHierarchy priceHierarchy) {
		final List<PriceByUnitOfPrice> filteredUnitOfPriceList =  priceHierarchy.getPriceByUnitOfPriceList().stream().filter(priceByUnitOfPrice -> null != priceByUnitOfPrice.isActive() && priceByUnitOfPrice.isActive()).collect(Collectors.toList());
		if (filteredUnitOfPriceList.size() > 1) {
			logger.error("More than one active unit of price found");
			throw new RuntimeException("Internal Server Error");
		} else {
			priceHierarchy.setPriceByUnitOfPriceList(filteredUnitOfPriceList);
		}
		return priceHierarchy;
	}

	public boolean isValidNodeId(String nodeId, PriceEnums.Level level, String priceType) {

		switch (level) {
			case STORE:
				return isValidStoreId(nodeId);
			case PRICELIST:
				return isValidPriceList(nodeId, priceType);
			case ORGANISATION:
				return true;
			default:
		}
		return false;
	}

	public boolean isValidStoreId(final String nodeId) {
		PriceRetriever priceRetriever = priceRetrieverFactory.getPriceRetriever(PriceEnums.Level.STORE, true);
		boolean notStoreId = null != nodeId ? nodeId.length() != 4 && nodeId.length() != 13 : true;
		if (notStoreId) {
			return false;
		} else if (CommonUtils.isSapSiteCode(nodeId)) {
			return null != priceRetriever.getMappedGln(nodeId);
		} else {
			return null != priceRetriever.getMappedSiteCode(nodeId);
		}
	}

	public boolean isValidPriceList(final String nodeId, final String priceType) {
		boolean isPriceListId = null != nodeId ? nodeId.length() == 2 : false;
		boolean isWholeSalePriceListId = Constant.WHOLESALE_PRICE.equals(priceType) && isPriceListId && Arrays.asList(Constant.whiteListPriceLists).contains(nodeId);
		boolean isRetailPriceListId = Constant.RETAIL_PRICE.equals(priceType) && isPriceListId && !Arrays.asList(Constant.whiteListPriceLists).contains(nodeId) && !priceConfig.getMinpricenodeid().contains(nodeId);
		boolean isMinPricePriceListId = isPriceListId && Constant.MIN_PRICE.equals(priceType) && priceConfig.getMinpricenodeid().contains(nodeId);
		return isWholeSalePriceListId || isRetailPriceListId || isMinPricePriceListId;
	}

	// new endpoint

	@Override
	public Page<PriceListingByStartDate> getPricesByStartDate(final PriceEnums.Level level, final String nodeId, final LocalDate startDate, final LocalDate endDate, final Pageable pageable) {
		final PriceRetriever priceRetriever = priceRetrieverFactory.getPriceRetriever(level, false);
		final Page<PriceListingByStartDate> priceListResponse = priceRetriever.getPricesByStartDate(nodeId, startDate, endDate, pageable);
		return priceListResponse;
	}


	@Override
	public Page<com.marksandspencer.price.domain.mapper.objects.Price> getPriceListingByLastUpdateddDate(Pageable pageable, String updatedFromDate, String updatedToDate) {
		Page<RetailPrice> pageProduct = null;
		if (isNotEmpty(updatedFromDate) || isNotEmpty(updatedToDate)) {

			final Optional<Instant> updatedFrom = Optional.ofNullable(DateUtility.getInstantFromParsedDate(updatedFromDate));
			final Optional<Instant> updatedTo = Optional.ofNullable(DateUtility.getInstantFromParsedDate(updatedToDate));

			pageProduct = priceRepositoryImpl.listPricesByLastUpdatedSource(updatedFrom, updatedTo, pageable);
		} else {
			pageProduct = priceRepository.findAll(pageable);
		}
		List<com.marksandspencer.price.domain.mapper.objects.Price> mappedPriceList = new ArrayList<>();
		for (RetailPrice retailPrice : pageProduct) {
			com.marksandspencer.price.domain.mapper.objects.Price mappedPrice = PriceMapper.mapPrice(retailPrice);
			mappedPriceList.add(mappedPrice);
		}
		final Page<com.marksandspencer.price.domain.mapper.objects.Price> page = new PageImpl<>(mappedPriceList);
		return page;
	}

}