package com.marksandspencer.dataextract.helper;

import com.marksandspencer.dataextract.configuration.BlobAccountConfig;
import com.marksandspencer.dataextract.configuration.DatabaseConfig;
import com.marksandspencer.dataextract.configuration.EventHubConfig;
import com.marksandspencer.dataextract.domain.PriceConstants;
import com.marksandspencer.dataextract.domain.PriceEnums;
import com.marksandspencer.dataextract.domain.PriceRequest;
import com.marksandspencer.dataextract.domain.aci.AciVariables;
import com.marksandspencer.dataextract.domain.status.DataExtractStatus;
import com.marksandspencer.dataextract.service.AciHelperImpl;
import com.marksandspencer.dataextract.service.DataExtractStatusHelper;
import org.hamcrest.collection.IsMapContaining;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.runners.MockitoJUnitRunner;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.HashMap;
import java.util.Map;


import static org.hamcrest.MatcherAssert.assertThat;
import static org.mockito.Matchers.any;
import static org.mockito.Mockito.when;


@RunWith(MockitoJUnitRunner.class)
public class AciHelperTest {

    @Mock
    private DataExtractStatusHelper dataExtractStatusHelper;

    @Mock
    private BlobAccountConfig blobAccountConfig;

    @Mock
    private DatabaseConfig databaseConfig;

    @Mock
    private EventHubConfig eventHubConfig;

    @Mock
    private ParallelDataExtractUtils parallelDataExtractUtils;

    @InjectMocks
    private AciHelperImpl aciHelper;

    PriceRequest priceRequest;

    private final String collectionName = "Price";

    private final Map<PriceEnums.Group, String> collections = new HashMap<>();

    private final String dbUsername = "username";

    private final String dbPassword = "password";

    private final String dbName = "dbname";

    private final String host = "hostname";

    private final String clusterUrl = "dev-azure-cls";

    private final String defaultEndPoint = "https";

    private final String accountName = "devdataextract";

    private final String accountKey = "accountKey";

    private final String endPointSuffix = "endpoint";

    private final String containerName = "priceextracts";

    private final String storageAccessPolicyName = "devpolicy";

    private final String blobName = "price.json";

    private final String zippedBlobName = "price.json.gz";

    private final String eventHubName = "es-eventhub";

    private final String namespaceName = "es-eventhub";

    private final String sasKeyName = "sasKeyName";

    private final String sasKey = "ABx12Ne";

    private final String eventConsumerGroupName = "consumer-group-es";

    private final String storageAccountName = "es";

    private Map<String, String> aciEnvironmentVariable;

    private DataExtractStatus dataExtractStatus;

    private final String transactionId = "1a32f58930o";

    @Before
    public void setUp() {
        priceRequest = new PriceRequest();
        aciEnvironmentVariable = new HashMap<String , String>();
        dataExtractStatus = new DataExtractStatus("parallelPriceList" , null , null  , null, null, transactionId);
        setUpCollections();
    }

    private void setUpCollections() {
        collections.put(PriceEnums.Group.RETAIL, collectionName);
    }

    @Test
    public void testPopulatingAciVariables() {
        givenPriceRequest(priceRequest);

        givenEnvironmentVariables();

        whenPopulateAciVariables(priceRequest);

        thenAssertIfVariablesAreCorrectlyPopulated(aciEnvironmentVariable);
    }



    private PriceRequest givenPriceRequest(PriceRequest priceRequest) {
        priceRequest.setQueryType(PriceConstants.NODEID);
        priceRequest.setUrl("url");
        priceRequest.setNodeId("1000");
        priceRequest.setGroup(PriceEnums.Group.RETAIL);
        return priceRequest;

    }

    private void givenEnvironmentVariables() {
        AciVariables aciVariables = new AciVariables();
        aciVariables.setEnvironmentVariables(prePopulationEnv());
        ReflectionTestUtils.setField(aciHelper , "aciVariables" , aciVariables );
        ReflectionTestUtils.setField(aciHelper , "collections" , collections );
    }

    private void whenPopulateAciVariables(PriceRequest priceRequest) {
        dataExtractStatus.setBlobName(blobName);
        dataExtractStatus.setZippedBlobName(zippedBlobName);
        when(dataExtractStatusHelper.getDataExtractStatusByRequestUrl(any())).thenReturn(dataExtractStatus);
        when(blobAccountConfig.getAccountName()).thenReturn(accountName);
        when(blobAccountConfig.getAccountKey()).thenReturn(accountKey);
        when(blobAccountConfig.getAccessExpiryInHours()).thenReturn("4");
        when(blobAccountConfig.getContainerName()).thenReturn(containerName);
        when(blobAccountConfig.getDefaultEndPoint()).thenReturn(defaultEndPoint);
        when(blobAccountConfig.getStorageAccessPolicyName()).thenReturn(storageAccessPolicyName);
        when(blobAccountConfig.getEndPointSuffix()).thenReturn(endPointSuffix);

        when(parallelDataExtractUtils.getSharedAccessUrl(blobName)).thenReturn("https://" + blobName);
        when(parallelDataExtractUtils.getSharedAccessUrl(zippedBlobName)).thenReturn("https://" + blobName);

        when(eventHubConfig.getEventHubName()).thenReturn(eventHubName);
        when(eventHubConfig.getNameSpaceName()).thenReturn(namespaceName);
        when(eventHubConfig.getSasKey()).thenReturn(sasKey);
        when(eventHubConfig.getSasKeyName()).thenReturn(sasKeyName);
        when(eventHubConfig.getStorageAccountName()).thenReturn(storageAccountName);
        when(eventHubConfig.getCompletionEventConsumerGroup()).thenReturn(eventConsumerGroupName);

        when(databaseConfig.getDbUsername()).thenReturn(dbUsername);
        when(databaseConfig.getDbName()).thenReturn(dbName);
        when(databaseConfig.getClusterUrl()).thenReturn(clusterUrl);
        when(databaseConfig.getDbPassword()).thenReturn(dbPassword);
        when(databaseConfig.getHost()).thenReturn(host);

        aciEnvironmentVariable = aciHelper.populateAciEnvironmentVariables(priceRequest , "1001");
    }



    private void thenAssertIfVariablesAreCorrectlyPopulated(Map<String , String> map) {
        assertThat(map, IsMapContaining.hasEntry("username", dbUsername));
        assertThat(map, IsMapContaining.hasEntry("password", dbPassword));
        assertThat(map, IsMapContaining.hasEntry("database", dbName));
        assertThat(map, IsMapContaining.hasEntry("host", clusterUrl));
        assertThat(map, IsMapContaining.hasEntry("collection", collectionName));
        assertThat(map, IsMapContaining.hasEntry("accountName", accountName));
        assertThat(map, IsMapContaining.hasEntry("accountKey", accountKey));
        assertThat(map, IsMapContaining.hasEntry("endPointSuffix", endPointSuffix));
        assertThat(map, IsMapContaining.hasEntry("blobName", dataExtractStatus.getBlobName()));
        assertThat(map, IsMapContaining.hasEntry("containerName", containerName));
    }

    private Map<String, String> prePopulationEnv() {
        final Map<String, String> aciEnvironmentVariable = new HashMap<>();
        aciEnvironmentVariable.put("username", dbUsername);
        aciEnvironmentVariable.put("password", dbPassword);
        aciEnvironmentVariable.put("database", dbName);
        aciEnvironmentVariable.put("host", clusterUrl);

        aciEnvironmentVariable.put("accountName", accountName);
        aciEnvironmentVariable.put("accountKey", accountKey);

        aciEnvironmentVariable.put("containerName", containerName);
        aciEnvironmentVariable.put("storageAccessPolicyName", storageAccessPolicyName);

        aciEnvironmentVariable.put("defaultEndPoint", defaultEndPoint);
        aciEnvironmentVariable.put("endPointSuffix", endPointSuffix);

        aciEnvironmentVariable.put("eventHubSasKeyName", sasKeyName);
        aciEnvironmentVariable.put("eventHubSasKey", sasKeyName);
        aciEnvironmentVariable.put("eventHubName", eventHubName);
        aciEnvironmentVariable.put("eventHubNameSpaceName", namespaceName);
        aciEnvironmentVariable.put("eventHubCompletionConsumerGroup", eventConsumerGroupName);

        return aciEnvironmentVariable;
    }

}

