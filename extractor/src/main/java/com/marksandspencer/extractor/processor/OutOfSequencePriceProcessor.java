package com.marksandspencer.extractor.processor;

import com.marksandspencer.extractor.component.PriceAssembler;
import com.marksandspencer.extractor.component.PriceHelper;
import com.marksandspencer.extractor.domain.persistence.Price;
import com.marksandspencer.extractor.domain.persistence.PriceByCurrency;
import com.marksandspencer.extractor.domain.persistence.PriceByUnitOfPrice;
import com.marksandspencer.extractor.domain.persistence.PriceHierarchy;
import com.marksandspencer.extractor.domain.persistence.PriceInfo;
import com.marksandspencer.extractor.repository.PriceRepository;
import com.marksandspencer.extractor.repository.impl.PriceRepositoryImpl;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Component
public class OutOfSequencePriceProcessor {


    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    @Autowired
    private PriceHelper priceHelper;

    @Autowired
    private PriceRepositoryImpl priceRepositoryImpl;

    @Autowired
    private PriceRepository priceRepository;

    @Autowired
    private PriceAssembler priceAssembler;


    public void processPrice(Price existingPrice, Price newPrice, String messageId) {

        Price updatedNewPrice = priceAssembler.returnPriceWithValidDatesArrangedinSequence(newPrice, messageId);

        updateExistingPrice(updatedNewPrice, existingPrice);

    }

    private void updateExistingPrice(final Price updatedNewPrice, final Price existingPrice) {
        List<PriceHierarchy> priceHierarchies = priceHelper.filterExistingPriceByNodeId(existingPrice, updatedNewPrice);
        if (priceHierarchies.size() > 0) {
            Price priceWithMergedDates = returnPriceWithExistingAndNewDatesMerged(updatedNewPrice, existingPrice.getCreatedTimeStamp(), priceHierarchies);
            if (priceWithMergedDates != null) {
                priceRepositoryImpl.removePriceHierarchy(updatedNewPrice.getProductId(), priceHierarchies.get(0).getNodeId());
                priceRepositoryImpl.updateHierarchy(priceWithMergedDates);
            } else {
                logger.info("Not updating price as the dates are same");
            }
        } else {
            priceRepositoryImpl.updateHierarchy(updatedNewPrice);
        }
        logger.info("Price Updated Successfully");
    }

    private Price returnPriceWithExistingAndNewDatesMerged(final Price newPrice, final Instant createdTimeStamp, final List<PriceHierarchy> existingPriceHierarchies) {
        List<PriceByUnitOfPrice> newPriceByUnitOfPriceList = getPriceByUnitOfPriceList(newPrice);
        final PriceHierarchy existingPriceHierarchy = existingPriceHierarchies.get(0);
        List<PriceByUnitOfPrice> existingPriceByUnitOfPriceList = new ArrayList<>(existingPriceHierarchy.getPriceByUnitOfPriceList());

        List<PriceByUnitOfPrice> updatedPriceByUnitOfPriceList = splitAndMergePriceByUnitOfPriceDates(existingPriceByUnitOfPriceList, newPriceByUnitOfPriceList);
        Price updatedPrice = null;
        if (updatedPriceByUnitOfPriceList.size() > 0) {
            updatedPrice = createPrice(newPrice, updatedPriceByUnitOfPriceList, createdTimeStamp);
            updatedPrice.getPriceHierarchies().get(0).setLastUpdated(existingPriceHierarchy.getLastUpdated());
        }
        return updatedPrice;
    }

    private List<PriceByUnitOfPrice> getPriceByUnitOfPriceList(final Price newPrice) {
        List<PriceByUnitOfPrice> newPriceByUnitOfPrice = compareAndUpdatePriceStartDate(newPrice);
        return newPriceByUnitOfPrice;
    }

    private List<PriceByUnitOfPrice> compareAndUpdatePriceStartDate(final Price newPrice) {
        List<PriceByUnitOfPrice> newPriceByUnitOfPriceList = new ArrayList<>(newPrice.getPriceHierarchies().get(0).getPriceByUnitOfPriceList());
        for (final PriceByUnitOfPrice priceByUnitOfPrice : newPriceByUnitOfPriceList) {
            PriceInfo priceInfo = priceByUnitOfPrice.getPriceByCurrency().get(0).getPriceInfoList().get(0);
            LocalDate createdTimestamp = convertInstantToLocalDate(newPrice.getCreatedTimeStamp());
            if (priceInfo.getValidFrom().isBefore(createdTimestamp) && priceInfo.getValidTo().isAfter(createdTimestamp)) {
                priceInfo.setValidFrom(createdTimestamp);
            }
        }
        return newPriceByUnitOfPriceList;
    }

    private LocalDate convertInstantToLocalDate(Instant instant) {
        LocalDate localDate = LocalDateTime.ofInstant(instant, ZoneOffset.UTC).toLocalDate();
        return localDate;
    }

    private List<PriceByUnitOfPrice> splitAndMergePriceByUnitOfPriceDates(final List<PriceByUnitOfPrice> existingPriceByUnitOfPriceList, final List<PriceByUnitOfPrice> newPriceByUnitOfPriceList) {
        final List<PriceByUnitOfPrice> priceByUnitOfPriceList = new ArrayList<>();
        for (final PriceByUnitOfPrice existingPriceByUnitOfPrice : existingPriceByUnitOfPriceList) {
            final PriceByUnitOfPrice newPriceByUnitOfPrice = newPriceByUnitOfPriceList.stream()
                    .filter(priceByUnitOfPrice -> priceByUnitOfPrice.getUnitOfPrice().equals(existingPriceByUnitOfPrice.getUnitOfPrice()))
                    .findFirst()
                    .orElse(null);
            if (newPriceByUnitOfPrice != null) {
                final PriceByUnitOfPrice updatedPriceByUnitOfPrice = new PriceByUnitOfPrice();
                updatedPriceByUnitOfPrice.setUnitOfPrice(existingPriceByUnitOfPrice.getUnitOfPrice());
                updatedPriceByUnitOfPrice.setActive(newPriceByUnitOfPrice.isActive());
                updatedPriceByUnitOfPrice.setPriceByCurrency(splitAndMergePriceByCurrencyDates(existingPriceByUnitOfPrice.getPriceByCurrency(), newPriceByUnitOfPrice.getPriceByCurrency()));
                priceByUnitOfPriceList.add(updatedPriceByUnitOfPrice);
            } else {
                priceByUnitOfPriceList.add(existingPriceByUnitOfPrice);
            }
        }
        return priceByUnitOfPriceList;
    }

    private List<PriceByCurrency> splitAndMergePriceByCurrencyDates(final List<PriceByCurrency> existingPriceByCurrencyList, final List<PriceByCurrency> newPriceByCurrencyList) {
        final List<PriceByCurrency> updatedPriceByCurrencyList = new ArrayList<>();
        for (final PriceByCurrency existingPriceByCurrency : existingPriceByCurrencyList) {
            final PriceByCurrency newPriceByCurrency = newPriceByCurrencyList.stream().filter(priceByCurrency -> priceByCurrency.getCurrency().equals(existingPriceByCurrency.getCurrency())).findFirst().orElse(null);
            if (newPriceByCurrency != null) {
                final List<PriceInfo> updatedDates = splitAndMergeDates(existingPriceByCurrency.getPriceInfoList(), newPriceByCurrency.getPriceInfoList());
                newPriceByCurrency.setPriceInfoList(updatedDates);
                updatedPriceByCurrencyList.add(newPriceByCurrency);
            } else {
                updatedPriceByCurrencyList.add(existingPriceByCurrency);
            }
        }
        return updatedPriceByCurrencyList;
    }

    private List<PriceInfo> splitAndMergeDates(final List<PriceInfo> existingPricePriceInfoList, final List<PriceInfo> newPriceInfoList) {
        List<PriceInfo> priceInfoList = new ArrayList<>();
        boolean addExistingPrice = false;
        final PriceInfo newPriceInfo = newPriceInfoList.get(0);
        List<PriceInfo> pastDatesList = new ArrayList<>();
        List<PriceInfo> futureDatesList = new ArrayList<>();
        for (PriceInfo existingPriceInfo : existingPricePriceInfoList) {
            if (existingPriceInfo.getLastUpdated().equals(newPriceInfo.getLastUpdated())) {
                priceInfoList.add(existingPriceInfo);
            } else if (compareLastUpdated(existingPriceInfo, newPriceInfo)) {
                pastDatesList.add(existingPriceInfo);
            } else {
                futureDatesList.add(existingPriceInfo);
            }
        }

        List<PriceInfo> priceInfoWithNewPricesList = addNewPricesIfLastUpdatedNotEqualsExistingPrice(newPriceInfoList, priceInfoList, newPriceInfo);

        List<PriceInfo> priceInfoWithPastDatesList = processPastDates(priceInfoWithNewPricesList, addExistingPrice, newPriceInfo, pastDatesList);

        List<PriceInfo> updatedPriceInfo = processFutureDates(priceInfoWithPastDatesList, newPriceInfo, futureDatesList);

        List<PriceInfo> sortedPriceInfo = sortPrices(updatedPriceInfo);
        return sortedPriceInfo;
    }

    private List<PriceInfo> sortPrices(final List<PriceInfo> priceInfo) {
        Collections.sort(priceInfo, (o1, o2) -> o1.getValidFrom().isBefore(o2.getValidFrom()) ? -1 : (o1.getValidFrom().isAfter(o2.getValidFrom())) ? 1 : 0);
        return priceInfo;
    }

    private List<PriceInfo> addNewPricesIfLastUpdatedNotEqualsExistingPrice(final List<PriceInfo> newPriceInfoList, final List<PriceInfo> priceInfoList, final PriceInfo newPriceInfo) {
        List<PriceInfo> updatedNewPriceInfoList = new ArrayList<>(priceInfoList);
        if (updatedNewPriceInfoList.size() > 0) {
            for (PriceInfo priceInfo : newPriceInfoList) {
                if (!priceInfo.getLastUpdated().equals(newPriceInfo.getLastUpdated())) {
                    updatedNewPriceInfoList.add(priceInfo);
                }
            }
        } else {
            updatedNewPriceInfoList.addAll(newPriceInfoList);
        }
        return updatedNewPriceInfoList;
    }

    private List<PriceInfo> processPastDates(final List<PriceInfo> newPriceInfoList, boolean addExistingPrice, final PriceInfo newPriceInfo, final List<PriceInfo> pastDatesList) {
        boolean status = true;
        List<PriceInfo> priceInfoList = new ArrayList<>(newPriceInfoList);
        for (PriceInfo existingPriceInfo : pastDatesList) {

            if (checkIfFromDatesAreEqual(newPriceInfo, existingPriceInfo)) {
                if (compareLastUpdated(newPriceInfo, existingPriceInfo)) {
                    priceInfoList.remove(newPriceInfo);
                }
//                if (newPriceInfoList.size() == 1) {
//                   // addExistingPrice = false;
//                    continue;
//                } else {
                   // break;
//                }
                break;
            }
            if (status) {
                if (checkNewPriceStartDateIsBetweenExistingPriceDate(newPriceInfo, existingPriceInfo)) {
                    existingPriceInfo.setValidTo(newPriceInfo.getValidFrom().minus(1, ChronoUnit.DAYS));
                    status = false;
                    addExistingPrice = true;
                    priceInfoList.add(existingPriceInfo);
                    break;
                } else if (checkExistingPriceDatesIsBeforeNewPrice(newPriceInfo, existingPriceInfo)) {
                    addExistingPrice = true;
                } else if (checkNewPriceEndDateIsBetweenExistingPriceDate(newPriceInfo, existingPriceInfo)) {
                    if (compareLastUpdated(newPriceInfo, existingPriceInfo)) {
                        priceInfoList.remove(newPriceInfo);
                        newPriceInfo.setValidTo(existingPriceInfo.getValidFrom().minus(1, ChronoUnit.DAYS));
                        priceInfoList.add(newPriceInfo);
                        status = false;
                        addExistingPrice = true;
                    } else if (newPriceInfo.getLastUpdated().isAfter(existingPriceInfo.getLastUpdated()) && (!newPriceInfo.getValidTo().isEqual(existingPriceInfo.getValidTo()))) {
                        addExistingPrice = true;
                    }
                }
            }
            if (addExistingPrice) {
                priceInfoList.add(existingPriceInfo);
            }
        }
        return priceInfoList;
    }

    private List<PriceInfo> processFutureDates(final List<PriceInfo> priceInfoList, final PriceInfo newPriceInfo, final List<PriceInfo> futureDatesList) {
        List<PriceInfo> updatedPriceInfo = new ArrayList<>();
        if (!futureDatesList.isEmpty()) {
            boolean fromDateFound = false;
            boolean toDateFound = false;
            for (PriceInfo futurePriceInfo : futureDatesList) {
                if (newPriceInfo.getValidFrom().isEqual(futurePriceInfo.getValidFrom())) {
                    fromDateFound = true;
                }
                if (newPriceInfo.getValidTo().isEqual(futurePriceInfo.getValidTo())) {
                    toDateFound = true;
                }
            }
            if (fromDateFound && toDateFound) {
                updatedPriceInfo.addAll(futureDatesList);
            } else {
                PriceInfo futurePriceInfo = futureDatesList.get(0);
                for (PriceInfo priceInfo : priceInfoList) {
                    if (checkNewPriceFromDateIsBeforeFutureDate(futurePriceInfo, priceInfo)) {
                        if (!checkIfNewPriceValidToIsBeforeFuturePriceValidTo(futurePriceInfo, priceInfo)) {
                            priceInfo.setValidTo(futurePriceInfo.getValidFrom().minus(1, ChronoUnit.DAYS));
                        }
                        updatedPriceInfo.add(priceInfo);
                    }
                }
                updatedPriceInfo.addAll(futureDatesList);

            }
            PriceInfo firstFutureDatePriceInfo = futureDatesList.get(0);
            if (newPriceInfo.getValidTo().isAfter(firstFutureDatePriceInfo.getValidFrom()) && newPriceInfo.getValidFrom().isBefore(firstFutureDatePriceInfo.getValidFrom())) {
                updatedPriceInfo.remove(newPriceInfo);
                newPriceInfo.setValidTo(firstFutureDatePriceInfo.getValidFrom().minus(1, ChronoUnit.DAYS));
                updatedPriceInfo.add(newPriceInfo);
            }
        } else {
            updatedPriceInfo.addAll(priceInfoList);
        }

        return updatedPriceInfo;
    }

    private boolean checkIfNewPriceValidToIsBeforeFuturePriceValidTo(final PriceInfo futurePriceInfo, final PriceInfo priceInfo) {
        return priceInfo.getValidTo().isBefore(futurePriceInfo.getValidTo());
    }

    private boolean checkNewPriceFromDateIsBeforeFutureDate(final PriceInfo futurePriceInfo, final PriceInfo priceInfo) {
        return priceInfo.getValidFrom().isBefore(convertInstantToLocalDate(futurePriceInfo.getLastUpdated())) && priceInfo.getValidFrom().isBefore(futurePriceInfo.getValidFrom());
    }

    private boolean compareLastUpdated(final PriceInfo priceInfo1, final PriceInfo priceInfo2) {
        return priceInfo1.getLastUpdated().isBefore(priceInfo2.getLastUpdated());
    }

    private Price createPrice(final Price newPrice, List<PriceByUnitOfPrice> updatedPriceByUnitOfPriceList, final Instant createdTimeStamp) {
        Price price = new Price();
        price.setCreatedTimeStamp(createdTimeStamp);
        price.setProductId(newPrice.getProductId());
        price.setPriceHierarchies(createPriceHierarchy(updatedPriceByUnitOfPriceList, newPrice.getPriceHierarchies().get(0)));
        return price;
    }

    private List<PriceHierarchy> createPriceHierarchy(List<PriceByUnitOfPrice> updatedPriceByUnitOfPriceList, final PriceHierarchy newPriceHierarchy) {
        List<PriceHierarchy> priceHierarchies = new ArrayList<>();
        PriceHierarchy priceHierarchy = new PriceHierarchy();
        priceHierarchy.setNodeId(newPriceHierarchy.getNodeId());
        priceHierarchy.setLevel(newPriceHierarchy.getLevel());
        priceHierarchy.setLastUpdated(newPriceHierarchy.getLastUpdated());
        priceHierarchy.setPriceByUnitOfPriceList(updatedPriceByUnitOfPriceList);
        priceHierarchies.add(priceHierarchy);
        return priceHierarchies;
    }

    private boolean checkIfFromDatesAreEqual(PriceInfo newPriceInfo, PriceInfo existingPriceInfo) {
        return newPriceInfo.getValidFrom().isEqual(existingPriceInfo.getValidFrom());
    }

    private boolean checkNewPriceStartDateIsBetweenExistingPriceDate(PriceInfo newPriceInfo, PriceInfo existingPriceInfo) {
        return (newPriceInfo.getValidFrom().isAfter(existingPriceInfo.getValidFrom()) && newPriceInfo.getValidFrom().isBefore(existingPriceInfo.getValidTo()));
    }

    private boolean checkExistingPriceDatesIsBeforeNewPrice(PriceInfo newPriceInfo, PriceInfo existingPriceInfo) {
        return (existingPriceInfo.getValidFrom().isBefore(newPriceInfo.getValidFrom()) && existingPriceInfo.getValidTo().isBefore(newPriceInfo.getValidTo()));
    }

    private boolean checkNewPriceEndDateIsBetweenExistingPriceDate(PriceInfo newPriceInfo, PriceInfo existingPriceInfo) {
        return (newPriceInfo.getValidTo().isBefore(existingPriceInfo.getValidTo()) || newPriceInfo.getValidTo().isEqual(existingPriceInfo.getValidTo()));
    }


}
