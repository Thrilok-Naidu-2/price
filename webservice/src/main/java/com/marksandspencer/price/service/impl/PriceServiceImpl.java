package com.marksandspencer.price.service.impl;

import com.marksandspencer.price.cache.CacheLoader;
import com.marksandspencer.price.configuration.Constant;
import com.marksandspencer.price.configuration.PriceHistoryConfig;
import com.marksandspencer.price.configuration.SecurityConfig;
import com.marksandspencer.price.domain.Price;
import com.marksandspencer.price.domain.PriceEnums;
import com.marksandspencer.price.domain.PriceListing;
import com.marksandspencer.price.domain.ProductIds;
import com.marksandspencer.price.domain.PriceInfo;
import com.marksandspencer.price.exception.NoPriceFoundException;
import com.marksandspencer.price.repository.PriceRepository;
import com.marksandspencer.price.service.PriceService;
import com.marksandspencer.price.utility.CommonUtils;
import com.marksandspencer.price.utility.DateUtility;
import org.apache.commons.codec.binary.Base64;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpHeaders;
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

	static final String PATH = "api/priceHistories/v1/retailPrice/";

	public PriceServiceImpl(PriceRepository priceRepository, PriceHistoryConfig priceHistoryConfig, SecurityConfig securityConfig, RestTemplate restTemplate) {
		this.priceRepository = priceRepository;
		this.priceHistoryConfig = priceHistoryConfig;
		this.securityConfig = securityConfig;
		this.restTemplate = restTemplate;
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
		Price price = priceRepository.findByProductIdAndNodeId(productId, nodeId);
		if (price == null) {
			throw new NoPriceFoundException("Price for product with id " + productId + " was not found.");
		}
		Price priceFilteredByNodeIdAndLevel = filterPriceByNodeIdAndLevel(price, nodeId, level);
		return CommonUtils.hasEmptyObjects(startDate, endDate) ? price : filterPriceListByDate(priceFilteredByNodeIdAndLevel, startDate, endDate);
	}

	@Override
	public List<Price> getPrices(final List<String> productIds, final PriceEnums.Level level, final String nodeId, final LocalDate startDate, final LocalDate endDate) {
		List<Price> prices = priceRepository.findByProductIdInAndNodeId(productIds, nodeId).stream().map(price -> filterPriceByNodeIdAndLevel(price, nodeId, level)).collect(Collectors.toList());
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

	private Price filterPriceByNodeIdAndLevel(final Price price, final String nodeId, final PriceEnums.Level level) {
		price.setPriceHierarchies(price.getPriceHierarchies().stream().filter(priceHierarchy -> nodeId.equals(priceHierarchy.getNodeId())
				&& level.value().equalsIgnoreCase(priceHierarchy.getLevel().value())).collect(Collectors.toList()));
		return price;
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
		String priceHierarchy = getHierarchyType(nodeId);
		final UriComponentsBuilder builder = UriComponentsBuilder.fromHttpUrl(priceHistoryConfig.getEndpoint() + PATH + productId + "/" + priceHierarchy);
		builder.queryParam("startDate", startDate);
		builder.queryParam("endDate", endDate);
		final HttpEntity<?> requestEntity = new HttpEntity<>(createHeaders());
		return restTemplate.exchange(builder.toUriString(), HttpMethod.GET, requestEntity, String.class).getBody();
 	}

 	private String getHistories(ProductIds productIds, PriceEnums.Level level, String nodeId, LocalDate startDate, LocalDate endDate) {
		String priceHierarchy = getHierarchyType(nodeId);
		final UriComponentsBuilder builder = UriComponentsBuilder.fromHttpUrl(priceHistoryConfig.getEndpoint() + PATH + "/" + priceHierarchy);
		builder.queryParam("startDate", startDate);
		builder.queryParam("endDate", endDate);
		final HttpEntity<?> requestEntity = new HttpEntity<>(productIds, createHeaders());
		return restTemplate.exchange(builder.toUriString(), HttpMethod.POST, requestEntity, String.class).getBody();
	}

	private String getHierarchyType(final String nodeId) {
		String hierarchyType = null;
		if (nodeId.equalsIgnoreCase(Constant.MAINCHAIN_PRICELISTID)) {
			hierarchyType = Constant.MAINCHAIN;
		}  else if (nodeId.equalsIgnoreCase(Constant.OUTLET_PRICELISTID)) {
			hierarchyType = Constant.OUTLET;
		}
		if (hierarchyType == null) {
			throw new RuntimeException("No hierarchyType Found for nodeId" + nodeId);
		}
		return hierarchyType;
	}

}