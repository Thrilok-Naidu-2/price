package com.marksandspencer.dataextract.helper;

import com.fasterxml.jackson.databind.JsonNode;
import org.w3c.dom.Document;
import org.xml.sax.SAXException;

import java.io.IOException;
import java.io.StringWriter;
import java.net.URL;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;
import javax.xml.transform.TransformerException;
import javax.xml.transform.TransformerFactory;
import javax.xml.transform.dom.DOMSource;
import javax.xml.transform.stream.StreamResult;

import static com.marksandspencer.dataextract.helper.JsonUtil.getJsonTreeFromUri;

public class FileUtils {

    private FileUtils() {
    }

    public static URL getUrl(final String fileName) {
        return FileUtils.class.getClassLoader().getResource(fileName);
    }

    public static Document getDocumentFromFile(final String fileName) throws ParserConfigurationException, SAXException, IOException {
        final URL url = FileUtils.getUrl(fileName);
        return FileUtils.getDocument(url);
    }

    public static JsonNode getJsonFromFile(final String fileName) {
        final URL url = FileUtils.getUrl(fileName);
        return getJsonTreeFromUri(url);
    }

    public static Document getDocument(final URL url) throws ParserConfigurationException, SAXException, IOException {
        final DocumentBuilderFactory dbf = DocumentBuilderFactory.newInstance();
        final DocumentBuilder db = dbf.newDocumentBuilder();
        return db.parse(url.getPath());
    }

    public static String serialize(final Document document) throws TransformerException {
        final StringWriter writer = new StringWriter();
        TransformerFactory.newInstance().newTransformer().transform(new DOMSource(document), new StreamResult(writer));
        return writer.getBuffer().toString();
    }

}
