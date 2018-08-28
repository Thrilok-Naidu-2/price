package com.marksandspencer.dataextract;


import io.restassured.response.ValidatableResponse;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.boot.context.embedded.LocalServerPort;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.junit4.SpringRunner;

import java.io.IOException;
import java.io.UnsupportedEncodingException;

import static io.restassured.RestAssured.when;
import static org.springframework.boot.test.context.SpringBootTest.WebEnvironment.RANDOM_PORT;

@RunWith(SpringRunner.class)
@SpringBootTest(webEnvironment = RANDOM_PORT)
@TestPropertySource(properties =
        { "security.basic.enabled = false"})
@ActiveProfiles("integration")
public class ParallelPriceDataextractIntegrationTest extends AbstractParallelPriceDataextractIntegrationTest{




    private static final String DATA_EXTRACT_PATH = "/api/prices/v1/dataextract/retail?nodeId=1000";
    //private static final String DATA_EXTRACT_PATH = "/api/prices/v1/dataextract/wholesale?nodeId=1000";
    //private static final String DATA_EXTRACT_PATH = "/api/prices/v1/dataextract/minPrice?nodeId=1000";
    private static final int HTTP_CODE_OK = 200;

    private String baseUrl = "http://localhost:";

    @LocalServerPort
    private int port;


   @Override
    protected  String getPath() {
        return baseUrl + port + DATA_EXTRACT_PATH;
    }

    @Test
    public void shouldStartExtractionWhenFirstExtract() {
        givenFirstExtract();

        super.sendExtractRequestAndAssertStartedResponse();

       waitForCompletion();

    }

    @Test
    public void shouldStartExtractionWhenExtractExpired() {
        givenExtractExpired();

        sendExtractRequestAndAssertStartedResponse();

        waitForCompletion();
    }
    public void shouldProvideValidBlobUrlInCompletedMessage() throws UnsupportedEncodingException {
        givenFirstExtract();

        startExtraction();

        waitForCompletion();

        final ValidatableResponse completedMessage = sendExtractRequestAndAssertCompletedResponse();

        final String sasUri = getSasUri(completedMessage);

        final ValidatableResponse blobContent =
                when()
                        .get(sasUri)
                        .then()
                        .statusCode(HTTP_CODE_OK);
    }

    @Test
    public void shouldProvideValidZippedBlobUrlInCompletedMessage() throws IOException {
        givenFirstExtract();

        startExtraction();

        waitForCompletion();

        final ValidatableResponse completedMessage = sendExtractRequestAndAssertCompletedResponse();

        final String zippedSasUri = getZippedSasUri(completedMessage);

        final ValidatableResponse blobContentZipped =
                when()
                        .get(zippedSasUri)
                        .then()
                        .statusCode(HTTP_CODE_OK);
    }


}

