
|  Job |  Status |
|---|---|
| Unit and Acceptance Test  | [![concourse-mainframeservices.platform.mnscorp.net](https://concourse-mainframeservices.platform.mnscorp.net/api/v1/teams/mainframeservices/pipelines/price-service-webservice/jobs/unit-and-acceptance-test/badge)](https://concourse-mainframeservices.platform.mnscorp.net/?groups=mainframeservices)|
| Integration Test  | [![concourse-mainframeservices.platform.mnscorp.net](https://concourse-mainframeservices.platform.mnscorp.net/api/v1/teams/mainframeservices/pipelines/price-service-webservice/jobs/Integration-test/badge)](https://concourse-mainframeservices.platform.mnscorp.net/?groups=mainframeservices)  |
| Docker Push  | [![concourse-mainframeservices.platform.mnscorp.net](https://concourse-mainframeservices.platform.mnscorp.net/api/v1/teams/mainframeservices/pipelines/price-service-webservice/jobs/build-and-push-docker-image/badge)](https://concourse-mainframeservices.platform.mnscorp.net/?groups=mainframeservices)  |
| Kubernetes Deploy  | [![concourse-mainframeservices.platform.mnscorp.net](https://concourse-mainframeservices.platform.mnscorp.net/api/v1/teams/mainframeservices/pipelines/price-service-webservice/jobs/deploy-to-kube-dev/badge)](https://concourse-mainframeservices.platform.mnscorp.net/?groups=mainframeservices)  |


###### Pull Request Status
| app | status|
|---|---|
| dataextract | [![concourse-mainframeservices.platform.mnscorp.net](https://concourse-mainframeservices.platform.mnscorp.net/api/v1/teams/mainframeservices/pipelines/price-service-dataextract/jobs/test-prs/badge)](https://concourse-mainframeservices.platform.mnscorp.net/?groups=mainframeservices) |
| extractor | [![concourse-mainframeservices.platform.mnscorp.net](https://concourse-mainframeservices.platform.mnscorp.net/api/v1/teams/mainframeservices/pipelines/price-service-extractor/jobs/test-prs/badge)](https://concourse-mainframeservices.platform.mnscorp.net/?groups=mainframeservices) |
| extractor-data-integrity | [![concourse-mainframeservices.platform.mnscorp.net](https://concourse-mainframeservices.platform.mnscorp.net/api/v1/teams/mainframeservices/pipelines/price-service-extractor-data-integrity/jobs/test-prs/badge)](https://concourse-mainframeservices.platform.mnscorp.net/?groups=mainframeservices) |
| extractor-update-event | [![concourse-mainframeservices.platform.mnscorp.net](https://concourse-mainframeservices.platform.mnscorp.net/api/v1/teams/mainframeservices/pipelines/price-service-extractor-update-event/jobs/test-prs/badge)](https://concourse-mainframeservices.platform.mnscorp.net/?groups=mainframeservices) |
| webservice | [![concourse-mainframeservices.platform.mnscorp.net](https://concourse-mainframeservices.platform.mnscorp.net/api/v1/teams/mainframeservices/pipelines/price-service-webservice/jobs/test-prs/badge)](https://concourse-mainframeservices.platform.mnscorp.net/?groups=mainframeservices) |
| webservice-meta | [![concourse-mainframeservices.platform.mnscorp.net](https://concourse-mainframeservices.platform.mnscorp.net/api/v1/teams/mainframeservices/pipelines/price-service-webservice-meta/jobs/test-prs/badge)](https://concourse-mainframeservices.platform.mnscorp.net/?groups=mainframeservices) |

###### Merge Status
[![concourse-mainframeservices.platform.mnscorp.net](https://concourse-mainframeservices.platform.mnscorp.net/api/v1/teams/mainframeservices/pipelines/price-service-webservice/jobs/test-prs/badge)](https://concourse-mainframeservices.platform.mnscorp.net/?groups=mainframeservices)



# price-service
Service to hold the prices.
- Domain group : Merchandise

### Module Description

- API Console : Provides users with user interface controls and displays the webservice and dataextract endpoints of the application along with schema and the example data.
- Extractor : Extracts the required data from SAP coming through the JMS bridge, which is later processed and stored in a MongoDB collection.
              Kafka Topics   : I0020, I0165, I0036
              SAP interfaces : i0020, i0165, i0036
- Extractor Data Integrity : Extracts the required data from SAP coming through the JMS bridge, which is then compared with the results which were already saved in the MongoDB collection using extractor and logs the differences in another MongoDB collection.
- Extractor Update Event : Extracts that are updated events pushed using PUT webservice endpoint coming through the JMS bridge, which is later processed and stored in a MongoDB collection.
                           Kafka Topics : AdminPriceLabelUpdate
- Data Extract : A full dump of MongoDB collection provided as a JSON message response, with information about the status of data extraction process and the json response link is returned.
- Webservice   : Exposes the data from MongoDB collections to the other Enterprise Service consumers.



## Setup
This service uses Java, Gradle, and MongoDB.

#### Git hooks
You need to install the git hooks found in git/hooks into your own machine.  Do this by copying the hooks into the .git/hooks folder.  
```
# Navigate to the root folder of the project
cp -R git/hooks/ .git/hooks/
```
Git should then pick them up automatically.  If it is not, check they are executable.  The hooks provide two aims.  One is to automatically update the JIRA_ID.txt file with the issue number found in the commit message. It can then be used in the Concourse pipeline.
The aim of the pre-commit hook is to run checkstyle on the code. It uses our custom xml to perform the check and will fail the commit if there are any breaches. You will need to set some git config commands.
```
git config --add checkstyle.jar config/checkstyle/checkstyle-7.5.1-all.jar
git config --add checkstyle.checkfile config/checkstyle/checkstyle.xml
```
#### Checkstyle/Codestyle
The project specific checkstyle/code style config can be found in the config folder.  For help on how to apply this in your IDE use [this](https://confluence.devops.mnscorp.net/display/EE/Checkstyle+with+IDEA) page. 

## Build & Deploy
Run the build.sh script from a terminal. This will create a jar file in the build folder. Then use the run.sh script to run the jar using Java.

#### Inject Nexus Password

Add the nexus password from [vault](https://vault.platform.mnscorp.net/ui/vault/secrets/projects/show/mainframeservices/nexusPassword) in gradle.properties.
```
nexusPassword=<secret from vault>
```

It can also be injected as a command-line argument to gradle.

## Run
To run via the command line navigate to the root folder and type `gradlew bootRun`. This script will use gradle if it is already on your machine, otherwise it will download it. The gradle task bootRun will compile, run unit tests, and start the server. You can then navigate to [http://localhost:8080/price/services](http://localhost:8080/price/services).
There is now a Dockerfile that will create a Docker image, you can then run using docker.

For modules with CustomizableTraceInterceptor, you need to provide the log appender name as a command line argument (VM parameter) during boot run
eg:
```
gradlew extractor:bootrun -Dappender=logstashConsoleAppender
```
### Tests
To run the Unit Tests type `gradlew test`. These are standalone tests. The controller tests check output against the expected schema.
<br>
To run the Acceptance Tests type `gradlew acceptanceTest`. These tests start up a server, and use mocked classes.
<br>
To run the Integration Tests type `gradlew integrationTest`. These tests are for the whole system. The setup adds data to the database, then tests through the API that everything is as expected.

### To Specify VM parameters in gradle 

```
gradle integrationTest -Dspring.profiles.active=prod --debug

gradlew test integrationTest acceptanceTest -PprojVersion=1.0.0 -Dspring.profiles.active=prod dockerPushImage

```

### Endpoints
- This service uses Swagger. Once the app is running navigate to [http://localhost:8080/swagger-ui.html](http://localhost:8080/swagger-ui.html)
- See the API console for endpoints. [API-Console](http://price-service-console.prod.services.mnscorp.net)
- For git information on the current build visit [http://localhost:8080/info](http://localhost:8080/info)
- Concourse pipeline can be found [here](https://concourse-mainframeservices.platform.mnscorp.net/teams/mainframeservices/pipelines/price-service)
- Concourse results for Price service stack tests can be found [here](https://concourse-mainframeservices.platform.mnscorp.net/teams/mainframeservices/pipelines/price-service-webservice/jobs/StackTest-dev)
<hr>

#### Further Information
For more information visit the [Confluence](https://confluence.devops.mnscorp.net/display/SER/Enterprise+Services+Development) page.
Any questions, email the team at *grp-mainframeservicesteam@mnscorp.onmicrosoft.com*

## PR check
