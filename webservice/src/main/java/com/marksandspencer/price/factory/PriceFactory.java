package com.marksandspencer.price.factory;

import com.marksandspencer.price.configuration.Constant;
import com.marksandspencer.price.domain.AdminPrice;
import com.marksandspencer.price.domain.FuturePriceListingByStartDate;
import com.marksandspencer.price.domain.PriceByCurrency;
import com.marksandspencer.price.domain.PriceByUnitOfPrice;
import com.marksandspencer.price.domain.PriceEnums;
import com.marksandspencer.price.domain.PriceHierarchy;
import com.marksandspencer.price.domain.PriceInfo;
import com.marksandspencer.price.domain.PriceListingByStartDate;
import com.marksandspencer.price.domain.RetailPrice;
import com.marksandspencer.price.domain.WholesalePrice;
import com.marksandspencer.price.mapper.PriceMapper;
import com.marksandspencer.utils.middleware.domain.GlnToSapSiteCodeCache;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.time.Instant;
import java.time.LocalDate;
import java.time.Month;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class PriceFactory {

    private PriceFactory() {}

    static final String DEFAULT_PRICE_ID = "123400";

    static final String CURRENT_PRICE_PRODUCT_ID = "000000000060513928";

    private static final String NODE_ID_STORE = "1234";

    private static final String NODE_ID_01 = "01";

    private static final String NODE_ID_09 = "09";

    private static final String PRODUCT1 = "000000022492447002";

    private static final String PRODUCT2 = "000000000060059727";

    private static final String AMOUNT = "43";

    private static final String NODEID = "21";

    private static final String CURRENCY = "GBP";

    private static final String NODE_ID_NA = "NA";

    /**
     * Default Price.
     *
     * @return default mock price object
     */

    public static RetailPrice getPrice() {
        return PriceFactory.getPrice(DEFAULT_PRICE_ID);
    }

    public static RetailPrice getPrice(final String priceId) {
        final RetailPrice price = getBasicPrice(priceId);

        final AdminPrice adminPrice = getAdminPrice();
        price.setAdminPrice(adminPrice);

        return price;
    }

    public static RetailPrice getPrice(final String priceId, final String nodeId, final String sapSiteCde) {
        final RetailPrice price = getBasicPrice(priceId);

        final AdminPrice adminPrice = getAdminPrice();
        price.setAdminPrice(adminPrice);

        return price;
    }

    public static RetailPrice getPriceForAdminLabel() {
        return PriceFactory.getPriceForAdminLabel(DEFAULT_PRICE_ID);
    }


    /**
     * The fields of Price with mock data added in.
     *
     * @return mocked price object
     */



    public static RetailPrice getPriceForAdminLabel(final String priceId) {
        final RetailPrice price = getBasicPriceForAdminLabel(priceId);

        final AdminPrice adminPrice = getAdminPrice();
        price.setAdminPrice(adminPrice);

        return price;
    }

    public static RetailPrice getPriceWhenValidToMatchesToday() {
        return PriceFactory.getPriceWhenValidToMatchesToday(CURRENT_PRICE_PRODUCT_ID);
    }

    public static RetailPrice getPriceWhenValidToMatchesToday(final String priceId) {
        final RetailPrice price = getBasicPriceWhenValidToMatchesToday(priceId);

        final AdminPrice adminPrice = getAdminPrice();
        price.setAdminPrice(adminPrice);

        return price;
    }

    public static RetailPrice getPromotionalPrice() {
        return PriceFactory.getPromotionalPrice(DEFAULT_PRICE_ID);
    }

    public static RetailPrice getPromotionalPrice(final String priceId) {
        final RetailPrice price = getBasicPromotionalPrice(priceId);

        final AdminPrice adminPrice = getAdminPrice();
        price.setAdminPrice(adminPrice);

        return price;
    }

    public static RetailPrice getPriceWithConditionTypeZmsp(final String priceId) {
        final RetailPrice price = getBasicPriceOfConditionTypeZmsp(priceId);

        final AdminPrice adminPrice = getAdminPrice();
        price.setAdminPrice(adminPrice);

        return price;
    }


    public static RetailPrice getPriceWithMultipleCurrencies() {
        return PriceFactory.getPriceWithMultipleCurrencies(DEFAULT_PRICE_ID);
    }

    public static RetailPrice getPriceWithMultipleCurrencies(final String priceId) {
        final RetailPrice price = getBasicPriceWithMultipleCurrencies(priceId);

        final AdminPrice adminPrice = getAdminPrice();
        price.setAdminPrice(adminPrice);

        return price;
    }

    public static RetailPrice getPriceWithMultipleUnitOfPrices() {
        return PriceFactory.getPriceWithMultipleUnitOfPrices(DEFAULT_PRICE_ID);
    }

    public static RetailPrice getPriceWithMultipleUnitOfPrices(final String priceId) {
        final RetailPrice price = getBasicPriceWithMultipleUnitOfPrices(priceId);

        final AdminPrice adminPrice = getAdminPrice();
        price.setAdminPrice(adminPrice);

        return price;
    }

    public static RetailPrice getStorePrice() {
        return PriceFactory.getStorePrice(DEFAULT_PRICE_ID);
    }

    public static RetailPrice getStorePrice(final String productId) {
        return getStorePrice(productId, NODE_ID_STORE);
    }

    public static RetailPrice getStorePrice(final String productId, String storeNodeId) {

        List<PriceByUnitOfPrice> priceByUnitOfPriceList = createPriceByUnitOfPriceForSingleCurrency();
        final PriceHierarchy priceHierarchy = createPriceHierarchy(PriceEnums.Level.STORE, storeNodeId);

        priceHierarchy.setPriceByUnitOfPriceList(priceByUnitOfPriceList);
        priceHierarchy.setSapSiteCode(Constant.STORE_ID_DEFAULT);

        final ArrayList<PriceHierarchy> priceHierarchies = new ArrayList<>();
        priceHierarchies.add(priceHierarchy);

        final RetailPrice price = new RetailPrice();
        price.setProductId(productId);
        price.setAssortmentListType(PriceEnums.AssortmentListType.ClothingAndHome);
        price.setPriceHierarchies(priceHierarchies);
        return price;
    }

    public static RetailPrice getStorePriceWithEmptyPriceInfoList(final String productId, String storeNodeId) {

        List<PriceByUnitOfPrice> priceByUnitOfPriceList = createPriceByUnitOfPriceForEmptyPriceInfoList();
        final PriceHierarchy priceHierarchy = createPriceHierarchy(PriceEnums.Level.STORE, storeNodeId);

        priceHierarchy.setPriceByUnitOfPriceList(priceByUnitOfPriceList);
        priceHierarchy.setSapSiteCode(Constant.STORE_ID_DEFAULT);

        final ArrayList<PriceHierarchy> priceHierarchies = new ArrayList<>();
        priceHierarchies.add(priceHierarchy);

        final RetailPrice price = new RetailPrice();
        price.setProductId(productId);
        price.setAssortmentListType(PriceEnums.AssortmentListType.Foods);
        price.setPriceHierarchies(priceHierarchies);
        return price;
    }

    public static RetailPrice getEmptyStorePriceAndPriceAtPriceList(final String productId, String storeNodeId) {

        final ArrayList<PriceHierarchy> priceHierarchies = new ArrayList<>();
        List<PriceByUnitOfPrice> priceByUnitOfPriceList = createPriceByUnitOfPriceForEmptyPriceInfoList();
        final PriceHierarchy priceHierarchy = createPriceHierarchy(PriceEnums.Level.STORE, storeNodeId);

        priceHierarchy.setPriceByUnitOfPriceList(priceByUnitOfPriceList);
        priceHierarchy.setSapSiteCode(Constant.STORE_ID_DEFAULT);

        final PriceHierarchy priceHierarchy1 = createPriceHierarchy(PriceEnums.Level.PRICELIST, NODE_ID_09);
        priceHierarchies.add(priceHierarchy);

        List<PriceByUnitOfPrice> priceByUnitOfPriceList1 = createPriceByUnitOfPriceForSingleCurrency();
        priceHierarchy1.setPriceByUnitOfPriceList(priceByUnitOfPriceList1);
        priceHierarchies.add(priceHierarchy1);

        final RetailPrice price = new RetailPrice();
        price.setProductId(productId);
        price.setAssortmentListType(PriceEnums.AssortmentListType.Foods);
        price.setPriceHierarchies(priceHierarchies);
        return price;
    }

    public static RetailPrice getBasicTprPrice(final String productId, String storeNodeId) {

        List<PriceByUnitOfPrice> priceByUnitOfPriceList = createTprPriceByUnitOfPriceForSingleCurrency();
        final PriceHierarchy priceHierarchy = createPriceHierarchy(PriceEnums.Level.STORE, storeNodeId);

        priceHierarchy.setPriceByUnitOfPriceList(priceByUnitOfPriceList);
        priceHierarchy.setSapSiteCode(Constant.STORE_ID_DEFAULT);

        final ArrayList<PriceHierarchy> priceHierarchies = new ArrayList<>();
        priceHierarchies.add(priceHierarchy);

        final RetailPrice price = new RetailPrice();
        price.setProductId(productId);
        price.setAssortmentListType(PriceEnums.AssortmentListType.ClothingAndHome);
        price.setPriceHierarchies(priceHierarchies);
        return price;
    }

    public static RetailPrice getPriceListTprPrice(final String productId) {

        List<PriceByUnitOfPrice> priceByUnitOfPriceList = createTprPriceByUnitOfPriceForSingleCurrency();
        final PriceHierarchy priceHierarchy = createPriceHierarchy(PriceEnums.Level.PRICELIST, NODE_ID_01);

        priceHierarchy.setPriceByUnitOfPriceList(priceByUnitOfPriceList);

        final ArrayList<PriceHierarchy> priceHierarchies = new ArrayList<>();
        priceHierarchies.add(priceHierarchy);

        final RetailPrice price = new RetailPrice();
        price.setProductId(productId);
        price.setAssortmentListType(PriceEnums.AssortmentListType.ClothingAndHome);
        price.setPriceHierarchies(priceHierarchies);
        return price;
    }

    public static RetailPrice getOrganisationPrice(final String productId) {

        List<PriceByUnitOfPrice> priceByUnitOfPriceList = createPriceByUnitOfPriceForSingleCurrency();
        final PriceHierarchy priceHierarchy = createPriceHierarchy(PriceEnums.Level.ORGANISATION, Constant.ORGANISATION_ID_DEFAULT);
        priceHierarchy.setPriceByUnitOfPriceList(priceByUnitOfPriceList);

        final ArrayList<PriceHierarchy> priceHierarchies = new ArrayList<>();
        priceHierarchies.add(priceHierarchy);

        final RetailPrice price = new RetailPrice();
        price.setProductId(productId);
        price.setAssortmentListType(PriceEnums.AssortmentListType.ClothingAndHome);
        price.setPriceHierarchies(priceHierarchies);
        return price;
    }

    public static RetailPrice getPriceListFoodsLastRetailPrice(final String productId) {

        List<PriceByUnitOfPrice> priceByUnitOfPriceList = createFoodsLastRetailPriceByUnitOfPriceForSingleCurrency();
        final PriceHierarchy priceHierarchy = createPriceHierarchy(PriceEnums.Level.PRICELIST, NODE_ID_01);

        priceHierarchy.setPriceByUnitOfPriceList(priceByUnitOfPriceList);

        final ArrayList<PriceHierarchy> priceHierarchies = new ArrayList<>();
        priceHierarchies.add(priceHierarchy);

        final RetailPrice price = new RetailPrice();
        price.setProductId(productId);
        price.setAssortmentListType(PriceEnums.AssortmentListType.Foods);
        price.setPriceHierarchies(priceHierarchies);
        return price;
    }

    public static RetailPrice getStorePriceWithMultipleCurrencies(final String productId, PriceEnums.Level level, String storeNodeId) {
        List<PriceByUnitOfPrice> priceByUnitOfPriceList = createPriceByUnitOfPriceForSingleCurrency();

        final PriceHierarchy priceHierarchy = createPriceHierarchy(level, storeNodeId);
        priceHierarchy.setPriceByUnitOfPriceList(priceByUnitOfPriceList);

        final ArrayList<PriceHierarchy> priceHierarchies = new ArrayList<>();
        priceHierarchies.add(priceHierarchy);

        final RetailPrice price = new RetailPrice();
        price.setProductId(productId);
        price.setPriceHierarchies(priceHierarchies);
        return price;
    }

    public static RetailPrice getBasicPrice() {
        return PriceFactory.getBasicPrice(DEFAULT_PRICE_ID);
    }

    public static RetailPrice getBasicPrice(final String priceId) {

        List<PriceByUnitOfPrice> priceByUnitOfPriceList = createPriceByUnitOfPriceForSingleCurrency();

        final PriceHierarchy priceHierarchy = createPriceHierarchy(PriceEnums.Level.PRICELIST, Constant.PRICELIST_ID_DEFAULT);
        priceHierarchy.setPriceByUnitOfPriceList(priceByUnitOfPriceList);

        final PriceHierarchy priceHierarchy1 = createPriceHierarchy(PriceEnums.Level.PRICELIST, Constant.ORGANISATION_ID_DEFAULT);
        priceHierarchy1.setPriceByUnitOfPriceList(priceByUnitOfPriceList);

        final ArrayList<PriceHierarchy> priceHierarchies = new ArrayList<>();
        priceHierarchies.add(priceHierarchy);
        priceHierarchies.add(priceHierarchy1);


        final RetailPrice price = new RetailPrice();
        price.setProductId(priceId);
        price.setAssortmentListType(PriceEnums.AssortmentListType.ClothingAndHome);
        price.setPriceHierarchies(priceHierarchies);
        return price;
    }

    public static RetailPrice getBasicPriceForAdminLabel(final String priceId) {

        List<PriceByUnitOfPrice> priceByUnitOfPriceList = createPriceByUnitOfPriceForSingleCurrency();

        final PriceHierarchy priceHierarchy = createPriceHierarchy(PriceEnums.Level.PRICELIST, Constant.PRICELIST_ID_DEFAULT);
        priceHierarchy.setPriceByUnitOfPriceList(priceByUnitOfPriceList);

        final PriceHierarchy priceHierarchy1 = createPriceHierarchy(PriceEnums.Level.PRICELIST, Constant.ORGANISATION_ID_DEFAULT);
        priceHierarchy1.setPriceByUnitOfPriceList(priceByUnitOfPriceList);

        final ArrayList<PriceHierarchy> priceHierarchies = new ArrayList<>();
        priceHierarchies.add(priceHierarchy);
        priceHierarchies.add(priceHierarchy1);


        final RetailPrice price = new RetailPrice();
        price.setProductId(priceId);
        price.setAssortmentListType(PriceEnums.AssortmentListType.ClothingAndHome);
        price.setPriceHierarchies(priceHierarchies);
        price.setLastUpdatedNodeId(NODE_ID_NA);
        return price;
    }

    public static RetailPrice getBasicPriceWhenValidToMatchesToday(final String priceId) {

        List<PriceByUnitOfPrice> priceByUnitOfPriceList = createCurrentPriceByUnitOfPriceForSingleCurrency();

        final PriceHierarchy priceHierarchy = createPriceHierarchy(PriceEnums.Level.PRICELIST, Constant.PRICELIST_ID_DEFAULT);
        priceHierarchy.setPriceByUnitOfPriceList(priceByUnitOfPriceList);

        final PriceHierarchy priceHierarchy1 = createPriceHierarchy(PriceEnums.Level.ORGANISATION, Constant.ORGANISATION_ID_DEFAULT);
        priceHierarchy1.setPriceByUnitOfPriceList(priceByUnitOfPriceList);

        final ArrayList<PriceHierarchy> priceHierarchies = new ArrayList<>();
        priceHierarchies.add(priceHierarchy);
        priceHierarchies.add(priceHierarchy1);


        final RetailPrice price = new RetailPrice();
        price.setProductId(priceId);
        price.setAssortmentListType(PriceEnums.AssortmentListType.ClothingAndHome);
        price.setPriceHierarchies(priceHierarchies);

        return price;
    }

    public static RetailPrice getBasicPromotionalPrice(final String priceId) {

        List<PriceByUnitOfPrice> priceByUnitOfPriceList = createPromotionalPriceByUnitOfPriceForSingleCurrency();

        final PriceHierarchy priceHierarchy = createPriceHierarchy(PriceEnums.Level.PRICELIST, Constant.PRICELIST_ID_DEFAULT);
        priceHierarchy.setPriceByUnitOfPriceList(priceByUnitOfPriceList);

        final PriceHierarchy priceHierarchy1 = createPriceHierarchy(PriceEnums.Level.PRICELIST, Constant.ORGANISATION_ID_DEFAULT);
        priceHierarchy1.setPriceByUnitOfPriceList(priceByUnitOfPriceList);

        final ArrayList<PriceHierarchy> priceHierarchies = new ArrayList<>();
        priceHierarchies.add(priceHierarchy);
        priceHierarchies.add(priceHierarchy1);


        final RetailPrice price = new RetailPrice();
        price.setProductId(priceId);
        price.setAssortmentListType(PriceEnums.AssortmentListType.ClothingAndHome);
        price.setPriceHierarchies(priceHierarchies);

        return price;
    }

    public static RetailPrice getBasicPriceOfConditionTypeZmsp(final String priceId) {

        List<PriceByUnitOfPrice> priceByUnitOfPriceList = createPriceByUnitOfPriceForZmspForSingleCurrency();

        final PriceHierarchy priceHierarchy = createPriceHierarchy(PriceEnums.Level.PRICELIST, Constant.MIN_PRICE_NODE_ID);
        priceHierarchy.setPriceByUnitOfPriceList(priceByUnitOfPriceList);

        final ArrayList<PriceHierarchy> priceHierarchies = new ArrayList<>();
        priceHierarchies.add(priceHierarchy);

        final RetailPrice price = new RetailPrice();
        price.setProductId(priceId);
        price.setAssortmentListType(PriceEnums.AssortmentListType.ClothingAndHome);
        price.setPriceHierarchies(priceHierarchies);

        return price;
    }

    public static RetailPrice getBasicPriceWithMultipleCurrencies() {
        return PriceFactory.getBasicPriceWithMultipleCurrencies(DEFAULT_PRICE_ID);
    }

    public static RetailPrice getBasicPriceWithMultipleCurrencies(final String priceId) {

        List<PriceByUnitOfPrice> priceByUnitOfPriceList = createPriceByUnitOfPriceWithMultipleCurrencies();

        final PriceHierarchy priceHierarchy = createPriceHierarchy(PriceEnums.Level.PRICELIST, Constant.PRICELIST_ID_DEFAULT);
        priceHierarchy.setPriceByUnitOfPriceList(priceByUnitOfPriceList);

        final PriceHierarchy priceHierarchy1 = createPriceHierarchy(PriceEnums.Level.PRICELIST, Constant.ORGANISATION_ID_DEFAULT);
        priceHierarchy1.setPriceByUnitOfPriceList(priceByUnitOfPriceList);

        final ArrayList<PriceHierarchy> priceHierarchies = new ArrayList<>();
        priceHierarchies.add(priceHierarchy);
        priceHierarchies.add(priceHierarchy1);


        final RetailPrice price = new RetailPrice();
        price.setProductId(priceId);
        price.setPriceHierarchies(priceHierarchies);

        return price;
    }

    public static RetailPrice getStorePriceWithSapSiteCode(final String priceId) {

        List<PriceByUnitOfPrice> priceByUnitOfPriceList = createPriceByUnitOfPriceForSingleCurrency();

        final PriceHierarchy priceHierarchy = createPriceHierarchy(PriceEnums.Level.STORE, Constant.STORE_ID_DEFAULT);
        priceHierarchy.setPriceByUnitOfPriceList(priceByUnitOfPriceList);
        priceHierarchy.setSapSiteCode(Constant.STORE_ID_DEFAULT);

        final ArrayList<PriceHierarchy> priceHierarchies = new ArrayList<>();
        priceHierarchies.add(priceHierarchy);

        final RetailPrice price = new RetailPrice();
        price.setProductId(priceId);
        price.setPriceHierarchies(priceHierarchies);

        return price;
    }

    public static RetailPrice getBasicPriceWithMultipleUnitOfPrices(final String priceId) {

        List<PriceByUnitOfPrice> priceByUnitOfPriceList = createPriceWithMultipleUnitOfPrices();

        final PriceHierarchy priceHierarchy = createPriceHierarchy(PriceEnums.Level.PRICELIST, Constant.PRICELIST_ID_DEFAULT);
        priceHierarchy.setPriceByUnitOfPriceList(priceByUnitOfPriceList);

        final PriceHierarchy priceHierarchy1 = createPriceHierarchy(PriceEnums.Level.PRICELIST, Constant.ORGANISATION_ID_DEFAULT);
        priceHierarchy1.setPriceByUnitOfPriceList(priceByUnitOfPriceList);

        final ArrayList<PriceHierarchy> priceHierarchies = new ArrayList<>();
        priceHierarchies.add(priceHierarchy);
        priceHierarchies.add(priceHierarchy1);


        final RetailPrice price = new RetailPrice();
        price.setProductId(priceId);
        price.setPriceHierarchies(priceHierarchies);

        return price;
    }

    public static List<PriceByCurrency> createPriceByCurrencyList() {
        final PriceByCurrency priceByCurrency = new PriceByCurrency();

        final PriceInfo priceInfo = PriceInfoFactory.createPriceInfo();

        final PriceInfo priceInfo2 = PriceInfoFactory.createPriceInfo2();

        priceByCurrency.setPriceInfoList(Arrays.asList(priceInfo, priceInfo2));
        priceByCurrency.setCurrency(Constant.CURRENCY_EUR);

        return Arrays.asList(priceByCurrency);
    }


    public static List<PriceByCurrency> createPriceByCurrencyListForEmptyPriceInfoList() {
        final PriceByCurrency priceByCurrency = new PriceByCurrency();
        priceByCurrency.setPriceInfoList(new ArrayList<>());
        priceByCurrency.setCurrency(Constant.CURRENCY_EUR);
        return Arrays.asList(priceByCurrency);
    }


    public static List<PriceByCurrency> createPriceByCurrencyListForCurrentPrice() {
        final PriceByCurrency priceByCurrency = new PriceByCurrency();

        final PriceInfo priceInfo = PriceInfoFactory.createPriceInfo();

        final PriceInfo priceInfo2 = PriceInfoFactory.createPriceInfoWithValidToMatchingToday();

        priceByCurrency.setPriceInfoList(Arrays.asList(priceInfo, priceInfo2));
        priceByCurrency.setCurrency(Constant.CURRENCY_EUR);

        return Arrays.asList(priceByCurrency);
    }

    public static List<PriceByCurrency> createTprPriceByCurrencyList() {
        final PriceByCurrency priceByCurrency = new PriceByCurrency();

        final PriceInfo priceInfo = PriceInfoFactory.createTprPriceInfo();

        priceByCurrency.setPriceInfoList(Arrays.asList(priceInfo));
        priceByCurrency.setCurrency(Constant.CURRENCY_EUR);

        return Arrays.asList(priceByCurrency);
    }

    public static List<PriceByCurrency> createPromotionalPriceByCurrencyList() {
        final PriceByCurrency priceByCurrency = new PriceByCurrency();

        final PriceInfo priceInfo = PriceInfoFactory.createPromotionalPriceInfo();

        priceByCurrency.setPriceInfoList(Arrays.asList(priceInfo));
        priceByCurrency.setCurrency(Constant.CURRENCY_EUR);

        return Arrays.asList(priceByCurrency);
    }

    public static List<PriceByCurrency> createFoodsLastRetailPriceByCurrencyList() {
        final PriceByCurrency priceByCurrency = new PriceByCurrency();

        final PriceInfo priceInfo = PriceInfoFactory.createFoodsLastRetailPriceInfo();

        priceByCurrency.setPriceInfoList(Arrays.asList(priceInfo));
        priceByCurrency.setCurrency(Constant.CURRENCY_EUR);

        return Arrays.asList(priceByCurrency);
    }

    public static List<PriceByCurrency> createZmspPriceByCurrencyList() {
        final PriceByCurrency priceByCurrency = new PriceByCurrency();

        final PriceInfo priceInfo = PriceInfoFactory.createPriceInfoZmsp();

        priceByCurrency.setPriceInfoList(Arrays.asList(priceInfo));
        priceByCurrency.setCurrency(Constant.CURRENCY_EUR);

        return Arrays.asList(priceByCurrency);
    }

    public static List<PriceByCurrency> createPriceByCurrencyListWithMultipleCurrencies() {
        final PriceByCurrency priceByCurrency = new PriceByCurrency();
        final PriceInfo priceInfo = PriceInfoFactory.createPriceInfo();
        priceByCurrency.setPriceInfoList(Arrays.asList(priceInfo));
        priceByCurrency.setCurrency(Constant.CURRENCY_GBP);

        final PriceByCurrency priceByCurrency2 = new PriceByCurrency();
        final PriceInfo priceInfo2 = PriceInfoFactory.createPriceInfo2();
        priceByCurrency2.setPriceInfoList(Arrays.asList(priceInfo2));
        priceByCurrency2.setCurrency(Constant.CURRENCY_EUR);

        return Arrays.asList(priceByCurrency, priceByCurrency2);
    }

    public static PriceHierarchy createPriceHierarchy(PriceEnums.Level level, String nodeId) {
        final PriceHierarchy priceHierarchy = new PriceHierarchy();
        priceHierarchy.setLevel(level);
        priceHierarchy.setNodeId(nodeId);
        return priceHierarchy;
    }

    public static List<PriceByUnitOfPrice> createPriceByUnitOfPriceForSingleCurrency() {
        List<PriceByUnitOfPrice> priceByUnitOfPriceList = new ArrayList<>();
        PriceByUnitOfPrice priceByUnitOfPrice = createPriceByUnitOfPrice(PriceEnums.UnitOfPrice.EA, true);
        List<PriceByCurrency> priceByCurrencyList = createPriceByCurrencyList();
        priceByUnitOfPrice.setPriceByCurrency(priceByCurrencyList);
        priceByUnitOfPriceList.add(priceByUnitOfPrice);
        return priceByUnitOfPriceList;
    }

    public static List<PriceByUnitOfPrice> createPriceByUnitOfPriceForEmptyPriceInfoList() {
        List<PriceByUnitOfPrice> priceByUnitOfPriceList = new ArrayList<>();
        PriceByUnitOfPrice priceByUnitOfPrice = createPriceByUnitOfPrice(PriceEnums.UnitOfPrice.EA, true);
        List<PriceByCurrency> priceByCurrencyList = createPriceByCurrencyListForEmptyPriceInfoList();
        priceByUnitOfPrice.setPriceByCurrency(priceByCurrencyList);
        priceByUnitOfPriceList.add(priceByUnitOfPrice);
        return priceByUnitOfPriceList;
    }


    public static List<PriceByUnitOfPrice> createCurrentPriceByUnitOfPriceForSingleCurrency() {
        List<PriceByUnitOfPrice> priceByUnitOfPriceList = new ArrayList<>();
        PriceByUnitOfPrice priceByUnitOfPrice = createPriceByUnitOfPrice(PriceEnums.UnitOfPrice.EA, true);
        List<PriceByCurrency> priceByCurrencyList = createPriceByCurrencyListForCurrentPrice();
        priceByUnitOfPrice.setPriceByCurrency(priceByCurrencyList);
        priceByUnitOfPriceList.add(priceByUnitOfPrice);
        return priceByUnitOfPriceList;
    }

    public static List<PriceByUnitOfPrice> createPromotionalPriceByUnitOfPriceForSingleCurrency() {
        List<PriceByUnitOfPrice> priceByUnitOfPriceList = new ArrayList<>();
        PriceByUnitOfPrice priceByUnitOfPrice = createPriceByUnitOfPrice(PriceEnums.UnitOfPrice.KGM, true);
        List<PriceByCurrency> priceByCurrencyList = createPromotionalPriceByCurrencyList();
        priceByUnitOfPrice.setPriceByCurrency(priceByCurrencyList);
        priceByUnitOfPriceList.add(priceByUnitOfPrice);
        return priceByUnitOfPriceList;
    }

    public static List<PriceByUnitOfPrice> createTprPriceByUnitOfPriceForSingleCurrency() {
        List<PriceByUnitOfPrice> priceByUnitOfPriceList = new ArrayList<>();
        PriceByUnitOfPrice priceByUnitOfPrice = createPriceByUnitOfPrice(PriceEnums.UnitOfPrice.KGM, true);
        List<PriceByCurrency> priceByCurrencyList = createTprPriceByCurrencyList();
        priceByUnitOfPrice.setPriceByCurrency(priceByCurrencyList);
        priceByUnitOfPriceList.add(priceByUnitOfPrice);
        return priceByUnitOfPriceList;
    }

    public static List<PriceByUnitOfPrice> createPriceByUnitOfPriceForZmspForSingleCurrency() {
        List<PriceByUnitOfPrice> priceByUnitOfPriceList = new ArrayList<>();
        PriceByUnitOfPrice priceByUnitOfPrice = createPriceByUnitOfPrice(PriceEnums.UnitOfPrice.EA, true);
        List<PriceByCurrency> priceByCurrencyList = createZmspPriceByCurrencyList();
        priceByUnitOfPrice.setPriceByCurrency(priceByCurrencyList);
        priceByUnitOfPriceList.add(priceByUnitOfPrice);
        return priceByUnitOfPriceList;
    }

    public static List<PriceByUnitOfPrice> createFoodsLastRetailPriceByUnitOfPriceForSingleCurrency() {
        List<PriceByUnitOfPrice> priceByUnitOfPriceList = new ArrayList<>();
        PriceByUnitOfPrice priceByUnitOfPrice = createPriceByUnitOfPrice(PriceEnums.UnitOfPrice.KGM, true);
        List<PriceByCurrency> priceByCurrencyList = createFoodsLastRetailPriceByCurrencyList();
        priceByUnitOfPrice.setPriceByCurrency(priceByCurrencyList);
        priceByUnitOfPriceList.add(priceByUnitOfPrice);
        return priceByUnitOfPriceList;
    }

    public static List<PriceByUnitOfPrice> createPriceByUnitOfPriceWithMultipleCurrencies() {
        List<PriceByUnitOfPrice> priceByUnitOfPriceList = new ArrayList<>();
        PriceByUnitOfPrice priceByUnitOfPrice = createPriceByUnitOfPrice(PriceEnums.UnitOfPrice.EA, true);
        List<PriceByCurrency> priceByCurrencyList = createPriceByCurrencyListWithMultipleCurrencies();
        priceByUnitOfPrice.setPriceByCurrency(priceByCurrencyList);
        priceByUnitOfPriceList.add(priceByUnitOfPrice);
        return priceByUnitOfPriceList;
    }

    public static List<PriceByUnitOfPrice> createPriceWithMultipleUnitOfPrices() {
        List<PriceByUnitOfPrice> priceByUnitOfPriceList = new ArrayList<>();
        PriceByUnitOfPrice priceByUnitOfPrice1 = createPriceByUnitOfPrice(PriceEnums.UnitOfPrice.EA, true);
        List<PriceByCurrency> priceByCurrencyList = createPriceByCurrencyList();
        priceByUnitOfPrice1.setPriceByCurrency(priceByCurrencyList);
        priceByUnitOfPriceList.add(priceByUnitOfPrice1);

        PriceByUnitOfPrice priceByUnitOfPrice2 = createPriceByUnitOfPrice(PriceEnums.UnitOfPrice.KGM, false);
        priceByUnitOfPrice2.setPriceByCurrency(priceByCurrencyList);
        priceByUnitOfPriceList.add(priceByUnitOfPrice2);

        return priceByUnitOfPriceList;
    }

    private static PriceByUnitOfPrice createPriceByUnitOfPrice(PriceEnums.UnitOfPrice unitOfPrice, boolean active) {
        final PriceByUnitOfPrice priceByUnitOfPrice = new PriceByUnitOfPrice();
        priceByUnitOfPrice.setActive(active);
        priceByUnitOfPrice.setUnitOfPrice(unitOfPrice);
        return priceByUnitOfPrice;
    }

    public static AdminPrice getAdminPrice() {
        final AdminPrice adminPrice = new AdminPrice();
        adminPrice.setLabelType("J");
        adminPrice.setLastUpdatedTimeStamp(Instant.now());
        return adminPrice;
    }

    // wholesale price code

    public static WholesalePrice getWholesalePrice() {
        return PriceFactory.getWholesalePrice(DEFAULT_PRICE_ID);
    }

    public static WholesalePrice getWholesalePrice(final String priceId) {
        final WholesalePrice wholesalePrice = getWholeSaleBasicPrice(priceId);

        return wholesalePrice;
    }

    public static List<com.marksandspencer.price.domain.mapper.objects.Price> getWholesalePrices() {
        List<WholesalePrice> wholesalePrices = new ArrayList<>();
        List<com.marksandspencer.price.domain.mapper.objects.Price> mappedPrices = new ArrayList<>();

        wholesalePrices.add(PriceFactory.getWholesalePrice(PRODUCT1));
        wholesalePrices.add(PriceFactory.getWholesalePrice(PRODUCT2));
        wholesalePrices.forEach((price) -> mappedPrices.add(PriceMapper.mapPrice(price)));
        return mappedPrices;
    }

    public static WholesalePrice getWholeSaleBasicPrice(final String priceId) {

        List<PriceByUnitOfPrice> priceByUnitOfPriceList = createPriceByUnitOfPriceForSingleCurrency();

        final PriceHierarchy priceHierarchy = createPriceHierarchy(PriceEnums.Level.PRICELIST, Constant.PRICELIST_ID_DEFAULT);
        priceHierarchy.setPriceByUnitOfPriceList(priceByUnitOfPriceList);

        final PriceHierarchy priceHierarchy1 = createPriceHierarchy(PriceEnums.Level.PRICELIST, Constant.ORGANISATION_ID_DEFAULT);
        priceHierarchy1.setPriceByUnitOfPriceList(priceByUnitOfPriceList);

        final ArrayList<PriceHierarchy> priceHierarchies = new ArrayList<>();
        priceHierarchies.add(priceHierarchy);
        priceHierarchies.add(priceHierarchy1);


        final WholesalePrice wholesalePrice = new WholesalePrice();
        wholesalePrice.setProductId(priceId);
        wholesalePrice.setAssortmentListType(PriceEnums.AssortmentListType.ClothingAndHome);
        wholesalePrice.setPriceHierarchies(priceHierarchies);

        return wholesalePrice;
    }

    //new enpoint price listing by validfrom date

    public static PageImpl<PriceListingByStartDate> getPriceListByValidFromDate() {
        List<PriceListingByStartDate> priceListing = new ArrayList<>();

        PriceListingByStartDate priceListingByStartDate1 = getPriceListing(PRODUCT1);
        PriceListingByStartDate priceListingByStartDate2 = getPriceListing(PRODUCT2);

        priceListing.add(priceListingByStartDate1);
        priceListing.add(priceListingByStartDate2);
        Pageable pageable = PageRequest.of(0, 10);
        final PageImpl<PriceListingByStartDate> pagePriceListings;
        pagePriceListings = new PageImpl<>(priceListing, pageable, 1);

        return pagePriceListings;
    }

    public static PriceListingByStartDate getPriceListing(String productId) {

        PriceListingByStartDate priceListingByStartDate = new PriceListingByStartDate();

        LocalDate startDate = LocalDate.of(2016, Month.AUGUST, 07);
        LocalDate endDate = LocalDate.of(2017, Month.AUGUST, 07);
        priceListingByStartDate.setAmount(AMOUNT);
        priceListingByStartDate.setConditionType(PriceEnums.ConditionType.RETAIL);
        priceListingByStartDate.setValidFrom(startDate);
        priceListingByStartDate.setValidTo(endDate);
        priceListingByStartDate.setProductId(PRODUCT1);
        priceListingByStartDate.setLevel(PriceEnums.Level.PRICELIST);
        priceListingByStartDate.setNodeId(NODEID);
        priceListingByStartDate.setCurrency(CURRENCY);

        return priceListingByStartDate;
    }

    public static FuturePriceListingByStartDate getFuturePriceListing(String productId) {

        FuturePriceListingByStartDate priceListingByStartDate = new FuturePriceListingByStartDate();

        LocalDate startDate = LocalDate.of(2016, Month.AUGUST, 07);

        priceListingByStartDate.setCurrency(CURRENCY);
        com.marksandspencer.price.domain.mapper.objects.PriceInfo priceInfo = new com.marksandspencer.price.domain.mapper.objects.PriceInfo();
        priceInfo.setAmount(AMOUNT);
        priceInfo.setValidFrom(startDate);
        LocalDate endDate = LocalDate.of(2017, Month.AUGUST, 07);
        priceInfo.setValidTo(endDate);
        priceInfo.setConditionType(PriceEnums.ConditionType.RETAIL);
        List<com.marksandspencer.price.domain.mapper.objects.PriceInfo> priceInfos = new ArrayList<>();
        priceInfos.add(priceInfo);
        priceListingByStartDate.setProductId(PRODUCT1);
        priceListingByStartDate.setLevel(PriceEnums.Level.PRICELIST);
        priceListingByStartDate.setNodeId(NODEID);
        priceListingByStartDate.setPriceInfoList(priceInfos);
        return priceListingByStartDate;
    }

    public static GlnToSapSiteCodeCache getGlnToSapSiteCodeCache(String nodeId, String value) {
        GlnToSapSiteCodeCache glnToSapSiteCodeCache = new GlnToSapSiteCodeCache();
        glnToSapSiteCodeCache.setId(nodeId);
        glnToSapSiteCodeCache.setValue(value);
        return glnToSapSiteCodeCache;
    }

    public static PageImpl<FuturePriceListingByStartDate> getFuturePriceByStartDate() {

        List<FuturePriceListingByStartDate> priceListing = new ArrayList<>();

        FuturePriceListingByStartDate futurePriceByStartDate1 = getFuturePriceListing(PRODUCT1);
        FuturePriceListingByStartDate futurePriceByStartDate2 = getFuturePriceListing(PRODUCT2);

        priceListing.add(futurePriceByStartDate1);
        priceListing.add(futurePriceByStartDate2);

        final PageImpl<FuturePriceListingByStartDate> pagePriceListings;
        Pageable pageable = PageRequest.of(0, 10);
        pagePriceListings = new PageImpl<>(priceListing, pageable, 1);

        return pagePriceListings;
    }

    public static RetailPrice getFoodsLastRetailPrice(final String productId, String storeNodeId) {

        List<PriceByUnitOfPrice> priceByUnitOfPriceList = createFoodsLastRetailPriceByUnitOfPriceForSingleCurrency();
        final PriceHierarchy priceHierarchy = createPriceHierarchy(PriceEnums.Level.STORE, storeNodeId);
        priceHierarchy.setPriceByUnitOfPriceList(priceByUnitOfPriceList);
        priceHierarchy.setSapSiteCode(Constant.STORE_ID_DEFAULT);

        final ArrayList<PriceHierarchy> priceHierarchies = new ArrayList<>();
        priceHierarchies.add(priceHierarchy);

        final RetailPrice price = new RetailPrice();
        price.setProductId(productId);
        price.setAssortmentListType(PriceEnums.AssortmentListType.Foods);
        price.setPriceHierarchies(priceHierarchies);
        return price;

    }
}
