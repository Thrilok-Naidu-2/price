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

    public static com.marksandspencer.price.domain.mapper.objects.current.Price mapToCurrentPrice(Price price, String nodeId, LocalDate today, String sapSiteCode) {

		com.marksandspencer.price.domain.mapper.objects.current.Price mappedPrice = new com.marksandspencer.price.domain.mapper.objects.current.Price();
		mappedPrice.setProductId(price.getProductId());

		if (price.getPriceHierarchies() != null && !price.getPriceHierarchies().isEmpty()) {
			mappedPrice.setNodeId(price.getPriceHierarchies().get(0).getNodeId());
		} else {
			mappedPrice.setNodeId(PriceEnums.NOT_DEFINED);
		}
        if (null != sapSiteCode) {
            mappedPrice.setSapSiteCode(sapSiteCode);
        }
		mappedPrice.setNodeId(nodeId);
		mappedPrice.setDate(today);

		if (price.getPriceHierarchies() != null && price.getPriceHierarchies().get(0).getPriceByUnitOfPriceList() != null) {

			PriceByUnitOfPrice priceByUnitOfPrice = price.getPriceHierarchies().get(0).getPriceByUnitOfPriceList().get(0);

			mappedPrice.setUnitOfPrice(priceByUnitOfPrice.getUnitOfPrice());

			if (priceByUnitOfPrice.getPriceByCurrency() != null && priceByUnitOfPrice.getPriceByCurrency().get(0).getPriceInfoList() != null) {

				String currency = priceByUnitOfPrice.getPriceByCurrency().get(0).getCurrency();
				List<com.marksandspencer.price.domain.mapper.objects.current.PriceByCurrency> priceByCurrencyList = new ArrayList<>();
				com.marksandspencer.price.domain.mapper.objects.current.PriceByCurrency priceByCurrency = null;

				for (PriceInfo priceInfo : priceByUnitOfPrice.getPriceByCurrency().get(0).getPriceInfoList()) {
					priceByCurrency = new com.marksandspencer.price.domain.mapper.objects.current.PriceByCurrency();
					priceByCurrency.setCurrency(currency);
					priceByCurrency.setAmount(priceInfo.getAmount());
					priceByCurrency.setUnitQty(String.valueOf(priceInfo.getUnitQty()));
					priceByCurrencyList.add(priceByCurrency);
				}
				mappedPrice.setPriceByCurrency(priceByCurrencyList);
				mappedPrice.setMarkdownIndicator(priceByUnitOfPrice.getPriceByCurrency().get(0).getPriceInfoList().get(0).isMarkdownIndicator());
			}
		}
		return mappedPrice;
	}

	public static com.marksandspencer.price.domain.mapper.objects.Price mapPrice(Price price) {
    	return mapPriceCommon(price, null, null);
	}

    public static com.marksandspencer.price.domain.mapper.objects.Price mapStorePrice(Price price, String gln, String sapSiteCode) {
    	return mapPriceCommon(price, gln, sapSiteCode);
    }

	public static com.marksandspencer.price.domain.mapper.objects.Price mapPriceCommon(Price price, String gln, String sapSiteCode) {
		com.marksandspencer.price.domain.mapper.objects.Price mappedPrice = new com.marksandspencer.price.domain.mapper.objects.Price();
		List<com.marksandspencer.price.domain.mapper.objects.PriceHierarchy> mappedPriceHierarchyList = new ArrayList<>();
		boolean isStorePrice = gln != null;
		if (isStorePrice) {
			price.getPriceHierarchies().forEach(priceHierarchy -> mappedPriceHierarchyList.add(PriceMapper.mapStorePriceHierarchy(priceHierarchy, gln, sapSiteCode)));
		} else {
			price.getPriceHierarchies().forEach(priceHierarchy -> mappedPriceHierarchyList.add(PriceMapper.mapPriceHierarchy(priceHierarchy)));
		}
		mappedPrice.setProductId(price.getProductId());
		mappedPrice.setPriceHierarchies(mappedPriceHierarchyList);
		return mappedPrice;
	}

	private static com.marksandspencer.price.domain.mapper.objects.PriceHierarchy mapPriceHierarchy(PriceHierarchy priceHierarchy) {
		return mapPriceHierarchyCommon(priceHierarchy, null, null);
    }

    private static com.marksandspencer.price.domain.mapper.objects.PriceHierarchy mapStorePriceHierarchy(PriceHierarchy priceHierarchy, String gln, String sapSiteCode) {
        return mapPriceHierarchyCommon(priceHierarchy, gln, sapSiteCode);
	}

	private static com.marksandspencer.price.domain.mapper.objects.PriceHierarchy mapPriceHierarchyCommon(PriceHierarchy priceHierarchy, String gln, String sapSiteCode) {

		com.marksandspencer.price.domain.mapper.objects.PriceHierarchy mappedPriceHierarchy = new com.marksandspencer.price.domain.mapper.objects.PriceHierarchy();
		mappedPriceHierarchy.setLevel(priceHierarchy.getLevel());
		boolean isStorePrice = gln != null;
		if (isStorePrice) {
			mappedPriceHierarchy.setNodeId(gln);
			mappedPriceHierarchy.setSapSiteCode(sapSiteCode);
		} else {
			mappedPriceHierarchy.setNodeId(priceHierarchy.getNodeId());
		}
		List<com.marksandspencer.price.domain.mapper.objects.PriceByCurrency> mappedPriceByCurrencyList = new ArrayList<>();
		priceHierarchy.getPriceByUnitOfPriceList().forEach((priceByUnitOfPrice) -> priceByUnitOfPrice.getPriceByCurrency().forEach(priceByCurrency -> mappedPriceByCurrencyList.add(mapPriceByCurrency(priceByCurrency, priceByUnitOfPrice.getUnitOfPrice()))));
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
