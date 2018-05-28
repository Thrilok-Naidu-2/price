package com.marksandspencer.price.service.impl;

import com.marksandspencer.price.component.PriceHelper;
import com.marksandspencer.price.component.retriever.PriceRetriever;
import com.marksandspencer.price.component.retriever.PriceRetrieverFactory;
import com.marksandspencer.price.domain.PriceEnums;
import com.marksandspencer.price.domain.PriceHierarchy;
import com.marksandspencer.price.domain.WholesalePrice;
import com.marksandspencer.price.exception.NoPriceFoundException;
import com.marksandspencer.price.mapper.PriceMapper;
import com.marksandspencer.price.repository.WholesalePriceRepository;
import com.marksandspencer.price.service.WholesalePriceService;
import com.marksandspencer.price.utility.CommonUtils;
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
            throw new NoPriceFoundException("Price could not be found for product ID: " + productId + " and node ID: " + nodeId);
        }
        com.marksandspencer.price.domain.mapper.objects.Price mappedPrice = PriceMapper.mapPrice(filteredPrice);

        return mappedPrice;
    }

    private WholesalePrice filterPriceListByDate(final WholesalePrice wholesalePrice, final LocalDate startDate, final LocalDate endDate) {
        if (wholesalePrice != null && !CommonUtils.hasEmptyObjects(startDate, endDate)) {
            wholesalePrice.getPriceHierarchies().forEach(priceHierarchy -> priceHelper.processPriceByUnitOfPriceList(priceHierarchy, startDate, endDate));

        }
        return wholesalePrice;
    }

    private WholesalePrice filterPriceByActiveUnitofPrice(final WholesalePrice wholesalePrice) {
        if ( wholesalePrice != null ) {
            final List<PriceHierarchy> priceHierarchies = wholesalePrice.getPriceHierarchies().stream().map(priceHierarchy -> priceHelper.filterUnitOfPriceByActiveStatus(priceHierarchy)).collect(Collectors.toList());
            wholesalePrice.setPriceHierarchies(priceHierarchies);
        }
        return wholesalePrice;
    }

   /* @Override
    public com.marksandspencer.price.domain.mapper.objects.Price getWholesalePrice(final String productId, final PriceEnums.Level level, final String nodeId, final LocalDate startDate, final LocalDate endDate) {
        Price nodePrice = new WholesalePrice();
        Price activeUnitOfPrice = new WholesalePrice();
        Price filteredPrice = new WholesalePrice();
        final PriceRetriever priceRetriever = priceRetrieverFactory.getPriceRetriever(level, false);
        //final WholesalePrice
                nodePrice = priceRetriever.getWholesalePrice(productId, nodeId);
      //  final WholesalePrice
                activeUnitOfPrice = filterPriceByActiveUnitofPrice(nodePrice);
        //final WholesalePrice
                filteredPrice = filterPriceListByDate(activeUnitOfPrice, startDate, endDate);
        if (filteredPrice == null) {
            throw new NoPriceFoundException("Price could not be found for product ID: " + productId + " and node ID: " + nodeId);
        }
        Price price = new WholesalePrice();
        System.out.println(price.toString() + "============================");
        com.marksandspencer.price.domain.mapper.objects.Price mappedPrice = PriceMapper.mapPrice(filteredPrice);

        return mappedPrice;
    }

    private Price filterPriceListByDate(final Price wholesalePrice, final LocalDate startDate, final LocalDate endDate) {
        if (wholesalePrice != null && !CommonUtils.hasEmptyObjects(startDate, endDate)) {
            wholesalePrice.getPriceHierarchies().forEach(priceHierarchy -> priceHelper.processPriceByUnitOfPriceList(priceHierarchy, startDate, endDate));

        }
        return wholesalePrice;
    }

    private Price filterPriceByActiveUnitofPrice(final Price wholesalePrice) {
        if ( wholesalePrice != null ) {
            final List<PriceHierarchy> priceHierarchies = wholesalePrice.getPriceHierarchies().stream().map(priceHierarchy -> priceHelper.filterUnitOfPriceByActiveStatus(priceHierarchy)).collect(Collectors.toList());
            wholesalePrice.setPriceHierarchies(priceHierarchies);
        }
        return wholesalePrice;
    }*/

}