package com.marksandspencer.price.service.impl;

import com.marksandspencer.price.component.PriceHelper;
import com.marksandspencer.price.configuration.Constant;
import com.marksandspencer.price.configuration.PriceHistoryConfig;
import com.marksandspencer.price.configuration.SecurityConfig;
import com.marksandspencer.price.domain.Price;
import com.marksandspencer.price.domain.PriceEnums;
import com.marksandspencer.price.domain.PriceInfo;
import com.marksandspencer.price.domain.PriceListing;
import com.marksandspencer.price.domain.ProductIds;
import com.marksandspencer.price.exception.NoPriceFoundException;
import com.marksandspencer.price.repository.PriceRepository;
import com.marksandspencer.price.service.PriceService;
import com.marksandspencer.price.utility.CommonUtils;
import com.marksandspencer.price.utility.DateUtility;
import org.apache.commons.codec.binary.Base64;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

import java.nio.charset.Charset;
import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class PriceServiceImpl implements PriceService {

	private final PriceRepository priceRepository;

	private final PriceHistoryConfig priceHistoryConfig;

	private final SecurityConfig securityConfig;

	private final RestTemplate restTemplate;


	private final PriceHelper priceHelper;

	static final String PATH = "api/priceHistories/v1/retailPrice/";

	public PriceServiceImpl(PriceRepository priceRepository, PriceHistoryConfig priceHistoryConfig, SecurityConfig securityConfig,
							RestTemplate restTemplate, PriceHelper priceHelper) {
		this.priceRepository = priceRepository;
		this.priceHistoryConfig = priceHistoryConfig;
		this.securityConfig = securityConfig;
		this.restTemplate = restTemplate;
		this.priceHelper = priceHelper;
	}

	public HttpHeaders createHeaders() {
		return new HttpHeaders() {
			{
				String auth = securityConfig.getUser().getName() + ":" + securityConfig.getUser().getPassword();
				byte[] encodedAuth = Base64.encodeBase64(
						auth.getBytes(Charset.forName("US-ASCII")));
				String authHeader = "Basic " + new String(encodedAuth);
				set("Authorization", authHeader);
				setContentType(MediaType.APPLICATION_JSON);
			}
		};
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
			priceFilteredByNodeId = getStorePrice(productId, nodeId);
		} else if (level == PriceEnums.Level.PRICELIST) {
			priceFilteredByNodeId = getPriceListPriceForId(productId, nodeId);
		} else if (level == PriceEnums.Level.ORGANISATION) {
			priceFilteredByNodeId = getOrganisationPriceForId(productId, nodeId);
		}

		return CommonUtils.hasEmptyObjects(startDate, endDate) ? priceFilteredByNodeId : filterPriceListByDate(priceFilteredByNodeId, startDate, endDate);
	}

	private Price getStorePrice(final String productId, final String nodeId) {
		final String sapSiteCode = priceHelper.getSapSiteCode(nodeId);
		final Price price = priceRepository.findByProductIdAndNodeId(productId, sapSiteCode);
		return price == null ? getPriceListPriceForNode(productId, nodeId) : priceHelper.filterPriceByNodeId(price, sapSiteCode);
	}

	private Price getPriceListPriceForNode(final String productId, final String nodeId) {
		final String priceListId = priceHelper.getPriceListId(nodeId);
		return getPriceListPriceForId(productId, priceListId);
	}

	private Price getPriceListPriceForId(final String productId, final String priceListId) {
		final Price price = priceHelper.getPriceListPrice(productId, priceListId);
		return price == null ? getOrganisationPriceForId(productId, Constant.ORGANISATION_ID_DEFAULT) : price;
	}

	private Price getOrganisationPriceForId(final String productId, final String organisationId) {
		return priceHelper.getPriceListPrice(productId, organisationId);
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
				if (prices.size() != productIds.size()) {
					List<Price> organisationPriceList = priceHelper.getOrganisationPriceForProductsNotHavingPriceListPrice(prices, productIds);
					if (organisationPriceList != null && organisationPriceList.size() > 0) {
						prices.addAll(organisationPriceList);
					}
				}
			}
		} else if (level == PriceEnums.Level.PRICELIST) {
			prices = priceRepository.findByProductIdInAndNodeId(productIds, nodeId).stream().map(price -> priceHelper.filterPriceByNodeId(price, nodeId)).collect(Collectors.toList());
			if (prices.size() != productIds.size()) {
				List<Price> organisationPriceList = priceHelper.getOrganisationPriceForProductsNotHavingPriceListPrice(prices, productIds);
				if (organisationPriceList != null && organisationPriceList.size() > 0) {
					prices.addAll(organisationPriceList);
				}
			}
		} else if (level == PriceEnums.Level.ORGANISATION) {
			prices = priceRepository.findByProductIdInAndNodeId(productIds, nodeId).stream().map(price -> priceHelper.filterPriceByNodeId(price, nodeId)).collect(Collectors.toList());
		}
		if (CommonUtils.hasEmptyObjects(startDate, endDate)) {
			return prices;
		} else {
			return prices.stream().map(price -> filterPriceListByDate(price, startDate, endDate)).collect(Collectors.toList());
		}
	}

	@Override
	public String getPriceHistory(String productId, final PriceEnums.Level level, final String nodeId, LocalDate startDate, LocalDate endDate) {
        return getHistory(productId, level, nodeId, startDate, endDate);
	}

	@Override
	public String getPriceHistories(ProductIds productIds, final PriceEnums.Level level, final String nodeId, LocalDate startDate, LocalDate endDate) {
		return getHistories(productIds, level, nodeId , startDate, endDate);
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

	private String getHistory(String productId, PriceEnums.Level level, String nodeId, LocalDate startDate, LocalDate endDate) {
		String priceHierarchy = priceHelper.getHierarchyType(nodeId);
		final UriComponentsBuilder builder = UriComponentsBuilder.fromHttpUrl(priceHistoryConfig.getEndpoint() + PATH + productId + "/" + priceHierarchy);
		builder.queryParam("startDate", startDate);
		builder.queryParam("endDate", endDate);
		final HttpEntity<?> requestEntity = new HttpEntity<>(createHeaders());
		return restTemplate.exchange(builder.toUriString(), HttpMethod.GET, requestEntity, String.class).getBody();
 	}

 	private String getHistories(ProductIds productIds, PriceEnums.Level level, String nodeId, LocalDate startDate, LocalDate endDate) {
		String priceHierarchy = priceHelper.getHierarchyType(nodeId);
		final UriComponentsBuilder builder = UriComponentsBuilder.fromHttpUrl(priceHistoryConfig.getEndpoint() + PATH + "/" + priceHierarchy);
		builder.queryParam("startDate", startDate);
		builder.queryParam("endDate", endDate);
		final HttpEntity<?> requestEntity = new HttpEntity<>(productIds, createHeaders());
		return restTemplate.exchange(builder.toUriString(), HttpMethod.POST, requestEntity, String.class).getBody();
	}
}