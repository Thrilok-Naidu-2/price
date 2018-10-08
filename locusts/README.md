Locust
=================

See service-whisks /locusts/README.md

To run the application locally type `locust -f locusts/locustfile.py`.  Then navigate to [http://localhost:8089](http://localhost:8089) to see the Web UI view.  
Here you can enter the number of users and swarm rate.  The results are displayed on a dashboard.

Run as a service: 
Set the variables through the terminal by `export WEB_USER=<username>;export WEB_PASSWORD=<password>`.
`locust -f locusts/locustfile.py --host https://price-service.dev.platform.mnscorp.net`