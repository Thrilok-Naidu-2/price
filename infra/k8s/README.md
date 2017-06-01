### Commands for Connecting to Kubernetes Cluster

```bash

# Create a user in Kubeconfig with credential of type token:  

kubectl config set-credentials centralservices --token='<token-from-above>'


# Create a context to associate a kubernetes cluster with the user created in last step:  

kubectl config set-context dev --cluster=dev.platform.mnscorp.net --user=centralservices --namespace=centralservices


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

`kubectl delete deployments,services -l app=registry-service``
 
 The new Dev cluster details are given below. 
 ##### Ingress domain: .dev.platform.mnscorp.net 
 ##### Auth App: https://authenticate.public.dev.platform.mnscorp.net/ 
 ##### Grafana: https://grafana.dev.platform.mnscorp.net/login
 
 Some of the main features of this cluster are, Ability manage network address space for cluster Ability setup network policies Ability annotate ingress rules via helm
 
 Your namespace and services are as follows. 
 - **Namespace: centralservices** 
 - **Service account Name: centralservices**
 
 Copy the attached file to ~/.kube and rename to config Test by running following command `$ kubectl cluster-info`
 
 Expected output: 
 - Kubernetes master is running at https://k8s-platform-dev.uksouth.cloudapp.azure.com 
 - Heapster is running at https://k8s-platform-dev.uksouth.cloudapp.azure.com/api/v1/proxy/namespaces/kube-system/services/heapster 
 - KubeDNS is running at https://k8s-platform-dev.uksouth.cloudapp.azure.com/api/v1/proxy/namespaces/kube-system/services/kube-dns 
 - kubernetes-dashboard is running at https://k8s-platform-dev.uksouth.cloudapp.azure.com/api/v1/proxy/namespaces/kube-system/services/kubernetes-dashboard