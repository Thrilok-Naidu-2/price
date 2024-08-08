package com.marksandspencer.extractor.util;

import com.marksandspencer.extractor.domain.kafka.I0882Message;
import com.marksandspencer.helper.price.ParserUtils;
import com.marksandspencer.utils.files.FileUtils;
import com.marksandspencer.utils.xstream.XStreamFactory;
import com.thoughtworks.xstream.XStream;
import com.thoughtworks.xstream.security.NoTypePermission;

import java.util.Objects;

public class I0882MessageCreator {


    public static final String FILE_NAME_PRICE = "sample-I0020.xml";

    public static final String FILE_NAME_PRICE_MD_INTERFACE_MISSING = "sample-I0020-mdinterface-missing.xml";

    private static final String FILE_NAME_PRICE_MDHEADER_MISSING = "sample-I0020-mdheader-missing.xml";

    private static final String FILE_NAME_PRICE_INVALID_DATE_RANGE = "sample-I0020-invalid-daterange.xml";

    private static final String FILE_NAME_PRICE_DATE_RANGE_EXCEEDS_MAXIMUM = "sample-I0020-daterange-exceeds-maximum.xml";

    public static XStream xStream = XStreamFactory.buildXStream(I0882Message.class);

    static {
        //Setting the permission type for xstream security library
        xStream.addPermission(NoTypePermission.NONE); //forbid everything
        xStream.allowTypes(new Class[] {I0882Message.class});
    }

    public static I0882Message createBareMinimumI0882MessageForI0020() {
        String xml = FileUtils.readFile(FILE_NAME_PRICE);
        return (I0882Message) xStream.fromXML(xml);
    }



    public static I0882Message createI0882MessageWithoutMdInterface() {
        String xml = FileUtils.readFile(FILE_NAME_PRICE_MD_INTERFACE_MISSING);
        return (I0882Message) xStream.fromXML(xml);
    }

    public static I0882Message createI0882MessageWithoutMdHeader() {
        String xml = FileUtils.readFile(FILE_NAME_PRICE_MDHEADER_MISSING);
        return (I0882Message) xStream.fromXML(xml);
    }


    public static I0882Message createI0882MessageWithInvalidDateRange() {
        String xml = FileUtils.readFile(FILE_NAME_PRICE_INVALID_DATE_RANGE);
        return (I0882Message) xStream.fromXML(xml);
    }


    public static I0882Message createI0882MessageWithDateRangeExceedsMaximum() {
        String xml = FileUtils.readFile(FILE_NAME_PRICE_DATE_RANGE_EXCEEDS_MAXIMUM);
        return (I0882Message) xStream.fromXML(xml);
    }

    public static I0882Message.MdInterface getMdInterface(final I0882Message productMessage, final int index) {
        return Objects.requireNonNull(ParserUtils.getMdHeaderFromI0882Message(productMessage)).getMdInterfaces().get(index);
    }
}
