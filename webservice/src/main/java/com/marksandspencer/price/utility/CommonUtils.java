package com.marksandspencer.price.utility;

import java.util.stream.Stream;

public class CommonUtils {

    public static boolean hasEmptyString(final String... strings) {
        return Stream.of(strings).anyMatch(string -> isEmptyString(string));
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

}
