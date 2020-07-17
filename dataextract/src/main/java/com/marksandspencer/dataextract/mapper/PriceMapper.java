package com.marksandspencer.dataextract.mapper;

import com.marksandspencer.dataextract.domain.Price;
import com.marksandspencer.dataextract.domain.PriceEnums;
import com.marksandspencer.dataextract.domain.PriceHierarchy;
import com.marksandspencer.dataextract.domain.PriceInfo;
import com.marksandspencer.dataextract.domain.mapper.objects.PriceByCurrency;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;


/*Need to be refactored to return a single method based on price type .

Also to consider using common mapper across webservice and dataextract modules.

 */
public class PriceMapper {

	public static com.marksandspencer.dataextract.domain.mapper.objects.RetailPrice mapRetailPrice(Price price, PriceEnums.PriceType priceType) {

		com.marksandspencer.dataextract.domain.mapper.objects.RetailPrice mappedPrice = new com.marksandspencer.dataextract.domain.mapper.objects.RetailPrice();
		List<com.marksandspencer.dataextract.domain.mapper.objects.PriceHierarchy> mappedPriceHierarchyList = new ArrayList<>();

		price.getPriceHierarchies().forEach(priceHierarchy -> mappedPriceHierarchyList.add(PriceMapper.mapPriceHierarchy(priceHierarchy, priceType)));
		mappedPrice.setProductId(price.getProductId());
		mappedPrice.setPriceHierarchies(mappedPriceHierarchyList);


		return mappedPrice;

	}


	public static com.marksandspencer.dataextract.domain.mapper.objects.Price mapPrice(Price price, PriceEnums.PriceType priceType) {

		com.marksandspencer.dataextract.domain.mapper.objects.Price mappedPrice = new com.marksandspencer.dataextract.domain.mapper.objects.Price();
		List<com.marksandspencer.dataextract.domain.mapper.objects.PriceHierarchy> mappedPriceHierarchyList = new ArrayList<>();

		price.getPriceHierarchies().forEach(priceHierarchy -> mappedPriceHierarchyList.add(mapPriceHierarchy(priceHierarchy, priceType)));
		mappedPrice.setProductId(price.getProductId());
		mappedPrice.setPriceHierarchies(mappedPriceHierarchyList);


		return mappedPrice;

	}


	public static com.marksandspencer.dataextract.domain.mapper.objects.WholesalePrice mapWholesalePrice(Price price, PriceEnums.PriceType priceType) {

		com.marksandspencer.dataextract.domain.mapper.objects.WholesalePrice mappedPrice = new com.marksandspencer.dataextract.domain.mapper.objects.WholesalePrice();
		List<com.marksandspencer.dataextract.domain.mapper.objects.PriceHierarchy> mappedPriceHierarchyList = new ArrayList<>();

		price.getPriceHierarchies().forEach(priceHierarchy -> mappedPriceHierarchyList.add(mapPriceHierarchy(priceHierarchy, priceType)));
		mappedPrice.setProductId(price.getProductId());
		mappedPrice.setPriceHierarchies(mappedPriceHierarchyList);


		return mappedPrice;

	}


	private static com.marksandspencer.dataextract.domain.mapper.objects.PriceHierarchy mapPriceHierarchy(PriceHierarchy priceHierarchy, PriceEnums.PriceType priceType) {
		com.marksandspencer.dataextract.domain.mapper.objects.PriceHierarchy mappedPriceHierarchy = new com.marksandspencer.dataextract.domain.mapper.objects.PriceHierarchy();

		mappedPriceHierarchy.setLevel(priceHierarchy.getLevel());
		mappedPriceHierarchy.setNodeId(priceHierarchy.getNodeId());
		mappedPriceHierarchy.setSapSiteCode(priceHierarchy.getSapSiteCode());

		List<com.marksandspencer.dataextract.domain.mapper.objects.PriceByCurrency> mappedPriceByCurrencyList = new ArrayList<>();
		priceHierarchy.getPriceByUnitOfPriceList().forEach( (priceByUnitOfPrice) -> priceByUnitOfPrice.getPriceByCurrency().forEach(priceByCurrency -> mappedPriceByCurrencyList.add(mapPriceByCurrency(priceByCurrency, priceByUnitOfPrice.getUnitOfPrice(), priceType))));
		mappedPriceHierarchy.setPriceByCurrency(mappedPriceByCurrencyList);

		return mappedPriceHierarchy;
	}

	private static com.marksandspencer.dataextract.domain.mapper.objects.PriceByCurrency mapPriceByCurrency(com.marksandspencer.dataextract.domain.PriceByCurrency priceByCurrency, PriceEnums.UnitOfPrice unitOfPrice, PriceEnums.PriceType priceType) {
		final PriceByCurrency mappedPriceByCurrency = new PriceByCurrency();
		mappedPriceByCurrency.setCurrency(priceByCurrency.getCurrency());
		List<PriceInfo> priceInfoList;
		if (priceType == PriceEnums.PriceType.MERGED_PRICE) {
			priceInfoList = priceByCurrency.getPriceInfoList();
		} else if (priceType == PriceEnums.PriceType.SALE_PRICE) {
			priceInfoList = priceByCurrency.getVkp0PriceInfoList();
		} else {
			throw new IllegalArgumentException("Currently no implementation is present for Price types other than 'MERGED_PRICE' and 'SALE_PRICE'"); //TODO: to be changed when other price type implementations are done.
		}

		final List<com.marksandspencer.dataextract.domain.mapper.objects.PriceInfo> mappedPriceInfoList = priceInfoList.stream().map(priceInfo -> mapPriceInfo(priceInfo, unitOfPrice)).collect(Collectors.toList());
		mappedPriceByCurrency.setPriceInfoList(mappedPriceInfoList);
		return mappedPriceByCurrency;
	}

	private static com.marksandspencer.dataextract.domain.mapper.objects.PriceByCurrency mapPriceByCurrencyForSalePrice(com.marksandspencer.dataextract.domain.PriceByCurrency priceByCurrency, PriceEnums.UnitOfPrice unitOfPrice) {
		final PriceByCurrency mappedPriceByCurrency = new PriceByCurrency();
		mappedPriceByCurrency.setCurrency(priceByCurrency.getCurrency());

		final List<com.marksandspencer.dataextract.domain.mapper.objects.PriceInfo> mappedPriceInfoList = priceByCurrency.getVkp0PriceInfoList().stream().map(priceInfo -> mapPriceInfo(priceInfo, unitOfPrice)).collect(Collectors.toList());
		mappedPriceByCurrency.setPriceInfoList(mappedPriceInfoList);
		return mappedPriceByCurrency;
	}


	private static com.marksandspencer.dataextract.domain.mapper.objects.PriceInfo mapPriceInfo(PriceInfo priceInfo, PriceEnums.UnitOfPrice unitOfPrice) {

		com.marksandspencer.dataextract.domain.mapper.objects.PriceInfo mappedPriceInfo = new com.marksandspencer.dataextract.domain.mapper.objects.PriceInfo();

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
