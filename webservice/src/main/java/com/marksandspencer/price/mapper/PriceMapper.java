package com.marksandspencer.price.mapper;

import com.marksandspencer.price.domain.Price;
import com.marksandspencer.price.domain.PriceByUnitOfPrice;
import com.marksandspencer.price.domain.PriceEnums;
import com.marksandspencer.price.domain.PriceHierarchy;
import com.marksandspencer.price.domain.PriceInfo;
import com.marksandspencer.price.domain.mapper.objects.PriceByCurrency;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class PriceMapper {

    private PriceMapper() {}

    public static com.marksandspencer.price.domain.mapper.objects.current.Price mapToCurrentPrice(Price price, LocalDate today) {

        com.marksandspencer.price.domain.mapper.objects.current.Price mappedPrice = new com.marksandspencer.price.domain.mapper.objects.current.Price();
        mappedPrice.setProductId(price.getProductId());
        mappedPrice.setAssortmentListType(price.getAssortmentListType());
        if (price.getPriceHierarchies() != null && price.getPriceHierarchies().get(0) != null) {

            String sapSiteCode = price.getPriceHierarchies().get(0).getSapSiteCode();
            String nodeId = price.getPriceHierarchies().get(0).getNodeId();
            if (null != sapSiteCode) {
                mappedPrice.setSapSiteCode(sapSiteCode);
            }
            mappedPrice.setNodeId(nodeId);
            mappedPrice.setDate(today);

            if (price.getPriceHierarchies().get(0).getPriceByUnitOfPriceList() != null &&  ! price.getPriceHierarchies().get(0).getPriceByUnitOfPriceList().isEmpty()) {

                PriceByUnitOfPrice priceByUnitOfPrice = price.getPriceHierarchies().get(0).getPriceByUnitOfPriceList().get(0);
                mappedPrice.setUnitOfPrice(priceByUnitOfPrice.getUnitOfPrice());

                if (priceByUnitOfPrice.getPriceByCurrency() != null && priceByUnitOfPrice.getPriceByCurrency().get(0).getPriceInfoList() != null && !priceByUnitOfPrice.getPriceByCurrency().get(0).getPriceInfoList().isEmpty()) {

                    String currency = priceByUnitOfPrice.getPriceByCurrency().get(0).getCurrency();
                    List<com.marksandspencer.price.domain.mapper.objects.current.PriceByCurrency> priceByCurrencyList = new ArrayList<>();
                    com.marksandspencer.price.domain.mapper.objects.current.PriceByCurrency priceByCurrency = null;

                    for (PriceInfo priceInfo : priceByUnitOfPrice.getPriceByCurrency().get(0).getPriceInfoList()) {
                        priceByCurrency = new com.marksandspencer.price.domain.mapper.objects.current.PriceByCurrency();
                        priceByCurrency.setCurrency(currency);
                        priceByCurrency.setAmount(priceInfo.getAmount());
                        priceByCurrency.setUnitQty(String.valueOf(priceInfo.getUnitQty()));
                        priceByCurrency.setAverageAmount(priceInfo.getAverageAmount());
                        priceByCurrency.setFoodsLastRetailPrice(priceInfo.getFoodsLastRetailPrice());
                        priceByCurrencyList.add(priceByCurrency);
                    }
                    mappedPrice.setPriceByCurrency(priceByCurrencyList);
                    mappedPrice.setMarkdownIndicator(priceByUnitOfPrice.getPriceByCurrency().get(0).getPriceInfoList().get(0).isMarkdownIndicator());
                    mappedPrice.setPromotion(priceByUnitOfPrice.getPriceByCurrency().get(0).getPriceInfoList().get(0).getPromotion());
                    mappedPrice.setPromotionDescription(priceByUnitOfPrice.getPriceByCurrency().get(0).getPriceInfoList().get(0).getPromotionDescription());
                    mappedPrice.setTprDescription(priceByUnitOfPrice.getPriceByCurrency().get(0).getPriceInfoList().get(0).getTprDescription());
                    mappedPrice.setTprType(priceByUnitOfPrice.getPriceByCurrency().get(0).getPriceInfoList().get(0).getTprType());
                    mappedPrice.setFoodsLastRetailPrice(priceByUnitOfPrice.getPriceByCurrency().get(0).getPriceInfoList().get(0).getFoodsLastRetailPrice());
                } else {
                    return null;
                }

            }
        }
        return mappedPrice;
    }

    public static com.marksandspencer.price.domain.mapper.objects.Price mapPrice(Price price) {
        com.marksandspencer.price.domain.mapper.objects.Price mappedPrice = new com.marksandspencer.price.domain.mapper.objects.Price();
        List<com.marksandspencer.price.domain.mapper.objects.PriceHierarchy> mappedPriceHierarchyList = new ArrayList<>();

        price.getPriceHierarchies().forEach(priceHierarchy -> mappedPriceHierarchyList.add(PriceMapper.mapPriceHierarchyCommon(priceHierarchy)));

        mappedPrice.setProductId(price.getProductId());
        mappedPrice.setAssortmentListType(price.getAssortmentListType());
        mappedPrice.setPriceHierarchies(mappedPriceHierarchyList);
        return mappedPrice;
    }

    public static com.marksandspencer.price.domain.mapper.objects.Price mapLastRetailPrice(Price price, String lastRetailPrice) {
        com.marksandspencer.price.domain.mapper.objects.Price mappedPrice = new com.marksandspencer.price.domain.mapper.objects.Price();
        List<com.marksandspencer.price.domain.mapper.objects.PriceHierarchy> mappedPriceHierarchyList = new ArrayList<>();

        price.getPriceHierarchies().forEach(priceHierarchy -> mappedPriceHierarchyList.add(PriceMapper.mapLastRetailPriceHierarchyCommon(priceHierarchy, lastRetailPrice)));

        mappedPrice.setProductId(price.getProductId());
        mappedPrice.setAssortmentListType(price.getAssortmentListType());
        mappedPrice.setPriceHierarchies(mappedPriceHierarchyList);
        return mappedPrice;
    }

    private static com.marksandspencer.price.domain.mapper.objects.PriceHierarchy mapPriceHierarchyCommon(PriceHierarchy priceHierarchy) {

        com.marksandspencer.price.domain.mapper.objects.PriceHierarchy mappedPriceHierarchy = new com.marksandspencer.price.domain.mapper.objects.PriceHierarchy();
        mappedPriceHierarchy.setLevel(priceHierarchy.getLevel());
        boolean isStorePrice = priceHierarchy.getLevel() == PriceEnums.Level.STORE;
        if (isStorePrice) {
            mappedPriceHierarchy.setSapSiteCode(priceHierarchy.getSapSiteCode());
        }
        mappedPriceHierarchy.setNodeId(priceHierarchy.getNodeId());
        List<com.marksandspencer.price.domain.mapper.objects.PriceByCurrency> mappedPriceByCurrencyList = new ArrayList<>();
        priceHierarchy.getPriceByUnitOfPriceList().forEach((priceByUnitOfPrice) -> priceByUnitOfPrice.getPriceByCurrency().forEach(priceByCurrency -> mappedPriceByCurrencyList.add(mapPriceByCurrency(priceByCurrency, priceByUnitOfPrice.getUnitOfPrice()))));
        mappedPriceHierarchy.setPriceByCurrency(mappedPriceByCurrencyList);

        return mappedPriceHierarchy;

    }

    private static com.marksandspencer.price.domain.mapper.objects.PriceHierarchy mapLastRetailPriceHierarchyCommon(PriceHierarchy priceHierarchy, String lastRetailPrice) {

        com.marksandspencer.price.domain.mapper.objects.PriceHierarchy mappedPriceHierarchy = new com.marksandspencer.price.domain.mapper.objects.PriceHierarchy();
        mappedPriceHierarchy.setLevel(priceHierarchy.getLevel());
        boolean isStorePrice = priceHierarchy.getLevel() == PriceEnums.Level.STORE;
        if (isStorePrice) {
            mappedPriceHierarchy.setSapSiteCode(priceHierarchy.getSapSiteCode());
        }
        mappedPriceHierarchy.setNodeId(priceHierarchy.getNodeId());
        List<com.marksandspencer.price.domain.mapper.objects.PriceByCurrency> mappedPriceByCurrencyList = new ArrayList<>();
        priceHierarchy.getPriceByUnitOfPriceList().forEach((priceByUnitOfPrice) -> priceByUnitOfPrice.getPriceByCurrency().forEach(priceByCurrency -> mappedPriceByCurrencyList.add(mapLastRetailPriceByCurrency(priceByCurrency, priceByUnitOfPrice.getUnitOfPrice(), lastRetailPrice))));
        mappedPriceHierarchy.setPriceByCurrency(mappedPriceByCurrencyList);

        return mappedPriceHierarchy;

    }

    private static com.marksandspencer.price.domain.mapper.objects.PriceByCurrency mapPriceByCurrency(com.marksandspencer.price.domain.PriceByCurrency priceByCurrency, PriceEnums.UnitOfPrice unitOfPrice) {
        final PriceByCurrency mappedPriceByCurrency = new PriceByCurrency();
        mappedPriceByCurrency.setCurrency(priceByCurrency.getCurrency());

        final List<com.marksandspencer.price.domain.mapper.objects.PriceInfo> mappedPriceInfoList = priceByCurrency.getPriceInfoList().stream().map(priceInfo -> mapPriceInfo(priceInfo, unitOfPrice)).collect(Collectors.toList());
        mappedPriceByCurrency.setPriceInfoList(mappedPriceInfoList);
        return mappedPriceByCurrency;
    }

    private static com.marksandspencer.price.domain.mapper.objects.PriceByCurrency mapLastRetailPriceByCurrency(com.marksandspencer.price.domain.PriceByCurrency priceByCurrency, PriceEnums.UnitOfPrice unitOfPrice, String lastRetailPrice) {
        final PriceByCurrency mappedPriceByCurrency = new PriceByCurrency();
        mappedPriceByCurrency.setCurrency(priceByCurrency.getCurrency());

        final List<com.marksandspencer.price.domain.mapper.objects.PriceInfo> mappedPriceInfoList = priceByCurrency.getPriceInfoList().stream().map(priceInfo -> mapLastRetailPriceInfo(priceInfo, unitOfPrice, lastRetailPrice)).collect(Collectors.toList());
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
        mappedPriceInfo.setFoodsLastRetailPrice(priceInfo.getFoodsLastRetailPrice());
        mappedPriceInfo.setPromotion(priceInfo.getPromotion());
        mappedPriceInfo.setAverageAmount(priceInfo.getAverageAmount());
        mappedPriceInfo.setTprDescription(priceInfo.getTprDescription());
        mappedPriceInfo.setTprType(priceInfo.getTprType());
        mappedPriceInfo.setPromotionDescription(priceInfo.getPromotionDescription());

        return mappedPriceInfo;
    }

    private static com.marksandspencer.price.domain.mapper.objects.PriceInfo mapLastRetailPriceInfo(PriceInfo priceInfo, PriceEnums.UnitOfPrice unitOfPrice, String lastRetailPrice) {
        return setPriceInfoWithLastRetailPrice(priceInfo, unitOfPrice, lastRetailPrice);
    }

    public static com.marksandspencer.price.domain.mapper.objects.current.LastRetailPrice mapToLastRetailPrice(Price price, String lastRetailPrice, LocalDate today) {
        return setCurrentPriceInfoWithLastRetailPrice(price, lastRetailPrice, today);
    }

    private static com.marksandspencer.price.domain.mapper.objects.PriceInfo setPriceInfoWithLastRetailPrice(PriceInfo priceInfo, PriceEnums.UnitOfPrice unitOfPrice, String lastRetailPrice) {

        com.marksandspencer.price.domain.mapper.objects.PriceInfo mappedPriceInfo = new com.marksandspencer.price.domain.mapper.objects.PriceInfo();
        if (priceInfo.isMarkdownIndicator()) {
            mappedPriceInfo.setConditionType(priceInfo.getConditionType());
            mappedPriceInfo.setConditionTypeSap(priceInfo.getConditionTypeSap());
            mappedPriceInfo.setMarkdownIndicator(priceInfo.isMarkdownIndicator());
            mappedPriceInfo.setValidFrom(priceInfo.getValidFrom());
            mappedPriceInfo.setValidTo(priceInfo.getValidTo());
            mappedPriceInfo.setUnitOfPrice(unitOfPrice);
            mappedPriceInfo.setAmount(priceInfo.getAmount());
            mappedPriceInfo.setUnitQty(priceInfo.getUnitQty());
            mappedPriceInfo.setFoodsLastRetailPrice(priceInfo.getFoodsLastRetailPrice());
            mappedPriceInfo.setLastRetailPrice(null != priceInfo.getLastRetailPrice() ? priceInfo.getLastRetailPrice() : lastRetailPrice);
            mappedPriceInfo.setPromotion(priceInfo.getPromotion());
            mappedPriceInfo.setAverageAmount(priceInfo.getAverageAmount());
            mappedPriceInfo.setTprDescription(priceInfo.getTprDescription());
            mappedPriceInfo.setTprType(priceInfo.getTprType());
            mappedPriceInfo.setPromotionDescription(priceInfo.getPromotionDescription());
        } else {
            mappedPriceInfo.setConditionType(priceInfo.getConditionType());
            mappedPriceInfo.setConditionTypeSap(priceInfo.getConditionTypeSap());
            mappedPriceInfo.setMarkdownIndicator(priceInfo.isMarkdownIndicator());
            mappedPriceInfo.setValidFrom(priceInfo.getValidFrom());
            mappedPriceInfo.setValidTo(priceInfo.getValidTo());
            mappedPriceInfo.setUnitOfPrice(unitOfPrice);
            mappedPriceInfo.setAmount(priceInfo.getAmount());
            mappedPriceInfo.setUnitQty(priceInfo.getUnitQty());
            mappedPriceInfo.setFoodsLastRetailPrice(priceInfo.getFoodsLastRetailPrice());
            mappedPriceInfo.setPromotion(priceInfo.getPromotion());
            mappedPriceInfo.setAverageAmount(priceInfo.getAverageAmount());
            mappedPriceInfo.setTprDescription(priceInfo.getTprDescription());
            mappedPriceInfo.setTprType(priceInfo.getTprType());
            mappedPriceInfo.setPromotionDescription(priceInfo.getPromotionDescription());
        }
        return mappedPriceInfo;
    }

    private static com.marksandspencer.price.domain.mapper.objects.current.LastRetailPrice setCurrentPriceInfoWithLastRetailPrice(Price price, String lastRetailPrice, LocalDate today) {
        com.marksandspencer.price.domain.mapper.objects.current.LastRetailPrice mappedPrice = new com.marksandspencer.price.domain.mapper.objects.current.LastRetailPrice();
        mappedPrice.setProductId(price.getProductId());
        mappedPrice.setAssortmentListType(price.getAssortmentListType());
        if (price.getPriceHierarchies() != null && price.getPriceHierarchies().get(0) != null) {

            String sapSiteCode = price.getPriceHierarchies().get(0).getSapSiteCode();
            String nodeId = price.getPriceHierarchies().get(0).getNodeId();
            if (null != sapSiteCode) {
                mappedPrice.setSapSiteCode(sapSiteCode);
            }
            mappedPrice.setNodeId(nodeId);
            mappedPrice.setDate(today);

            if (price.getPriceHierarchies().get(0).getPriceByUnitOfPriceList() != null && ! price.getPriceHierarchies().get(0).getPriceByUnitOfPriceList().isEmpty()) {

                PriceByUnitOfPrice priceByUnitOfPrice = price.getPriceHierarchies().get(0).getPriceByUnitOfPriceList().get(0);
                mappedPrice.setUnitOfPrice(priceByUnitOfPrice.getUnitOfPrice());

                if (priceByUnitOfPrice.getPriceByCurrency() != null && priceByUnitOfPrice.getPriceByCurrency().get(0).getPriceInfoList() != null) {

                    String currency = priceByUnitOfPrice.getPriceByCurrency().get(0).getCurrency();
                    List<com.marksandspencer.price.domain.mapper.objects.current.LastRetailPriceByCurrency> lastRetailPriceByCurrencyList = new ArrayList<>();
                    com.marksandspencer.price.domain.mapper.objects.current.LastRetailPriceByCurrency lastRetailPriceByCurrency = null;

                    for (PriceInfo priceInfo : priceByUnitOfPrice.getPriceByCurrency().get(0).getPriceInfoList()) {
                        lastRetailPriceByCurrency = new com.marksandspencer.price.domain.mapper.objects.current.LastRetailPriceByCurrency();
                        lastRetailPriceByCurrency.setCurrency(currency);
                        lastRetailPriceByCurrency.setAmount(priceInfo.getAmount());
                        lastRetailPriceByCurrency.setUnitQty(String.valueOf(priceInfo.getUnitQty()));
                        lastRetailPriceByCurrency.setAverageAmount(priceInfo.getAverageAmount());
                        lastRetailPriceByCurrency.setFoodsLastRetailPrice((priceInfo.getFoodsLastRetailPrice()));
                        lastRetailPriceByCurrency.setLastRetailPrice(lastRetailPrice);
                        lastRetailPriceByCurrencyList.add(lastRetailPriceByCurrency);
                    }
                    mappedPrice.setLastRetailPriceByCurrency(lastRetailPriceByCurrencyList);
                    mappedPrice.setMarkdownIndicator(priceByUnitOfPrice.getPriceByCurrency().get(0).getPriceInfoList().get(0).isMarkdownIndicator());
                    mappedPrice.setPromotion(priceByUnitOfPrice.getPriceByCurrency().get(0).getPriceInfoList().get(0).getPromotion());
                    mappedPrice.setPromotionDescription(priceByUnitOfPrice.getPriceByCurrency().get(0).getPriceInfoList().get(0).getPromotionDescription());
                    mappedPrice.setTprDescription(priceByUnitOfPrice.getPriceByCurrency().get(0).getPriceInfoList().get(0).getTprDescription());
                    mappedPrice.setTprType(priceByUnitOfPrice.getPriceByCurrency().get(0).getPriceInfoList().get(0).getTprType());
                }
            }
        }
        return mappedPrice;
    }


}
