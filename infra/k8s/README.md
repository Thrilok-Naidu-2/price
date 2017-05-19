### Commands for Connecting to Kubernetes Cluster

```bash

# Create a user in Kubeconfig with credential of type token:  

kubectl config set-credentials centralservices --token='<token-from-above>'


# Create a context to associate a kubernetes cluster with the user created in last step:  

kubectl config set-context dev --cluster=devk8s.mnsdigital.io --user=centralservices --namespace=centralservices


# To use this service account to run kubectl commands, switch to the newly created context: 
 
kubectl config use-context dev

# To SHow current config
kubectl config view --minify

kubectl config view -o template --template='{{ index . "current-context" }}'

 

```
### to apply a configuration

`kubectl apply -f $manifestPath --namespace ${namespace} --kubeconfig ${SCRIPT_PATH}/${tkubenv}-kubeconfig.yaml --record`

##### example

`kubectl apply -f manifest.yml --namespace mf-services-test --kubeconfig test-kubeconfig.yaml --record`


##### To delete all resources with a paticular label

``kubectl delete deployments,services -l app=producthierarchy-service``
