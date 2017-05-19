# K8s Container Service

This template creates an [Azure Container Service](https://azure.microsoft.com/en-us/services/container-service/) cluster with a Kubernetes orchestrator.

>You will need to update the details of the service principal and the service principal password in the parameters file, before you execute it - or provide it in the console.

### To create a service principal

use the script

[serviceprincipal](../ServicePrincipal.sh)

- sample usage
```bash
./ServicePrincipal.sh -u azureUser -p azurePassword -i "<subscriptionId>" -n "<callback url of app - can be anthing like http://test-app" -r "Contributor" -t "<tenantID"

```


<a href="https://portal.azure.com/#create/Microsoft.Template/uri/https%3A%2F%2Fraw.githubusercontent.com%2FDigitalInnovation%2Fregistry-service%2Fgradle-dockerize%2Finfra%2Fazure%2Fk8s%2Fazuredeploy.json%3Ftoken%3DAI44miZ83Ynzm40ojQiSvVVS4T5_lDm8ks5YruMHwA%253D%253D" target="_blank"><img src="http://azuredeploy.net/deploybutton.png"/></a>

Click the "Deploy to Azure" button and then follow the relevant walkthrough linked below, alternatively you can use the below example to deploy if you have azure CLI installed


### How to run the deploycluster.sh

- example
<br>

```bash
deploycluster.sh -u steven.gonsalvez@mnscorp.net -p <azure_password> -i <subscriptionID> -g mf_srv_cls_rg -n mf_srv_cls_01 -l centralus

```


### Connecting to a K8s cluster in azure 

[connect to k8s cluster in azure ](https://docs.microsoft.com/en-gb/azure/container-service/container-service-connect)


#### to get the name of the cluster

```bash

rgName="mf_srv_cls_rg"; clsName=`az acs list | python -c "import sys, json; print json.load(sys.stdin)[0]['name']"`; az acs kubernetes get-credentials --resource-group=$rgName --name=$clsName

az acs kubernetes get-credentials --resource-group="mf_srv_cls_rg" --name="containerservice-mf_srv_cls_rg"


```
