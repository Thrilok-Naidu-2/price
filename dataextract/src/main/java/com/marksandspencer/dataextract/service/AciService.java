package com.marksandspencer.dataextract.service;

import com.marksandspencer.dataextract.domain.aci.AciVariables;
import com.marksandspencer.dataextract.domain.aci.AzureParameters;
import com.microsoft.azure.AzureEnvironment;
import com.microsoft.azure.credentials.ApplicationTokenCredentials;
import com.microsoft.azure.management.Azure;
import com.microsoft.azure.management.containerinstance.ContainerGroup;
import com.microsoft.azure.management.resources.fluentcore.arm.Region;
import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.springframework.scheduling.annotation.Async;

public class AciService {

    private final Log logger = LogFactory.getLog(getClass());


    @Async
    public void startAciContainer(final AciVariables aciVariables, final AzureParameters azureParameters) {
        final Azure azure = getAzureInstance(azureParameters);

        System.out.println("---------------------");
        System.out.println(azureParameters.toString());
        System.out.println("---------------------");

        try {
            final ContainerGroup containerGroup = azure.containerGroups().define(azureParameters.getAciName())
                    .withRegion(Region.EUROPE_NORTH)
                    .withNewResourceGroup(azureParameters.getResourceGroupName())
                    .withLinux()
                    .withPrivateImageRegistry(azureParameters.getImageRegistryUrl() , azureParameters.getImageRegistryUserId() , azureParameters.getImageRegistryPassword()).withoutVolume()
                    .defineContainerInstance(azureParameters.getAciName())
                    .withImage(azureParameters.getImageName())
                    .withExternalTcpPort(80).withEnvironmentVariables(aciVariables.getEnvironmentVariables())
                    .attach()
                    .withDnsPrefix(azureParameters.getAciName())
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
}
