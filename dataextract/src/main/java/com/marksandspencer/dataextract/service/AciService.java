package com.marksandspencer.dataextract.service;

import com.marksandspencer.dataextract.domain.aci.AciVariables;
import com.marksandspencer.dataextract.domain.aci.AzureParameters;
import com.microsoft.azure.AzureEnvironment;
import com.microsoft.azure.credentials.ApplicationTokenCredentials;
import com.microsoft.azure.management.Azure;
import com.microsoft.azure.management.containerinstance.ContainerGroup;
import com.microsoft.azure.management.containerinstance.ContainerGroupRestartPolicy;
import com.microsoft.azure.management.resources.fluentcore.arm.Region;
import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.springframework.scheduling.annotation.Async;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

// need to decomission this class after kube pod deployment works smoothly
public class AciService {

    private final Log logger = LogFactory.getLog(getClass());


    @Async
    public void startAciContainer(final AciVariables aciVariables, final AzureParameters azureParameters) {
        final Azure azure = getAzureInstance(azureParameters);
        logger.info("Starting aci container");
        final String currentTime = getCurrentTimestampAsString();
        final String transactionId = aciVariables.getEnvironmentVariables().get("transactionId");

        try {
            final ContainerGroup containerGroup = azure.containerGroups().define(azureParameters.getAciName() + currentTime + "-" + transactionId)
                    .withRegion(Region.EUROPE_NORTH)
                    .withNewResourceGroup(azureParameters.getResourceGroupName())
                    .withLinux()
                    .withPrivateImageRegistry(azureParameters.getImageRegistryUrl() , azureParameters.getImageRegistryUserId() , azureParameters.getImageRegistryPassword())
                    .withoutVolume()
                    .defineContainerInstance(azureParameters.getAciName() + currentTime + "-" + transactionId)
                    .withImage(azureParameters.getImageName())
                    .withExternalTcpPort(80).withEnvironmentVariables(aciVariables.getEnvironmentVariables())
                    .attach().withRestartPolicy(ContainerGroupRestartPolicy.NEVER)
             //       .withDnsPrefix(azureParameters.getAciName())
                    .create();
            logger.info("Container Group Id " + containerGroup.id());
        } catch (Exception exception) {
            logger.error("Exception while creating azure container instance " + exception.getMessage(), exception);
        }

    }

    private Azure getAzureInstance(final AzureParameters azureParameters) {
        final ApplicationTokenCredentials applicationTokenCredentials = new ApplicationTokenCredentials(azureParameters.getClientId(),
                azureParameters.getTenantId(), azureParameters.getSecret(), AzureEnvironment.AZURE);
        final Azure azure = Azure.authenticate(applicationTokenCredentials).withSubscription(azureParameters.getSubscriptionId());
        return azure;
    }

    private String getCurrentTimestampAsString() {
        final LocalDateTime localDateTime =  LocalDateTime.now();
        return localDateTime.format(DateTimeFormatter.ofPattern("yyyyMMdd-HHmmss"));
    }
}
