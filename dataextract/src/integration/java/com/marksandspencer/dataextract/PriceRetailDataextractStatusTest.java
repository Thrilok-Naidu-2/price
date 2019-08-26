package com.marksandspencer.dataextract;


import ch.qos.logback.classic.Level;
import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.core.Appender;
import com.marksandspencer.dataextract.repository.RetailPriceRepository;
import io.restassured.response.ValidatableResponse;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.Mock;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.web.server.LocalServerPort;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.junit4.SpringRunner;

import java.util.concurrent.TimeUnit;

import static io.restassured.RestAssured.when;
import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.verify;
import static org.springframework.boot.test.context.SpringBootTest.WebEnvironment.RANDOM_PORT;

@RunWith(SpringRunner.class)
@SpringBootTest(webEnvironment = RANDOM_PORT)
@TestPropertySource(properties =
        {"security.basic.enabled = false"})
@ActiveProfiles("test")
public class PriceRetailDataextractStatusTest {

    private String baseUrl = "http://localhost:";

    private static final int HTTP_CODE_ACCEPTED = 202;

    private static final String DATA_EXTRACT_PATH = "/api/prices/v1/dataextract/priceListByStartDate/ORGANISATION?nodeId=1000&startDate=2018-08-31&endDate=2018-09-04";

    private String extractName;

    private String retailRequestUrl;

    @Mock
    Appender<ILoggingEvent> appender;

    @Captor
    ArgumentCaptor<ILoggingEvent> captor;

    @LocalServerPort
    private int port;

    @Autowired
    private RetailPriceRepository retailPriceRepository;

    @Autowired
    private ParallelPriceIntegrationTestHelper parallelPriceIntegrationTestHelper;

    protected String getPath() {
        return baseUrl + port + DATA_EXTRACT_PATH;
    }

    @Before
    public void setupTests() {
        extractName = parallelPriceIntegrationTestHelper.getExtractName();
        retailRequestUrl = getPath();
        parallelPriceIntegrationTestHelper.setAuthentication();
        ch.qos.logback.classic.Logger logger = (ch.qos.logback.classic.Logger) LoggerFactory.getLogger(Logger.ROOT_LOGGER_NAME);
        logger.addAppender(appender);
    }

    public void clearUpTestFixure() {
        parallelPriceIntegrationTestHelper.ensureStatusEmpty(extractName);
    }


    @Test
    public void shouldAlertWhenPodFails() {

        final ValidatableResponse body =
                when()
                        .get(retailRequestUrl)
                        .then()
                        .statusCode(HTTP_CODE_ACCEPTED);

        try {
            TimeUnit.SECONDS.sleep(130);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }

        verify(appender, atLeastOnce()).doAppend(captor.capture());
        final String expectedWarning = "DataExtract pod is not responding Extract Url: " + DATA_EXTRACT_PATH;

        captor.getAllValues().stream()
                .filter(event -> Level.ERROR.equals(event.getLevel()))
                .map(ILoggingEvent::getFormattedMessage)
                .forEach(msg -> System.out.println(msg));

        System.out.println("expectedStringWarning : " + expectedWarning);

        Assert.assertTrue(
                captor.getAllValues().stream()
                        .filter(event -> Level.ERROR.equals(event.getLevel()))
                        .map(ILoggingEvent::getFormattedMessage)
                        .anyMatch(expectedWarning::equals)
        );

    }
}