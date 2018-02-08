package com.marksandspencer.extractor.utils;

import org.javers.core.Javers;
import org.javers.core.JaversBuilder;
import org.javers.core.diff.Diff;

public class ObjectUtils {
    private static final Javers javers = JaversBuilder.javers().build();

    public static Diff getDiffOfObjects(Object obj1, Object obj2) {
        return javers.compare(obj1, obj2);
    }

}
