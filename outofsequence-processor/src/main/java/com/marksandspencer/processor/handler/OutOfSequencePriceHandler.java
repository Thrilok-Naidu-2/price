package com.marksandspencer.processor.handler;

import com.marksandspencer.processor.component.PriceAssembler;
import com.marksandspencer.processor.component.PriceHelper;
import com.marksandspencer.processor.domain.persistence.Price;
import com.marksandspencer.processor.domain.persistence.PriceHierarchy;
import com.marksandspencer.processor.domain.persistence.PriceInfo;
import com.marksandspencer.processor.repository.PriceRepository;
import com.marksandspencer.processor.repository.impl.PriceRepositoryImpl;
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
public class OutOfSequencePriceHandler {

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
        List<PriceInfo> newPriceInfo = getPriceInfo(newPrice);
        List<PriceInfo> existingPriceInfo = new ArrayList<>(existingPriceHierarchies.get(0).getPriceInfoList());

        List<PriceInfo> updatePriceInfo = splitAndMergeDates(existingPriceInfo, newPriceInfo);
        Price updatedPrice = null;
        if (updatePriceInfo.size() > 0) {
            updatedPrice = createPrice(newPrice, updatePriceInfo, createdTimeStamp);
        }
        return updatedPrice;
    }

    private List<PriceInfo> getPriceInfo(final Price newPrice) {
        List<PriceInfo> newPriceInfo = compareAndUpdatePriceStartDate(newPrice);
        return newPriceInfo;
    }

    private List<PriceInfo> compareAndUpdatePriceStartDate(final Price newPrice) {
        List<PriceInfo> newPriceInfo = new ArrayList<>(newPrice.getPriceHierarchies().get(0).getPriceInfoList());
        PriceInfo priceInfo = newPriceInfo.get(0);
        LocalDate createdTimestamp = convertInstantToLocalDate(newPrice.getCreatedTimeStamp());
        if (priceInfo.getValidFrom().isBefore(createdTimestamp) && priceInfo.getValidTo().isAfter(createdTimestamp)) {
            priceInfo.setValidFrom(createdTimestamp);
        }
        return newPriceInfo;
    }


//    private List<PriceInfo> compareAndUpdateExistingPriceStartDate(final Instant existingCreatedTimeStamp, final List<PriceHierarchy> existingPriceHierarchy) {
//        List<PriceInfo> newPriceInfo = existingPriceHierarchy.get(0).getPriceInfoList();
//        PriceInfo priceInfo = newPriceInfo.get(0);
//        LocalDate createdTimestamp = convertInstantToLocalDate(existingCreatedTimeStamp);
//        if (priceInfo.getValidFrom().isBefore(createdTimestamp) && priceInfo.getValidTo().isAfter(createdTimestamp)) {
//            priceInfo.setValidFrom(createdTimestamp);
//        }
//        return newPriceInfo;
//    }


    private LocalDate convertInstantToLocalDate(Instant instant) {
        LocalDate localDate = LocalDateTime.ofInstant(instant, ZoneOffset.UTC).toLocalDate();
        return localDate;
    }

    private List<PriceInfo> splitAndMergeDates(final List<PriceInfo> existingPricePriceInfoList, final List<PriceInfo> newPriceInfoList) {
        List<PriceInfo> priceInfoList = new ArrayList<>();
       // priceInfoList.addAll(newPriceInfoList);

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

        //  List<PriceInfo> priceInfoWithDuplicatesRemovedList = removeNewPriceAndAddExistingPriceIfUpdatedDatesAreEqual(priceInfoList, newPriceInfo, priceInfoMap);

        List<PriceInfo> priceInfoWithPastDatesList  = processPastDates(priceInfoWithNewPricesList, addExistingPrice, newPriceInfo, pastDatesList);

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

//    private boolean checkIfNewAndExistingDatesAreSame(final PriceInfo newPriceInfo, final PriceInfo existingPriceInfo) {
//        return existingPriceInfo.getValidFrom().isEqual(newPriceInfo.getValidFrom()) && existingPriceInfo.getValidTo().isEqual(newPriceInfo.getValidTo());
//    }

//    private List<PriceInfo> removeNewPriceAndAddExistingPriceIfUpdatedDatesAreEqual(final List<PriceInfo> priceInfoList, final PriceInfo newPriceInfo, final Map<PriceInfo, PriceInfo> priceInfoMap) {
//        List<PriceInfo> priceInfoList1 = new ArrayList<>(priceInfoList);
//        for (PriceInfo priceInfo : priceInfoMap.keySet()) {
//            priceInfoList1.remove(priceInfo);
//            priceInfoList1.add(priceInfoMap.get(newPriceInfo));
//
//        }
//        return priceInfoList1;
//    }

    private List<PriceInfo> processPastDates(final List<PriceInfo> newPriceInfoList, boolean addExistingPrice, final PriceInfo newPriceInfo, final List<PriceInfo> pastDatesList) {
        boolean status = true;
        List<PriceInfo> priceInfoList = new ArrayList<>(newPriceInfoList);
        for (PriceInfo existingPriceInfo : pastDatesList) {

            if (checkIfFromDatesAreEqual(newPriceInfo, existingPriceInfo)) {
                if (compareLastUpdated(newPriceInfo, existingPriceInfo)) {
                    priceInfoList.remove(newPriceInfo);
                   // break;
              //      addExistingPrice = true;
                }
                if ( newPriceInfoList.size() == 1 ) {
                    continue;
                } else {
                    break;
                }
            }
            if (status) {
                if (checkNewPriceStartDateIsBetweenExistingPriceDate(newPriceInfo, existingPriceInfo)) {
                    existingPriceInfo.setValidTo(newPriceInfo.getValidFrom().minus(1, ChronoUnit.DAYS));
                    status = false;
                    addExistingPrice = true;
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
              //  updatedPriceInfo.remove(newPriceInfo);
                updatedPriceInfo.addAll(futureDatesList);
            } else {
                PriceInfo futurePriceInfo = futureDatesList.get(0);
                for (PriceInfo priceInfo : priceInfoList) {
                    if (checkNewPriceFromDateIsBeforeFutureDate(futurePriceInfo, priceInfo)) {
                        if (priceInfo.getValidTo().isEqual(futurePriceInfo.getValidTo())) {
                            priceInfo.setValidTo(futurePriceInfo.getValidFrom().minus(1, ChronoUnit.DAYS));
                        }
                        updatedPriceInfo.add(priceInfo);
                    }
                }
                updatedPriceInfo.addAll(futureDatesList);
            }
        } else {
            updatedPriceInfo.addAll(priceInfoList);
        }
        return  updatedPriceInfo;
    }

    private boolean checkNewPriceFromDateIsBeforeFutureDate(final PriceInfo futurePriceInfo, final PriceInfo priceInfo) {
        return priceInfo.getValidFrom().isBefore(convertInstantToLocalDate(futurePriceInfo.getLastUpdated())) && priceInfo.getValidFrom().isBefore(futurePriceInfo.getValidFrom());
    }

    private boolean compareLastUpdated(final PriceInfo priceInfo1, final PriceInfo priceInfo2) {
        return priceInfo1.getLastUpdated().isBefore(priceInfo2.getLastUpdated());
    }

    private Price createPrice(final Price newPrice, List<PriceInfo> updatedPriceInfo, final Instant createdTimeStamp) {
        Price price = new Price();
        price.setCreatedTimeStamp(createdTimeStamp);
        price.setProductId(newPrice.getProductId());
        price.setPriceHierarchies(createPriceHierarchy(updatedPriceInfo, newPrice.getPriceHierarchies().get(0)));
        return price;
    }

    private List<PriceHierarchy> createPriceHierarchy(List<PriceInfo> updatedPriceInfo, final PriceHierarchy newPriceHierarchy) {
        List<PriceHierarchy> priceHierarchies = new ArrayList<>();
        PriceHierarchy priceHierarchy = new PriceHierarchy();
        priceHierarchy.setNodeId(newPriceHierarchy.getNodeId());
        priceHierarchy.setLevel(newPriceHierarchy.getLevel());
        priceHierarchy.setPriceInfoList(updatedPriceInfo);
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

//    private boolean checkNewPriceStartDateIsBetweenExistingPriceDate2(PriceInfo newPriceInfo, PriceInfo existingPriceInfo) {
//        return ((newPriceInfo.getValidFrom().isAfter(existingPriceInfo.getValidFrom()) || newPriceInfo.getValidFrom().isEqual(existingPriceInfo.getValidFrom())) && newPriceInfo.getValidFrom().isBefore(existingPriceInfo.getValidTo()));
//    }

    private boolean checkNewPriceEndDateIsBetweenExistingPriceDate(PriceInfo newPriceInfo, PriceInfo existingPriceInfo) {
        return (newPriceInfo.getValidTo().isBefore(existingPriceInfo.getValidTo()) || newPriceInfo.getValidTo().isEqual(existingPriceInfo.getValidTo()));
    }
}
