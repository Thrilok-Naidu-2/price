package com.marksandspencer.dataextract;


import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.boot.context.embedded.LocalServerPort;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.junit4.SpringRunner;
import static org.springframework.boot.test.context.SpringBootTest.WebEnvironment.RANDOM_PORT;

@RunWith(SpringRunner.class)
@SpringBootTest(webEnvironment = RANDOM_PORT)
@TestPropertySource(properties =
        { "security.basic.enabled = false"})
@ActiveProfiles("integration")
public class ParallelPriceDataextractIntegrationTest{//} extends AbstractParallelPriceDataextractIntegrationTest{



    private static final String DATA_EXTRACT_PATH = "/api/prices/v1/dataextract/retail?nodeId=1000";
    //private static final String DATA_EXTRACT_PATH = "/api/prices/v1/dataextract/wholesale?nodeId=1000";
    //private static final String DATA_EXTRACT_PATH = "/api/prices/v1/dataextract/minPrice?nodeId=1000";


    private String baseUrl = "http://localhost:";

    @LocalServerPort
    private int port;


  /*  @Override
    protected  String getPath() {
        return baseUrl + port + DATA_EXTRACT_PATH;
    }*/

    @Test
    public void shouldStartExtractionWhenFirstExtract() {


    }

}

