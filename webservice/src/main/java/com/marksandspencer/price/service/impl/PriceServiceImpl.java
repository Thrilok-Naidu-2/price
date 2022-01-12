package com.marksandspencer.price.service.impl;

import com.marksandspencer.price.component.PriceHelper;
import com.marksandspencer.price.component.retriever.PriceRetriever;
import com.marksandspencer.price.component.retriever.PriceRetrieverFactory;
import com.marksandspencer.price.configuration.Constant;
import com.marksandspencer.price.configuration.PriceConfig;
import com.marksandspencer.price.domain.FuturePriceListingByStartDate;
import com.marksandspencer.price.domain.PriceByCurrency;
import com.marksandspencer.price.domain.PriceByUnitOfPrice;
import com.marksandspencer.price.domain.PriceEnums;
import com.marksandspencer.price.domain.PriceHierarchy;
import com.marksandspencer.price.domain.PriceInfo;
import com.marksandspencer.price.domain.PriceListingByStartDate;
import com.marksandspencer.price.domain.RetailPrice;
import com.marksandspencer.price.domain.mapper.objects.current.Price;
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
import java.time.temporal.ChronoUnit;
import java.util.Optional;
import java.util.List;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Objects;
import java.util.Arrays;
import java.util.stream.Collectors;

import static com.marksandspencer.price.configuration.Constant.LAST_RETAIL_PRICE_NOT_FOUND;
import static com.marksandspencer.price.domain.PriceEnums.ConditionTypeSap.VKP0;
import static org.apache.commons.lang3.StringUtils.isNotEmpty;

@Service
public class PriceServiceImpl implements PriceService {

    public static final String PRICE_COULD_NOT_BE_FOUND_FOR_PRODUCT_ID = "Price could not be found for product ID: ";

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
            filteredPrice = filterPriceByActiveUnitOfPrice(price);
        } else {
            throw new NoPriceFoundException("Price for product with id " + productId + " was not found.");
        }
        RetailPrice priceWithoutEmptyPriceInfo = filterPriceByEmptyPriceInfoList(filteredPrice);
        if (priceWithoutEmptyPriceInfo == null) {
            throw new NoPriceFoundException(PRICE_COULD_NOT_BE_FOUND_FOR_PRODUCT_ID + productId);
        }
        com.marksandspencer.price.domain.mapper.objects.Price mappedPrice = PriceMapper.mapPrice(priceWithoutEmptyPriceInfo);
        return mappedPrice;
    }

    @Override
    public com.marksandspencer.price.domain.mapper.objects.Price getPrice(final String productId, final PriceEnums.Level level, final String nodeId, final LocalDate startDate, final LocalDate endDate) {
        final PriceRetriever priceRetriever = priceRetrieverFactory.getPriceRetriever(level, false);
        final RetailPrice nodePrice = priceRetriever.getPrice(productId, nodeId);
        final RetailPrice activeUnitOfPrice = filterPriceByActiveUnitOfPrice(nodePrice);
        final RetailPrice filteredPrice = filterPriceListByDate(activeUnitOfPrice, startDate, endDate);
        //if (filteredPrice == null || !hasValidPriceHierarchyByDate(activeUnitOfPrice, startDate, endDate)) {
        if (filteredPrice == null) {
            throw new NoPriceFoundException(PRICE_COULD_NOT_BE_FOUND_FOR_PRODUCT_ID + productId + " and node ID: " + nodeId);
        }
        RetailPrice priceWithoutEmptyPriceInfo = filterPriceByEmptyPriceInfoList(filteredPrice);

        if (priceWithoutEmptyPriceInfo == null) {
            throw new NoPriceFoundException(PRICE_COULD_NOT_BE_FOUND_FOR_PRODUCT_ID + productId + " and node ID: " + nodeId);
        }
        com.marksandspencer.price.domain.mapper.objects.Price mappedPrice = PriceMapper.mapPrice(priceWithoutEmptyPriceInfo);
        return mappedPrice;
    }

    @Override
    public List<com.marksandspencer.price.domain.mapper.objects.Price> getPrices(final List<String> productIds, final PriceEnums.Level level, final String nodeId, final LocalDate startDate, final LocalDate endDate) {
        final PriceRetriever priceRetriever = priceRetrieverFactory.getPriceRetriever(level, false);
        final List<RetailPrice> nodePrices = priceRetriever.getPrices(productIds, nodeId);
        nodePrices.forEach(price -> filterPriceByActiveUnitOfPrice(price));

        nodePrices.forEach(price -> {
            RetailPrice priceWithoutEmptyPriceInfo = filterPriceByEmptyPriceInfoList(price);
            if (priceWithoutEmptyPriceInfo == null) {
                throw new NoPriceFoundException(PRICE_COULD_NOT_BE_FOUND_FOR_PRODUCT_ID + price.getProductId() + " and node ID: " + nodeId);
            }
        });

        List<com.marksandspencer.price.domain.mapper.objects.Price> mappedPrices = new ArrayList<>();
        List<RetailPrice> prices;
        if (CommonUtils.hasEmptyObjects(startDate, endDate)) {
            prices = nodePrices;

        } else {
            //TODO
//            logger.info("nodePrices size.. " + nodePrices.size());
//            if (!nodePrices.isEmpty()) {
//                RetailPrice retailPrice = nodePrices.get(0);
//                for (PriceHierarchy priceHierarchy : retailPrice.getPriceHierarchies()) {
//                    logger.info("nodeId " + priceHierarchy.getNodeId());
//                    logger.info("size" + priceHierarchy.getPriceByUnitOfPriceList().get(0).getPriceByCurrency().get(0).getPriceInfoList().size());
//                }
//
//            }

            prices = nodePrices.stream().filter(price -> hasValidPriceHierarchyByDate(price, startDate, endDate)).map(price -> filterPriceListByDate(price, startDate, endDate)).collect(Collectors.toList());
            logger.info("nodePrices size.. " + nodePrices.size());
//            if (!prices.isEmpty()) {
//                RetailPrice retailPrice = prices.get(0);
//                for (PriceHierarchy priceHierarchy : retailPrice.getPriceHierarchies()) {
//                    logger.info("nodeId " + priceHierarchy.getNodeId());
//                    logger.info("size" + priceHierarchy.getPriceByUnitOfPriceList().get(0).getPriceByCurrency().get(0).getPriceInfoList().size());
//                }
//
//            }
        }
        logger.info("prices size.. " + prices.size());

//        prices.removeIf(retailPrice -> retailPrice == null);
        //handleNullOrEmptyRetailPriceList(prices, nodeId);
        logger.info("prices size after.. " + prices.size());

        prices.forEach((price) -> mappedPrices.add(PriceMapper.mapPrice(price)));

        return mappedPrices;
    }

    @Override
    public com.marksandspencer.price.domain.mapper.objects.current.Price getCurrentPrice(String productId, PriceEnums.Level level, String nodeId, LocalDate today) {
        final PriceRetriever priceRetriever = priceRetrieverFactory.getPriceRetriever(level, true);
        RetailPrice nodePrice = priceRetriever.getPrice(productId, nodeId);
        filterPriceByActiveUnitOfPrice(nodePrice);

        if (!CommonUtils.isEmptyObject(today)) {
            nodePrice = filterPriceListByCurrentDate(nodePrice, today, today);
        }

        com.marksandspencer.price.domain.mapper.objects.current.Price price = null;
        if (nodePrice != null) {
            price = PriceMapper.mapToCurrentPrice(nodePrice, today);
        } else {
            price = new com.marksandspencer.price.domain.mapper.objects.current.Price();
        }
        if (price == null) {
            throw new NoPriceFoundException("Price for product with id " + productId + " was not found for date " + today);
        }

        return price;
    }

    private RetailPrice filterPriceListByDate(final RetailPrice price, final LocalDate startDate, final LocalDate endDate) {
        if (price != null && !CommonUtils.hasEmptyObjects(startDate, endDate)) {
            price.getPriceHierarchies().forEach(priceHierarchy -> processPriceByUnitOfPriceList(priceHierarchy, startDate, endDate));

        }
        if (price != null) {
            price.getPriceHierarchies().removeIf(priceHierarchy -> priceHierarchy == null);
            if (price.getPriceHierarchies().isEmpty()) {
                return null;
            }
        }
        return price;
    }

    private RetailPrice filterPriceListByCurrentDate(final RetailPrice price, final LocalDate startDate, final LocalDate endDate) {
        if (price != null && !CommonUtils.hasEmptyObjects(startDate, endDate)) {
            price.getPriceHierarchies().forEach(priceHierarchy -> processCurrentPriceByUnitOfPriceList(priceHierarchy, startDate, endDate));

        }
        return price;
    }

    private boolean hasValidPriceHierarchyByDate(final RetailPrice price, final LocalDate startDate, final LocalDate endDate) {
        if (price != null && !CommonUtils.hasEmptyObjects(startDate, endDate)) {
            for (PriceHierarchy priceHierarchy : price.getPriceHierarchies()) {
                return hasValidPriceByUnitOfPrice(startDate, endDate, priceHierarchy);
            }

        }
        return true;
    }

    private boolean hasValidPriceByUnitOfPrice(LocalDate startDate, LocalDate endDate, PriceHierarchy priceHierarchy) {
        for (PriceByUnitOfPrice priceByUnitOfPrice : priceHierarchy.getPriceByUnitOfPriceList()) {
            if (hasValidPriceByCurrency(startDate, endDate, priceByUnitOfPrice)) {
                return true;
            }
        }
        return false;
    }

    private boolean hasValidPriceByCurrency(LocalDate startDate, LocalDate endDate, PriceByUnitOfPrice priceByUnitOfPrice) {
        for (PriceByCurrency priceByCurrency : priceByUnitOfPrice.getPriceByCurrency()) {
            if (hasValidPriceInfo(startDate, endDate, priceByCurrency)) {
                return true;
            }
        }
        return false;
    }

    private boolean hasValidPriceInfo(LocalDate startDate, LocalDate endDate, PriceByCurrency priceByCurrency) {
        for (PriceInfo priceInfo : priceByCurrency.getPriceInfoList()) {
            if (isPriceDatingValid(priceInfo, startDate, endDate)) {
                return true;
            }
        }
        return false;
    }

    private RetailPrice filterPriceByActiveUnitOfPrice(final RetailPrice price) {
        if (price != null) {
            final List<PriceHierarchy> priceHierarchies = price.getPriceHierarchies().stream().map(priceHierarchy -> filterUnitOfPriceByActiveStatus(priceHierarchy)).collect(Collectors.toList());
            price.setPriceHierarchies(priceHierarchies);
        }
        return price;
    }

    private RetailPrice filterPriceByEmptyPriceInfoList(final RetailPrice price) {
        RetailPrice retailPrice = price;
        if (price != null) {
            final List<PriceHierarchy> priceHierarchies = price.getPriceHierarchies().stream().map(priceHierarchy -> filterUnitOfPriceByEmptyPriceInfoList(priceHierarchy)).collect(Collectors.toList());
            logger.info("Size of hier" + priceHierarchies.size());
            for (PriceHierarchy priceHierarchy : priceHierarchies) {
                logger.info("hier info" + priceHierarchy.getPriceByUnitOfPriceList());
            }
            priceHierarchies.removeIf(priceHierarchy -> priceHierarchy.getPriceByUnitOfPriceList() == null);
            logger.info("Size of hier after" + priceHierarchies.size());
            if (!priceHierarchies.isEmpty()) {
                retailPrice.setPriceHierarchies(priceHierarchies);
            } else {
                retailPrice = null;
            }
        }
        return retailPrice;
    }

    private void handleNullOrEmptyRetailPriceList(List retailPrice, String nodeId) {

        if (null == retailPrice || retailPrice.size() == 0) {
            throw new NoPriceFoundException("Price could not be found for the given product IDs and node ID: " + nodeId);
        }
    }


    public PriceHierarchy processPriceByUnitOfPriceList(PriceHierarchy priceHierarchy, final LocalDate startDate, final LocalDate endDate) {
        priceHierarchy.getPriceByUnitOfPriceList().forEach(priceByUnitOfPrice -> filterPriceByUnitOfPriceByDates(priceByUnitOfPrice, startDate, endDate));
        priceHierarchy.getPriceByUnitOfPriceList().removeIf(priceByUnitOfPrice -> priceByUnitOfPrice == null);
        if (priceHierarchy.getPriceByUnitOfPriceList().isEmpty()) {
            return null;
        }
        return priceHierarchy;
    }

    public PriceHierarchy processCurrentPriceByUnitOfPriceList(PriceHierarchy priceHierarchy, final LocalDate startDate, final LocalDate endDate) {
        priceHierarchy.getPriceByUnitOfPriceList().forEach(priceByUnitOfPrice -> filterCurrentPriceByUnitOfPriceByDates(priceByUnitOfPrice, startDate, endDate));
        return priceHierarchy;
    }

    public PriceByUnitOfPrice filterPriceByUnitOfPriceByDates(final PriceByUnitOfPrice priceByUnitOfPrice, final LocalDate startDate, final LocalDate endDate) {
        final List<PriceByCurrency> priceByCurrencyList = priceByUnitOfPrice.getPriceByCurrency();
        final List<PriceByCurrency> filteredPriceByCurrencyList = priceByCurrencyList.stream().map(priceByCurrency -> filterPriceByCurrencyByDates(priceByCurrency, startDate, endDate)).collect(Collectors.toList());
        filteredPriceByCurrencyList.removeIf(priceByCurrency -> priceByCurrency == null);
        if (filteredPriceByCurrencyList.isEmpty()) {
            return null;
        }
        priceByUnitOfPrice.setPriceByCurrency(filteredPriceByCurrencyList);
        return priceByUnitOfPrice;
    }

    public PriceByUnitOfPrice filterCurrentPriceByUnitOfPriceByDates(final PriceByUnitOfPrice priceByUnitOfPrice, final LocalDate startDate, final LocalDate endDate) {
        final List<PriceByCurrency> priceByCurrencyList = priceByUnitOfPrice.getPriceByCurrency();
        final List<PriceByCurrency> filteredPriceByCurrencyList = priceByCurrencyList.stream().map(priceByCurrency -> filterCurrentPriceByCurrencyByDates(priceByCurrency, startDate, endDate)).collect(Collectors.toList());
        priceByUnitOfPrice.setPriceByCurrency(filteredPriceByCurrencyList);
        return priceByUnitOfPrice;
    }

    public PriceByCurrency filterPriceByCurrencyByDates(final PriceByCurrency priceByCurrency, final LocalDate startDate, final LocalDate endDate) {
        final List<PriceInfo> priceInfoList = priceByCurrency.getPriceInfoList();

        if (priceInfoList.isEmpty()) {
            return null;
        }
        final List<PriceInfo> filteredPriceInfoList = priceInfoList.stream().filter(priceInfo -> isPriceDatingValid(priceInfo, startDate, endDate)).collect(Collectors.toList());

        priceByCurrency.setPriceInfoList(filteredPriceInfoList);
        return priceByCurrency;
    }

    public PriceByCurrency filterCurrentPriceByCurrencyByDates(final PriceByCurrency priceByCurrency, final LocalDate startDate, final LocalDate endDate) {
        final List<PriceInfo> priceInfoList = priceByCurrency.getPriceInfoList();
        if (priceInfoList.isEmpty()) {
            throw new NoPriceFoundException("Price could not be found for the given product ID and node ID");
        } else {
            final List<PriceInfo> filteredPriceInfoList = priceInfoList.stream().filter(priceInfo -> isCurrentPriceDatingValid(priceInfo, startDate, endDate)).collect(Collectors.toList());

            priceByCurrency.setPriceInfoList(filteredPriceInfoList);
            return priceByCurrency;
        }
    }

    public boolean isPriceDatingValid(final PriceInfo priceInfo, LocalDate startDate, LocalDate endDate) {
        boolean var1 = isPriceInfoStartingAfterDateAndEndingAfterDate(priceInfo, startDate, endDate);
        boolean var2 = isPriceInfoStartingBeforeDateAndEndingBeforeDate(priceInfo, startDate, endDate);
        logger.info("\n\nisPriceInfoStartingAfterDateAndEndingAfterDate(priceInfo, startDate, endDate)" + var1);
        logger.info("isPriceInfoStartingBeforeDateAndEndingBeforeDate(priceInfo, startDate, endDate)" + var2 + "\n\n");
        return isPriceInfoStartingAfterDateAndEndingAfterDate(priceInfo, startDate, endDate) || isPriceInfoStartingBeforeDateAndEndingBeforeDate(priceInfo, startDate, endDate);
    }

    public boolean isCurrentPriceDatingValid(final PriceInfo priceInfo, LocalDate startDate, LocalDate endDate) {
        boolean var1 = isPriceInfoStartingAfterDateAndEndingAfterDate(priceInfo, startDate, endDate);
        boolean var2 = isPriceInfoStartingBeforeDateAndEndingBeforeDate(priceInfo, startDate, endDate);
        logger.info("\n\nisPriceInfoStartingAfterDateAndEndingAfterDate(priceInfo, startDate, endDate)" + var1);
        logger.info("isPriceInfoStartingBeforeDateAndEndingBeforeDate(priceInfo, startDate, endDate)" + var2 + "\n\n");
        return isPriceInfoStartingAfterDateAndEndingAfterDate(priceInfo, startDate, endDate) || isCurrentPriceInfoStartingBeforeDateAndEndingBeforeDate(priceInfo, startDate, endDate);
    }

    public boolean isPriceInfoStartingAfterDateAndEndingAfterDate(final PriceInfo priceInfo, final LocalDate startDate, final LocalDate endDate) {
        final LocalDate validFrom = priceInfo.getValidFrom();
        logger.info("ValidFrom  " + validFrom);
        boolean startDateIsAfterOrEqualsValidFrom = DateUtility.dateIsAfterOrEqualsGivenDate(validFrom, startDate);
        boolean validFromIsAfterEndDate = DateUtility.dateIsAfterGivenDate(endDate, validFrom);

        logger.info("startDateIsAfterOrEqualsValidFrom  " + startDateIsAfterOrEqualsValidFrom);

        logger.info("validFromIsAfterEndDate  " + validFromIsAfterEndDate);
        return startDateIsAfterOrEqualsValidFrom && validFromIsAfterEndDate;
    }

    public boolean isPriceInfoStartingBeforeDateAndEndingBeforeDate(final PriceInfo priceInfo, final LocalDate startDate, final LocalDate endDate) {
        boolean validFromIsAfterOrEqualsStartDate = DateUtility.dateIsAfterOrEqualsGivenDate(startDate, priceInfo.getValidFrom());
        boolean startDateIsAfterValidTo = DateUtility.dateIsAfterGivenDate(priceInfo.getValidTo(), startDate);
        logger.info("isPriceInfoStartingBeforeDateAndEndingBeforeDate \t validFromIsAfterOrEqualsStartDate  " + validFromIsAfterOrEqualsStartDate);

        logger.info("isPriceInfoStartingBeforeDateAndEndingBeforeDate \t startDateIsAfterValidTo  " + startDateIsAfterValidTo);


        return validFromIsAfterOrEqualsStartDate && startDateIsAfterValidTo;
    }

    public boolean isCurrentPriceInfoStartingBeforeDateAndEndingBeforeDate(final PriceInfo priceInfo, final LocalDate startDate, final LocalDate endDate) {
        boolean validFromIsAfterOrEqualsStartDate = DateUtility.dateIsAfterOrEqualsGivenDate(startDate, priceInfo.getValidFrom());
        boolean startDateIsAfterValidTo = DateUtility.dateIsAfterOrEqualsGivenDate(priceInfo.getValidTo(), startDate);
        logger.info("isPriceInfoStartingBeforeDateAndEndingBeforeDate \t validFromIsAfterOrEqualsStartDate  " + validFromIsAfterOrEqualsStartDate);

        logger.info("isPriceInfoStartingBeforeDateAndEndingBeforeDate \t startDateIsAfterValidTo  " + startDateIsAfterValidTo);


        return validFromIsAfterOrEqualsStartDate && startDateIsAfterValidTo;
    }

    public PriceHierarchy filterUnitOfPriceByActiveStatus(final PriceHierarchy priceHierarchy) {
        final List<PriceByUnitOfPrice> filteredUnitOfPriceList = priceHierarchy.getPriceByUnitOfPriceList().stream().filter(priceByUnitOfPrice -> null != priceByUnitOfPrice.isActive() && priceByUnitOfPrice.isActive()).collect(Collectors.toList());
        if (filteredUnitOfPriceList.size() > 1) {
            logger.error("More than one active unit of price found");
            throw new RuntimeException("Internal Server Error");
        } else {
            priceHierarchy.setPriceByUnitOfPriceList(filteredUnitOfPriceList);
        }
        return priceHierarchy;
    }

    public PriceHierarchy filterUnitOfPriceByEmptyPriceInfoList(final PriceHierarchy priceHierarchy) {
        PriceHierarchy filteredHierarchy = new PriceHierarchy();
        final List<PriceByUnitOfPrice> unitOfPriceList = priceHierarchy.getPriceByUnitOfPriceList().stream().map(priceByUnitOfPrice -> filterCurrencyByEmptyPriceInfoList(priceByUnitOfPrice)).collect(Collectors.toList());
        for (PriceByUnitOfPrice priceByUnitOfPrice : unitOfPriceList) {
            logger.info("priceByUnitOfPrice" + priceByUnitOfPrice);
        }
        logger.info("unitOfPriceList size before" + unitOfPriceList.size());
        unitOfPriceList.removeIf(Objects::isNull);
        logger.info("unitOfPriceList size after" + unitOfPriceList.size());
        if (unitOfPriceList.isEmpty()) {
            priceHierarchy.setPriceByUnitOfPriceList(null);
        } else {
            priceHierarchy.setPriceByUnitOfPriceList(unitOfPriceList);
        }
        logger.info("filterUnitOfPriceByEmptyPriceInfoList" + priceHierarchy.getPriceByUnitOfPriceList());
        return priceHierarchy;
    }

    public PriceByUnitOfPrice filterCurrencyByEmptyPriceInfoList(final PriceByUnitOfPrice priceByUnitOfPrice) {
        PriceByUnitOfPrice filteredPriceByUnitOfPrice = new PriceByUnitOfPrice();
        final List<PriceByCurrency> filteredPriceByCurrency = priceByUnitOfPrice.getPriceByCurrency().stream().filter(priceByCurrency -> !priceByCurrency.getPriceInfoList().isEmpty()).collect(Collectors.toList());
        if (filteredPriceByCurrency.isEmpty()) {
            logger.info("priceInfoList is empty");
        } else {
            filteredPriceByUnitOfPrice.setPriceByCurrency(filteredPriceByCurrency);
        }
        logger.info("before");
        logger.info("filteredPriceByCurrency" + filteredPriceByCurrency);
        // logger.info("currency" + filteredPriceByCurrency.get(0).getCurrency());
        //logger.info("priceInfolist" + filteredPriceByCurrency.get(0).getPriceInfoList());
        logger.info("after");

        if (filteredPriceByUnitOfPrice.getPriceByCurrency() != null) {
            filteredPriceByUnitOfPrice.setUnitOfPrice(priceByUnitOfPrice.getUnitOfPrice());
            logger.info("returning non null..");
            return priceByUnitOfPrice;
        } else {
            logger.info("returning null..");
            return null;
        }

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
        boolean notStoreId = null != nodeId ? nodeId.length() != 4 && nodeId.length() != 13 : true;
        if (notStoreId) {
            return false;
        } else if (CommonUtils.isSapSiteCode(nodeId)) {
            return null != priceHelper.getGln(nodeId);
        } else {
            return null != priceHelper.getSapSiteCode(nodeId);
        }
    }

    public boolean isValidPriceList(final String nodeId, final String priceType) {
        boolean isPriceListId = null != nodeId ? nodeId.length() == 2 : false;
        boolean isWholeSalePriceListId = Constant.WHOLESALE_PRICE.equals(priceType) && isPriceListId && Arrays.asList(Constant.whiteListPriceLists).contains(nodeId);
        boolean isRetailPriceListId = Constant.RETAIL_PRICE.equals(priceType) && isPriceListId && !Arrays.asList(Constant.whiteListPriceLists).contains(nodeId) && !priceConfig.getMinpricenodeid().contains(nodeId);
        boolean isMinPricePriceListId = isPriceListId && Constant.MIN_PRICE.equals(priceType) && priceConfig.getMinpricenodeid().contains(nodeId);
        return isWholeSalePriceListId || isRetailPriceListId || isMinPricePriceListId;
    }

    public boolean isValidOrganisation(final String nodeId, final String priceType) {
        boolean isPriceListId = null != nodeId;
        boolean isRetailPriceListId = Constant.RETAIL_PRICE.equals(priceType) && isPriceListId && Arrays.asList(Constant.organisationNodeIds).contains(nodeId);
        return isRetailPriceListId;
    }

    @Override
    public boolean isValidStartDateRange(final LocalDate startDate, final LocalDate endDate) {
        final boolean isStartDateBeforeEndDate = !startDate.isAfter(endDate);
        final long daysBetweenDates = ChronoUnit.DAYS.between(startDate, endDate);
        return isStartDateBeforeEndDate && daysBetweenDates <= priceConfig.getMaximumDaysForEffectiveFrom();
    }


    @Override
    public boolean isValidStartDateRangeForFuturePrice(final LocalDate startDate, final LocalDate endDate) {
        final boolean isStartDateBeforeEndDate = !startDate.isAfter(endDate);
        final long daysBetweenDates = ChronoUnit.DAYS.between(startDate, endDate);

        LocalDate currentDate = LocalDate.now();
        boolean pastDateCheck = startDate.compareTo(currentDate) < 0 || endDate.compareTo(currentDate) < 0;
        return isStartDateBeforeEndDate && daysBetweenDates <= priceConfig.getMaximumDaysForFuturePrice() && !pastDateCheck;
    }

    // new endpoint

    @Override
    public Page<PriceListingByStartDate> getPricesByStartDate(final PriceEnums.Level level, final String nodeId, final LocalDate startDate, final LocalDate endDate, final Pageable pageable) {
        final PriceRetriever priceRetriever = priceRetrieverFactory.getPriceRetriever(level, false);
        final Page<PriceListingByStartDate> priceListResponse = priceRetriever.getPricesByStartDate(nodeId, startDate, endDate, pageable);
        return priceListResponse;
    }

    @Override
    public Page<FuturePriceListingByStartDate> getFuturePriceByStartDate(final PriceEnums.AssortmentListTypeTarget assortmentListType, final PriceEnums.Level level, final String nodeId, final LocalDate startDate, final LocalDate endDate, final Pageable pageable) {
        final PriceRetriever priceRetriever = priceRetrieverFactory.getPriceRetriever(level, false);
        final Page<FuturePriceListingByStartDate> priceListResponse = priceRetriever.getFuturePriceByStartDate(assortmentListType, nodeId, startDate, endDate, pageable);
        return priceListResponse;
    }


    @Override
    public Page<com.marksandspencer.price.domain.mapper.objects.Price> getPriceListingByLastUpdatedDate(String updatedFromDate, String updatedToDate, Pageable pageable) {
        Page<RetailPrice> pagePrice = null;
        if (isNotEmpty(updatedFromDate) || isNotEmpty(updatedToDate)) {

            final Optional<Instant> updatedFrom = Optional.ofNullable(DateUtility.getInstantFromParsedDate(updatedFromDate));
            final Optional<Instant> updatedTo = Optional.ofNullable(DateUtility.getInstantFromParsedDate(updatedToDate));

            pagePrice = priceRepositoryImpl.listPricesByLastUpdatedSource(updatedFrom, updatedTo, pageable);
        } else {
            pagePrice = priceRepository.findAll(pageable);
        }
        List<com.marksandspencer.price.domain.mapper.objects.Price> mappedPriceList = new ArrayList<>();
        for (RetailPrice retailPrice : pagePrice) {
            com.marksandspencer.price.domain.mapper.objects.Price mappedPrice = PriceMapper.mapPrice(retailPrice);
            mappedPriceList.add(mappedPrice);
        }
        final Page<com.marksandspencer.price.domain.mapper.objects.Price> page = new PageImpl<>(mappedPriceList);
        return page;
    }

    @Override
    public Price getLastRetailPrice(final String productId, final PriceEnums.Level level, final String nodeId, final LocalDate today) {
        final PriceRetriever priceRetriever = priceRetrieverFactory.getPriceRetriever(level, true);
        RetailPrice nodePrice = priceRetriever.getPrice(productId, nodeId);
        com.marksandspencer.price.domain.mapper.objects.current.Price price = null;
        com.marksandspencer.price.domain.mapper.objects.current.LastRetailPrice lastRetailPrice;
        if (nodePrice != null) {
            List<PriceInfo> referencePriceInfoList = formReferencePriceInfoList(nodePrice);
            filterPriceByActiveUnitOfPrice(nodePrice);
            Boolean result = isMarkdownPrice(filterPriceListByCurrentDate(nodePrice, today, today));
            if (result) {
                String lastRetailPriceValue = findValidLastRetailPrice(priceRetriever.getPrice(productId, nodeId), referencePriceInfoList, false, LAST_RETAIL_PRICE_NOT_FOUND);
                lastRetailPrice = PriceMapper.mapToLastRetailPrice(filterPriceListByCurrentDate(nodePrice, today, today), lastRetailPriceValue, today);
                price = lastRetailPrice;
            } else {
                price = PriceMapper.mapToCurrentPrice(nodePrice, today);
            }
        } else {
            price = new com.marksandspencer.price.domain.mapper.objects.current.Price();
        }
        if (price == null) {
            throw new NoPriceFoundException("Price for product with id " + productId + " was not found for date " + today);
        }
        return price;
    }

    public String findValidLastRetailPrice(final RetailPrice price, final List<PriceInfo> priceInfoList, final Boolean condition, final String retailPrice) {
        Boolean lastRetailPriceCondition = condition;
        String lastRetailPrice = retailPrice;
        LocalDate lastRetailPriceDate;
        if (price.getPriceHierarchies().get(0).getPriceByUnitOfPriceList() != null && !lastRetailPriceCondition) {
            PriceByUnitOfPrice priceByUnitOfPrice = price.getPriceHierarchies().get(0).getPriceByUnitOfPriceList().get(0);
            if (priceByUnitOfPrice.getPriceByCurrency() != null && !priceByUnitOfPrice.getPriceByCurrency().get(0).getPriceInfoList().isEmpty()) {
                for (PriceInfo filteredPriceInfo : priceByUnitOfPrice.getPriceByCurrency().get(0).getPriceInfoList()) {
                    for (PriceInfo referencePriceInfo : priceInfoList) {
                        lastRetailPriceDate = filteredPriceInfo.getValidFrom().minusDays(1);
                        if (lastRetailPriceDate.compareTo(referencePriceInfo.getValidTo()) == 0) {
                            if (referencePriceInfo.getConditionTypeSap() == VKP0) {
                                filteredPriceInfo.setValidFrom(referencePriceInfo.getValidFrom());
                                if (!referencePriceInfo.isMarkdownIndicator()) {
                                    lastRetailPrice = referencePriceInfo.getAmount();
                                    findValidLastRetailPrice(price, priceInfoList, true, lastRetailPrice);
                                }
                            }
                        }
                    }
                }
            }
        }
        return lastRetailPrice.isEmpty() ? LAST_RETAIL_PRICE_NOT_FOUND : lastRetailPrice;
    }

    private List<PriceInfo> formReferencePriceInfoList(final RetailPrice price) {
        List<PriceInfo> priceInfoList = new ArrayList<>();
        if (price.getPriceHierarchies().get(0).getPriceByUnitOfPriceList() != null) {
            PriceByUnitOfPrice priceByUnitOfPrice = price.getPriceHierarchies().get(0).getPriceByUnitOfPriceList().get(0);
            if (priceByUnitOfPrice.getPriceByCurrency() != null && !priceByUnitOfPrice.getPriceByCurrency().get(0).getPriceInfoList().isEmpty()) {
                priceInfoList.addAll(priceByUnitOfPrice.getPriceByCurrency().get(0).getPriceInfoList());
            }
        }
        return priceInfoList;
    }

    private Boolean isMarkdownPrice(final RetailPrice price) {
        Boolean condition = false;
        if (price.getPriceHierarchies().get(0).getPriceByUnitOfPriceList() != null && !price.getPriceHierarchies().get(0).getPriceByUnitOfPriceList().isEmpty()) {
            PriceByUnitOfPrice priceByUnitOfPrice = price.getPriceHierarchies().get(0).getPriceByUnitOfPriceList().get(0);
            if (priceByUnitOfPrice.getPriceByCurrency() != null && !priceByUnitOfPrice.getPriceByCurrency().get(0).getPriceInfoList().isEmpty()) {
                for (PriceInfo filteredPriceInfo : priceByUnitOfPrice.getPriceByCurrency().get(0).getPriceInfoList()) {
                    condition = filteredPriceInfo.isMarkdownIndicator();
                }
            }
        }
        return condition;
    }

    @Override
    public List<com.marksandspencer.price.domain.mapper.objects.Price> getPricesByLastRetailPrice(final List<String> productIds, final PriceEnums.Level level, final String nodeId, final LocalDate startDate, final LocalDate endDate) {
        final PriceRetriever priceRetriever = priceRetrieverFactory.getPriceRetriever(level, false);
        final List<RetailPrice> nodePrices = priceRetriever.getPrices(productIds, nodeId);
        nodePrices.forEach(price -> filterPriceByActiveUnitOfPrice(price));

        //tODO
        nodePrices.forEach(price -> {
            RetailPrice priceWithoutEmptyPriceInfo = filterPriceByEmptyPriceInfoList(price);
            if (priceWithoutEmptyPriceInfo == null) {
                throw new NoPriceFoundException(PRICE_COULD_NOT_BE_FOUND_FOR_PRODUCT_ID + price.getProductId() + " and node ID: " + nodeId);
            }
        });

        List<RetailPrice> prices;

        List<com.marksandspencer.price.domain.mapper.objects.Price> retailPriceList = new ArrayList<>();
        prices = nodePrices.stream().filter(price -> hasValidPriceHierarchyByDate(price, startDate, endDate)).map(price -> filterPriceListByDate(price, startDate, endDate)).collect(Collectors.toList());
        for (RetailPrice filteredPrice : prices) {
            for (RetailPrice refPrice : priceRetriever.getPrices(productIds, nodeId)) {
                if (filteredPrice.getProductId().equals(refPrice.getProductId())) {
                    String lastRetailPriceValue = findValidLastRetailPrice(filteredPrice, refPrice.getPriceHierarchies().get(0).getPriceByUnitOfPriceList().get(0).getPriceByCurrency().get(0).getPriceInfoList(), false, LAST_RETAIL_PRICE_NOT_FOUND);
                    retailPriceList.add(PriceMapper.mapLastRetailPrice(filteredPrice, lastRetailPriceValue));
                }
            }
        }
        retailPriceList.removeIf(Objects::isNull);
        //handleNullOrEmptyRetailPriceList(retailPriceList, nodeId);
        return retailPriceList;
    }

    @Override
    public List<com.marksandspencer.price.domain.mapper.objects.current.Price> getCurrentPricesByLastRetailPrice(final List<String> productIds, final PriceEnums.Level level, final String nodeId, final LocalDate today) {
        final PriceRetriever priceRetriever = priceRetrieverFactory.getPriceRetriever(level, true);
        final List<RetailPrice> nodePrices = priceRetriever.getPrices(productIds, nodeId);
        nodePrices.forEach(price -> filterPriceByActiveUnitOfPrice(price));
        List<RetailPrice> prices;

        List<com.marksandspencer.price.domain.mapper.objects.current.Price> retailPriceList = new ArrayList<>();
        if (CommonUtils.hasEmptyObjects(today, today)) {
            nodePrices.stream().map(price -> formReferencePriceInfoList(price)).collect(Collectors.toList());
            retailPriceList = nodePrices.stream()
                    .map(price -> {
                        List<PriceInfo> priceInfoList = price.getPriceHierarchies().get(0).getPriceByUnitOfPriceList().isEmpty() ? Collections.emptyList() : price.getPriceHierarchies().get(0).getPriceByUnitOfPriceList().get(0).getPriceByCurrency().get(0).getPriceInfoList();
                        String lastRetailPriceValue = findValidLastRetailPrice(price, priceInfoList, false, LAST_RETAIL_PRICE_NOT_FOUND);
                        if (!lastRetailPriceValue.isEmpty() && !lastRetailPriceValue.equalsIgnoreCase(LAST_RETAIL_PRICE_NOT_FOUND)) {
                            return PriceMapper.mapToLastRetailPrice(price, lastRetailPriceValue, today);
                        } else {
                            return PriceMapper.mapToCurrentPrice(price, today);
                        }

                    })
                    .collect(Collectors.toList());

        } else {
            for (RetailPrice filteredPrice : nodePrices) {
                for (RetailPrice refPrice : priceRetriever.getPrices(productIds, nodeId)) {
                    if (filteredPrice.getProductId().equals(refPrice.getProductId())) {
                        Boolean result = isMarkdownPrice(filterPriceListByCurrentDate(filteredPrice, today, today));
                        if (result) {
                            List<PriceInfo> priceInfoList = refPrice.getPriceHierarchies().get(0).getPriceByUnitOfPriceList().isEmpty() ? Collections.emptyList() : refPrice.getPriceHierarchies().get(0).getPriceByUnitOfPriceList().get(0).getPriceByCurrency().get(0).getPriceInfoList();
                            String lastRetailPriceValue = findValidLastRetailPrice(refPrice, priceInfoList, false, LAST_RETAIL_PRICE_NOT_FOUND);
                            retailPriceList.add(PriceMapper.mapToLastRetailPrice(filterPriceListByCurrentDate(filteredPrice, today, today), lastRetailPriceValue, today));
                        } else {
                            retailPriceList.add(PriceMapper.mapToCurrentPrice(filteredPrice, today));
                        }
                    }
                }
            }

        }
        retailPriceList.removeIf(Objects::isNull);
        //handleNullOrEmptyRetailPriceList(retailPriceList, nodeId);
        return retailPriceList;
    }

    @Override
    public List<Price> getCurrentPrices(final List<String> productIds, final PriceEnums.Level level, final String nodeId, final LocalDate today) {
        final PriceRetriever priceRetriever = priceRetrieverFactory.getPriceRetriever(level, true);
        final List<RetailPrice> nodePrices = priceRetriever.getPrices(productIds, nodeId);
        nodePrices.forEach(price -> filterPriceByActiveUnitOfPrice(price));

        List<RetailPrice> prices;

        List<com.marksandspencer.price.domain.mapper.objects.current.Price> retailPriceList = new ArrayList<>();
        if (CommonUtils.hasEmptyObjects(today, today)) {
            retailPriceList = nodePrices.stream()
                    .map(price -> PriceMapper.mapToCurrentPrice(price, today))
                    .collect(Collectors.toList());

        } else {
            prices = nodePrices.stream().map(price -> filterPriceListByCurrentDate(price, today, today)).collect(Collectors.toList());
            for (RetailPrice filteredPrice : prices) {
                for (RetailPrice refPrice : nodePrices) {
                    if (filteredPrice.getProductId().equals(refPrice.getProductId())) {
                        retailPriceList.add(PriceMapper.mapToCurrentPrice(filteredPrice, today));
                    }
                }
            }

        }
        retailPriceList.removeIf(Objects::isNull);
        //handleNullOrEmptyRetailPriceList(retailPriceList, nodeId);
        return retailPriceList;
    }
}