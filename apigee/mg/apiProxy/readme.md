#### About

<p align="right">
  <img src="https://cdn.worldvectorlogo.com/logos/apigee-edge.svg" width="50" alt="apigee" align="left"/>
</p>

Apigee Microgateway needs an api proxy defined in edge which it uses to route the requests to the corresponding k8s service.
The proxy can be defined in openspec format and the fields of interest are

1. host -> it should point to the k8s service of the application
2. basePath -> the base path of the APIs targetted by the proxy. 

#### How to run it
We've used a node utility called [openapi2apigee](https://www.npmjs.com/package/openapi2apigee) to get the proxy deployed.
```
openapi2apigee  generateApi  <proxy_name> -s <path_to_openApiSpec> -d apigee -b "https://api.enterprise.apigee.com" -o <apigee_ord> -e <env> -u <user_name> -p "<pass>" -v secure -D
```
Example:
```
openapi2apigee  generateApi  edgemicro_es_price_webservice_v1 -s edgemicro_es_price_webservice_v1.json -d apigee -b "https://api.enterprise.apigee.com" -o mnsdigital -e dev -u Y****667@marks-and-spencer.com -p "****" -v secure -D
```
The Y-Account to create the API Proxy in Apigee edge can be found in [the V2 vault](https://hcvault-etseun.shsrv.platform.mnscorp.net/ui/vault/secrets/projects/show/IT%20APP%20AZ%20ESI%20NonProd%20Tools%20Admin/access/user/Y3344667-yaccount).
