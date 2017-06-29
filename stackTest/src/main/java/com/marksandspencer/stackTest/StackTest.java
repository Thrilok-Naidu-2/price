package com.marksandspencer.stackTest;

import io.restassured.RestAssured;
import io.restassured.config.RestAssuredConfig;
import io.restassured.config.SSLConfig;
import junit.framework.TestCase;
import org.joda.time.DateTime;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.jms.core.JmsTemplate;
import org.springframework.jms.core.MessageCreator;
import org.springframework.test.context.junit4.SpringRunner;
import org.w3c.dom.Document;
import org.w3c.dom.NodeList;
import org.xml.sax.SAXException;

import javax.jms.JMSException;
import javax.jms.Message;
import javax.jms.Session;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;
import javax.xml.transform.TransformerException;
import javax.xml.transform.TransformerFactory;
import javax.xml.transform.dom.DOMSource;
import javax.xml.transform.stream.StreamResult;
import java.io.IOException;
import java.io.StringWriter;
import java.net.URL;

import static io.restassured.RestAssured.basic;
import static io.restassured.RestAssured.given;
import static org.hamcrest.core.IsEqual.equalTo;

@RunWith(SpringRunner.class)
@SpringBootTest(classes = { ApplicationConfig.class, SecurityConfig.class })
public class StackTest {

    @Autowired
    private SecurityConfig securityConfig;

    @Autowired
    private ApplicationConfig applicationConfig;

    private final RestAssuredConfig relaxedValidationConfig = RestAssured.config().sslConfig(new SSLConfig().relaxedHTTPSValidation());

    @Autowired
    private JmsTemplate jmsTemplate;

    private String baseApiPath;

    private URL sampleResourceUri;

    private String sampleProdId;

    private String dynamicAttributeValue;

    /**
     * Pre-test method to prepare the database for the tests.
     */
    @Before
    public void setup() {
        baseApiPath = applicationConfig.getEndpoint() + "/api/prices/v1/";
        final SecurityConfig.User user = securityConfig.getUser();
        RestAssured.authentication = basic(user.getName(), user.getPassword());
        sampleResourceUri = StackTest.class.getClassLoader().getResource("sample-price.xml");
        dynamicAttributeValue = DateTime.now().toString();
    }

    @Test
    public void testPushMessageGetProduct() throws JMSException {
        final String editedMessage = getModifiedXmlFile();
        // push MQ message
        simpleSend(editedMessage);
        // ensure message has fed through by waiting
        // test
        timeWait();
        // call API
        given().config(relaxedValidationConfig).accept(MediaType.APPLICATION_JSON_VALUE).get(baseApiPath  + sampleProdId)
                // product should exist
                .then().statusCode(HttpStatus.OK.value())
                .and().body("productId", equalTo(sampleProdId))
                // product should have correct description
                .and().body("productDescription", equalTo(dynamicAttributeValue));
    }

    private void simpleSend(final String editedMessage) {
        System.out.println("Sending message");
        jmsTemplate.send(new MessageCreator() {
            public Message createMessage(final Session session) throws JMSException {
                return session.createTextMessage(editedMessage);
            }
        });
    }

    private String getModifiedXmlFile() {
        try {
            final DocumentBuilderFactory dbf = DocumentBuilderFactory.newInstance();
            final DocumentBuilder db = dbf.newDocumentBuilder();
            final Document doc = db.parse(sampleResourceUri.getPath());
            sampleProdId = doc.getElementsByTagName("ArticleNo").item(0).getTextContent();
            final NodeList list = doc.getElementsByTagName("ArticleDesc");
            for (int i = 0; i < list.getLength(); i++) {
                list.item(i).setTextContent(dynamicAttributeValue);
            }
            final StringWriter writer = new StringWriter();
            TransformerFactory.newInstance().newTransformer().transform(new DOMSource(doc), new StreamResult(writer));
            return writer.getBuffer().toString();
        } catch (SAXException | IOException | ParserConfigurationException | TransformerException e) {
            e.printStackTrace();
            TestCase.fail();
        }
        return "";
    }

    private void timeWait() {
        try {
            System.out.println("Sleeping");
            Thread.sleep(800);
            System.out.println("Awake");
        } catch (InterruptedException e) {
            e.printStackTrace();
            TestCase.fail();
        }
    }


}
