package com.marksandspencer.dataextract.service;

import com.microsoft.azure.AzureEnvironment;
import com.microsoft.azure.credentials.ApplicationTokenCredentials;
import com.microsoft.azure.management.Azure;
import com.microsoft.azure.management.containerinstance.ContainerGroup;
import com.microsoft.azure.management.resources.fluentcore.arm.Region;
import com.microsoft.azure.management.resources.fluentcore.utils.SdkContext;

public class AzureCli {

    public static void main(final String[] args) {

        String query = args[0];
        String collection = args[1];
        String dbUsername = args[2];
        String dbPassword = args[3];
        String host = args[4];
        String dbName = args[5];
        String defaultEndPoint = args[6];
        String accountName = args[7];
        String accountKey = args[8];
        String endPointSuffix = args[9];
        String blobName = args[10];
        String containerName = args[11];
        String storageAccessPolicyName = args[12];
        String accessExpiryInHours = args[13];

        String clientId = "accbef1b-6007-4ec7-aef8-4f40a8af4e27";
        String tenantId = "bd5c6713-7399-4b31-be79-78f2d078e543";
        String secret = "72fa117e-ed27-43c0-88b3-9f7d5f39f2d2";
        String subscriptionId = "4e558c47-f989-4af0-823d-3a11d67a06da";
        ApplicationTokenCredentials applicationTokenCredentials = new ApplicationTokenCredentials(clientId, tenantId, secret, AzureEnvironment.AZURE);
        Azure azure = Azure.authenticate(applicationTokenCredentials).withSubscription(subscriptionId);
        System.out.println("test");

        final String rgName = SdkContext.randomResourceName("rgACI", 15);
        final String aciName = SdkContext.randomResourceName("acisampletest", 20);
        final String shareName = SdkContext.randomResourceName("fileshare", 20);
        final String containerImageName = "shettysachin80/hellowordquery:1.0";
        final String volumeMountName = "aci-helloshare";

        try {

            ContainerGroup containerGroup = azure.containerGroups().define(aciName)
                    .withRegion(Region.EUROPE_NORTH)
                    .withNewResourceGroup(rgName)
                    .withLinux()
                    .withPublicImageRegistryOnly().withoutVolume()
                    .defineContainerInstance(aciName)
                    .withImage(containerImageName)
                    .withExternalTcpPort(80).withEnvironmentVariable("query", query)
                                                  .withEnvironmentVariable("collectionName", collection)
                                                  .withEnvironmentVariable("dbUserName", dbUsername)
                                                  .withEnvironmentVariable("dbPassword", dbPassword)
                                                  .withEnvironmentVariable("host", host)
                                                  .withEnvironmentVariable("dbName", dbName)
                                                  .withEnvironmentVariable("defaultEndPoint", defaultEndPoint)
                                                  .withEnvironmentVariable("accountName", accountName)
                                                  .withEnvironmentVariable("accountKey", accountKey)
                                                  .withEnvironmentVariable("endPointSuffix", endPointSuffix)
                                                  .withEnvironmentVariable("blobName", blobName)
                                                  .withEnvironmentVariable("containerName", containerName)
                                                  .withEnvironmentVariable("storageAccessPolicyName", storageAccessPolicyName)
                                                  .withEnvironmentVariable("accessExpiryInHours", accessExpiryInHours)
                    .attach()
                    .withDnsPrefix(aciName)
                    .create();
        } catch (Exception f) {
            System.out.println(f.getMessage());
            f.printStackTrace();
        } finally {
            try {
                System.out.println("finally try catch finish ..");
            } catch (NullPointerException npe) {
                System.out.println("Did not create any resources in Azure. No clean up is necessary");
            } catch (Exception g) {
                g.printStackTrace();
            }
        }

    }
}
