Locust
=================

See [service-whisks/locusts/README.md](https://github.com/DigitalInnovation/service-whisks/tree/master/locusts).  Here you will add your locustfile and target host configuration.

To run the application locally type `locust -f locusts/locustfile.py`.  Then navigate to [http://localhost:8089](http://localhost:8089) to see the Web UI view.  
Here you can enter the number of users and swarm rate.  The results are displayed on a dashboard.

Run as a service: 
Set the variables through the terminal by `export WEB_USER=<username>;export WEB_PASSWORD=<password>`.
`locust -f locusts/locustfile.py --host https://price-service.dev.platform.mnscorp.net`

## Contents
When locust is run in the CI process it accesses the services internally through kubernetes.  
Therefore we use the internal url format for the target host.  
However, this means that different modules need different locust files since they are different services in kubernetes. 

#### locustfile-web.py
Corresponds to the kubernetes service price-service-webservice.

#### locustfile-dex.py
Corresponds to the kubernetes service price-service-dataextract. 