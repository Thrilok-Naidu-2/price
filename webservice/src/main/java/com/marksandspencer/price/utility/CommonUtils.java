package com.marksandspencer.price.utility;

import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class CommonUtils {

    private CommonUtils() {}

    public static boolean hasEmptyString(final String... strings) {
        return Stream.of(strings).anyMatch(string -> isEmptyString(string));
    }

    public static boolean isSapSiteCode(final String nodeId) {
        return null != nodeId ? nodeId.length() <= 4 : false;
    }

    public static boolean isPriceList(final String nodeId) {
        return null != nodeId ? nodeId.length() == 2 : false;
    }

    public static boolean isOrganisation(final String nodeId) {
        return null != nodeId ? nodeId.length() == 4 : false;
    }

    public static boolean isEmptyString(final String string) {
        return string == null || string.isEmpty();
    }

    public static boolean hasEmptyObjects(final Object... objects) {
        return Stream.of(objects).anyMatch(CommonUtils::isEmptyObject);
    }

    public static boolean isEmptyObject(final Object object) {
        return object == null;
    }

    public static boolean areListsWithEqualSize(final List<?> list1, final List<?> list2) {
        return list1.size() == list2.size();
    }

    public static <T> List<T> filterElementsFromList(final List<T> list, final List<T> filter) {
        return list.stream().filter(element -> !filter.contains(element)).collect(Collectors.toList());
    }

}
