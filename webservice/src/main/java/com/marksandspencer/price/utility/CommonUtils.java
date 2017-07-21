package com.marksandspencer.price.utility;

import java.util.stream.Stream;

public class CommonUtils {

    public static boolean hasEmptyString(final String... strings) {
        return Stream.of(strings).anyMatch(string -> isEmptyString(string));
    }

    public static boolean isEmptyString(final String string) {
        return string == null || string.isEmpty();
    }

}
