package com.marksandspencer.price.service.impl;

import com.marksandspencer.price.component.PriceHelper;
import com.marksandspencer.price.component.retriever.PriceRetriever;
import com.marksandspencer.price.component.retriever.PriceRetrieverFactory;
import com.marksandspencer.price.domain.WholesalePrice;
import com.marksandspencer.price.domain.PriceHierarchy;
import com.marksandspencer.price.domain.PriceInfo;
import com.marksandspencer.price.domain.PriceEnums;
import com.marksandspencer.price.domain.PriceByCurrency;
import com.marksandspencer.price.domain.PriceByUnitOfPrice;
import com.marksandspencer.price.exception.NoPriceFoundException;
import com.marksandspencer.price.mapper.PriceMapper;
import com.marksandspencer.price.repository.WholesalePriceRepository;
import com.marksandspencer.price.service.WholesalePriceService;
import com.marksandspencer.price.utility.CommonUtils;
import com.marksandspencer.price.utility.DateUtility;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class WholesalePriceImpl implements WholesalePriceService {

    private final WholesalePriceRepository wholesalePriceRepository;

    private final PriceHelper priceHelper;

    private final PriceRetrieverFactory priceRetrieverFactory;

    private final Logger logger = LoggerFactory.getLogger(this.getClass());


    public WholesalePriceImpl(WholesalePriceRepository wholesalePriceRepository, PriceHelper priceHelper, PriceRetrieverFactory priceRetrieverFactory) {
        this.wholesalePriceRepository = wholesalePriceRepository;
        this.priceHelper = priceHelper;
        this.priceRetrieverFactory = priceRetrieverFactory;
    }



    @Override
    public com.marksandspencer.price.domain.mapper.objects.Price getWholesalePrice(final String productId, final PriceEnums.Level level, final String nodeId, final LocalDate startDate, final LocalDate endDate) {
        final PriceRetriever priceRetriever = priceRetrieverFactory.getPriceRetriever(level, false);
        final WholesalePrice nodePrice = priceRetriever.getWholesalePrice(productId, nodeId);
        final WholesalePrice activeUnitOfPrice = filterPriceByActiveUnitofPrice(nodePrice);
        final WholesalePrice filteredPrice = filterPriceListByDate(activeUnitOfPrice, startDate, endDate);
        if (filteredPrice == null) {
            throw new NoPriceFoundException("NewPrice could not be found for product ID: " + productId + " and node ID: " + nodeId);
        }
        com.marksandspencer.price.domain.mapper.objects.Price mappedPrice = PriceMapper.mapPrice(filteredPrice);

        return mappedPrice;
    }

    public WholesalePrice filterPriceListByDate(final WholesalePrice wholesalePrice, final LocalDate startDate, final LocalDate endDate) {
        if ( wholesalePrice != null && !CommonUtils.hasEmptyObjects(startDate, endDate)) {
            wholesalePrice.getPriceHierarchies().forEach(priceHierarchy -> processPriceByUnitOfPriceList(priceHierarchy, startDate, endDate));

        }
        return wholesalePrice;
    }

    public WholesalePrice filterPriceByActiveUnitofPrice(final WholesalePrice wholesalePrice) {
        if ( wholesalePrice != null ) {
            final List<PriceHierarchy> priceHierarchies = wholesalePrice.getPriceHierarchies().stream().map(priceHierarchy -> filterUnitOfPriceByActiveStatus(priceHierarchy)).collect(Collectors.toList());

            wholesalePrice.setPriceHierarchies(priceHierarchies);
        }
        return wholesalePrice;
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


}