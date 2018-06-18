package com.marksandspencer.dataextract.service;

import com.microsoft.azure.AzureEnvironment;
import com.microsoft.azure.credentials.ApplicationTokenCredentials;
import com.microsoft.azure.management.Azure;
import com.microsoft.azure.management.containerinstance.ContainerGroup;
import com.microsoft.azure.management.resources.fluentcore.arm.Region;
import com.microsoft.azure.management.resources.fluentcore.utils.SdkContext;

public class AzureCli {

    public static void main(String args[]){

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
        ApplicationTokenCredentials applicationTokenCredentials = new ApplicationTokenCredentials(clientId,tenantId,secret, AzureEnvironment.AZURE);
        Azure azure = Azure.authenticate(applicationTokenCredentials).withSubscription(subscriptionId);
        System.out.println("test");

//        String query = "{'$unwind':'$priceHierarchies'},{'$match':{'priceHierarchies.nodeId':'11'}}";


        final String rgName = SdkContext.randomResourceName("rgACI", 15);
        final String aciName = SdkContext.randomResourceName("acisampletest", 20);
        final String shareName = SdkContext.randomResourceName("fileshare", 20);
        final String containerImageName = "shettysachin80/hellowordquery:1.0";
        final String volumeMountName = "aci-helloshare";

        try {
/*			ContainerGroup containerGroup = azure.containerGroups().define(aciName)
					.withRegion(Region.EUROPE_NORTH)
					.withNewResourceGroup(rgName)
					.withLinux()
					.withPublicImageRegistryOnly()
					.withNewAzureFileShareVolume(volumeMountName, shareName)
					.defineContainerInstance(aciName)
					.withImage(containerImageName)
					.withExternalTcpPort(80)
					.withVolumeMountSetting(volumeMountName, "/aci/logs/")
					.attach()
					.withDnsPrefix(aciName)
					.create();*/


            ContainerGroup containerGroup = azure.containerGroups().define(aciName)
                    .withRegion(Region.EUROPE_NORTH)
                    .withNewResourceGroup(rgName)
                    .withLinux()
                    .withPublicImageRegistryOnly().withoutVolume()
                    .defineContainerInstance(aciName)
                    .withImage(containerImageName)
                    .withExternalTcpPort(80).withEnvironmentVariable("query",query)
                                                 .withEnvironmentVariable("collectionName", collection)
                                                 .withEnvironmentVariable("dbName", dbUsername)
                                                 .withEnvironmentVariable("dbPassword", dbPassword)
                    .attach()
                    .withDnsPrefix(aciName)
                    .create();

/**

            System.out.println("Warming up " + containerGroup.ipAddress());
            SdkContext.sleep(10000);
            System.out.println("CURLing " + containerGroup.ipAddress());

            System.out.println("CURLing " + containerGroup.id());


            String logContent = containerGroup.getLogContent(aciName);
            System.out.format("Logs for container instance: %s\n%s", aciName, logContent);

            String storageAccountName = containerGroup.volumes().get(volumeMountName).azureFile().storageAccountName();
            StorageAccount storageAccount = azure.storageAccounts().getByResourceGroup(rgName, storageAccountName);
            CloudFileShare cloudFileShare = CloudStorageAccount.parse(String.format("DefaultEndpointsProtocol=https;AccountName=%s;AccountKey=%s;EndpointSuffix=core.windows.net",
                    storageAccountName,
                    storageAccount.getKeys().get(0).value()))
                    .createCloudFileClient()
                    .getShareReference(shareName);
            Iterable<ListFileItem> shareContent = cloudFileShare.getRootDirectoryReference().listFilesAndDirectories();
            System.out.println("CURLing123455 " + containerGroup.id());

            for (ListFileItem item : shareContent) {
                System.out.format("Found shared file %s:\n", item.getUri().toString());
            }




            azure.containerGroups().deleteById(containerGroup.id()); **/

        }
        catch (Exception f) {
            System.out.println(f.getMessage());
            f.printStackTrace();
        } finally {
            try {
                System.out.println("finally try catch finish ..");
           //     azure.resourceGroups().beginDeleteByName(rgName);
            } catch (NullPointerException npe) {
                System.out.println("Did not create any resources in Azure. No clean up is necessary");
            } catch (Exception g) {
                g.printStackTrace();
            }
        }

    }
}
