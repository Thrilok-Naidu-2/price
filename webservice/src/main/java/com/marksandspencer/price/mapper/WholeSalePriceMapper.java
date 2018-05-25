package com.marksandspencer.price.mapper;

import com.marksandspencer.price.domain.PriceEnums;
import com.marksandspencer.price.domain.PriceHierarchy;
import com.marksandspencer.price.domain.PriceInfo;
import com.marksandspencer.price.domain.mapper.objects.PriceByCurrency;
import com.marksandspencer.price.domain.wholesaleprice.WholesalePrice;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class WholeSalePriceMapper {

    public static com.marksandspencer.price.domain.mapper.objects.Price mapPrice(WholesalePrice wholesalePrice) {

        com.marksandspencer.price.domain.mapper.objects.Price mappedPrice = new com.marksandspencer.price.domain.mapper.objects.Price();
        List<com.marksandspencer.price.domain.mapper.objects.PriceHierarchy> mappedPriceHierarchyList = new ArrayList<>();

        wholesalePrice.getPriceHierarchies().forEach(priceHierarchy -> mappedPriceHierarchyList.add(WholeSalePriceMapper.mapPriceHierarchy(priceHierarchy)));
        mappedPrice.setProductId(wholesalePrice.getProductId());
        mappedPrice.setPriceHierarchies(mappedPriceHierarchyList);


        return mappedPrice;

    }

    private static com.marksandspencer.price.domain.mapper.objects.PriceHierarchy mapPriceHierarchy(PriceHierarchy priceHierarchy) {
        com.marksandspencer.price.domain.mapper.objects.PriceHierarchy mappedPriceHierarchy = new com.marksandspencer.price.domain.mapper.objects.PriceHierarchy();

        mappedPriceHierarchy.setLevel(priceHierarchy.getLevel());
        mappedPriceHierarchy.setNodeId(priceHierarchy.getNodeId());

        List<PriceByCurrency> mappedPriceByCurrencyList = new ArrayList<>();
        priceHierarchy.getPriceByUnitOfPriceList().forEach( (priceByUnitOfPrice) -> priceByUnitOfPrice.getPriceByCurrency().forEach(priceByCurrency -> mappedPriceByCurrencyList.add(mapPriceByCurrency(priceByCurrency, priceByUnitOfPrice.getUnitOfPrice()))));
        mappedPriceHierarchy.setPriceByCurrency(mappedPriceByCurrencyList);

        return mappedPriceHierarchy;
    }

    private static PriceByCurrency mapPriceByCurrency(com.marksandspencer.price.domain.PriceByCurrency priceByCurrency, PriceEnums.UnitOfPrice unitOfPrice) {
        final PriceByCurrency mappedPriceByCurrency = new PriceByCurrency();
        mappedPriceByCurrency.setCurrency(priceByCurrency.getCurrency());

        final List<com.marksandspencer.price.domain.mapper.objects.PriceInfo> mappedPriceInfoList = priceByCurrency.getPriceInfoList().stream().map(priceInfo -> mapPriceInfo(priceInfo, unitOfPrice)).collect(Collectors.toList());
        mappedPriceByCurrency.setPriceInfoList(mappedPriceInfoList);
        return mappedPriceByCurrency;
    }


    private static com.marksandspencer.price.domain.mapper.objects.PriceInfo mapPriceInfo(PriceInfo priceInfo, PriceEnums.UnitOfPrice unitOfPrice) {

        com.marksandspencer.price.domain.mapper.objects.PriceInfo mappedPriceInfo = new com.marksandspencer.price.domain.mapper.objects.PriceInfo();

        mappedPriceInfo.setConditionType(priceInfo.getConditionType());
        mappedPriceInfo.setConditionTypeSap(priceInfo.getConditionTypeSap());
        mappedPriceInfo.setMarkdownIndicator(priceInfo.isMarkdownIndicator());
        mappedPriceInfo.setValidFrom(priceInfo.getValidFrom());
        mappedPriceInfo.setValidTo(priceInfo.getValidTo());
        mappedPriceInfo.setUnitOfPrice(unitOfPrice);
        mappedPriceInfo.setAmount(priceInfo.getAmount());
        mappedPriceInfo.setUnitQty(priceInfo.getUnitQty());

        return mappedPriceInfo;
    }

}
