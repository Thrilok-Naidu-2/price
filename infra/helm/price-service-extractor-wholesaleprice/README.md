## Deploying using Helm

To deploy the app using Helm, simply run the following:


```
git clone https://github.com/DigitalInnovation/price-service.git
cd price-service

###### set the Kube config file and namespace

>For Test

`export KUBECONFIG=./infra/k8s/test-kubeconfig.yaml;kubectl config set-context test --namespace=mf-services-test`

>For Dev

`export KUBECONFIG=./infra/k8s/dev-kubeconfig.yaml;kubectl config set-context dev --namespace=centralservices`



###### To run a deployment to a specific environment

`helm upgrade price-service-extractor-wholesaleprice --install ./infra/helm/price-service-extractor-wholesaleprice --values=./infra/helm/price-service-extractor-wholesaleprice/values_dev.yaml --set dockerTag=1.0.6 --debug --tiller-namespace centralservices`


###### To delete and purge

`helm del --purge price-service-extractor-wholesaleprice --tiller-namespace centralservices`


### To run the deploy script. 

>This will run the script from the directory above the repo directry, a folder called version , with a file number containing the docker tag
needs to be present - This is to emulate the concourse pipeline of fetching the dockerTag

    `price-service/infra/helm/helm_deploy.sh -i version/number -r price-service -c price-service -v values_test.yaml -e test`