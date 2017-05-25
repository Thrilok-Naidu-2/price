package com.marksandspencer.helper;

import com.marksandspencer.helper.date.LocalDateConverter;
import com.marksandspencer.helper.date.LocalDateTimeConverter;
import com.thoughtworks.xstream.XStream;
import com.thoughtworks.xstream.io.xml.StaxDriver;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.IOException;
import java.net.URL;

public class FileUtils {

    public static File getFile(final String fileName) {
        final URL resource = FileUtils.class.getClassLoader().getResource(fileName);
        if (resource == null) {
            throw new RuntimeException("File \"" + fileName + "\" not found");
        }
        return new File(resource.getFile());
    }

    public static String readFile(final String fileName) {
        final StringBuilder builder = new StringBuilder();
        try (BufferedReader br = new BufferedReader((new FileReader(getFile(fileName))))) {
            String currentLine;
            while ((currentLine = br.readLine()) != null) {
                builder.append(currentLine);
            }
            return builder.toString();
        } catch (FileNotFoundException e) {
            throw new RuntimeException(e);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }



    public static Object convertXmlStringToObject(final String xml, final Class className, final boolean isClassAliasNeeded , final String classAliasName) {
        final XStream xStream = new XStream(new StaxDriver());
        xStream.processAnnotations(className);
        xStream.ignoreUnknownElements();
        if (isClassAliasNeeded) {
            xStream.alias(classAliasName, className);
        }
        final LocalDateConverter dateConverter = new LocalDateConverter();
        xStream.registerConverter(dateConverter);
        final LocalDateTimeConverter dateTimeConverter = new LocalDateTimeConverter();
        xStream.registerConverter(dateTimeConverter);
        return xStream.fromXML(xml);
    }

    //Overloaded method
    public static Object convertXmlStringToObject(final String xml, final Class className) {
        return convertXmlStringToObject(xml, className , false , null);
    }

    public static Object convertXmlFileToObject(final String fileName, final Class className) {
        return convertXmlFileToObject(fileName, className , false , null);
    }

    //Overloaded method
    public static Object convertXmlFileToObject(final String fileName, final Class className, final boolean isClassAliasNeeded , final String classAliasName) {
        final String xml = readFile(fileName);
        return convertXmlStringToObject(xml, className, isClassAliasNeeded, classAliasName);

    }
}