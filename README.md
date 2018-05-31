
|  Job |  Status |
|---|---|
| Unit and Acceptance Test  | [![ci.dachs.dog](https://ci.dachs.dog/api/v1/teams/mainframe-services/pipelines/prodpriceuct-service-webservice/jobs/unit-and-acceptance-test/badge)](https://ci.dachs.dog/?groups=mainframe-services)|
| Integration Test  | [![ci.dachs.dog](https://ci.dachs.dog/api/v1/teams/mainframe-services/pipelines/price-service-webservice/jobs/Integration-test/badge)](https://ci.dachs.dog/?groups=mainframe-services)  |
| Docker Push  | [![ci.dachs.dog](https://ci.dachs.dog/api/v1/teams/mainframe-services/pipelines/price-service-webservice/jobs/build-and-push-docker-image/badge)](https://ci.dachs.dog/?groups=mainframe-services)  |
| Kubernetes Deploy  | [![ci.dachs.dog](https://ci.dachs.dog/api/v1/teams/mainframe-services/pipelines/price-service-webservice/jobs/deploy-to-kube-test/badge)](https://ci.dachs.dog/?groups=mainframe-services)  |


###### Pull Request Status
| app | status|
|---|---|
| webservice | [![ci.dachs.dog](https://ci.dachs.dog/api/v1/teams/mainframe-services/pipelines/price-service-webservice/jobs/test-prs/badge)](https://ci.dachs.dog/?groups=mainframe-services) |
| extractor | [![ci.dachs.dog](https://ci.dachs.dog/api/v1/teams/mainframe-services/pipelines/price-service-extractor/jobs/test-prs/badge)](https://ci.dachs.dog/?groups=mainframe-services) |
| dataextract | [![ci.dachs.dog](https://ci.dachs.dog/api/v1/teams/mainframe-services/pipelines/price-service-dataextract/jobs/test-prs/badge)](https://ci.dachs.dog/?groups=mainframe-services) |
| flume | [![ci.dachs.dog](https://ci.dachs.dog/api/v1/teams/mainframe-services/pipelines/price-service-flume/jobs/test-prs/badge)](https://ci.dachs.dog/?groups=mainframe-services) |

###### Merge Status
[![ci.dachs.dog](https://ci.dachs.dog/api/v1/teams/mainframe-services/pipelines/price-service-webservice/jobs/test-pr-merge/badge)](https://ci.dachs.dog/?groups=mainframe-services)


# price-service
Service to hold the prices.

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

## Run
To run via the command line navigate to the root folder and type `gradlew bootRun`. This script will use gradle if it is already on your machine, otherwise it will download it. The gradle task bootRun will compile, run unit tests, and start the server. You can then navigate to [http://localhost:8080/price/services](http://localhost:8080/price/services).
There is now a Dockerfile that will create a Docker image, you can then run using docker.

For modules with CustomizableTraceInterceptor, you need to provide the log appender name as a command line argument (VM parameters) during boot run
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
- Navigate to the project root to view the basic UI.
- For git information on the current build visit [http://localhost:8080/info](http://localhost:8080/info)
- Concourse pipeline found [here](https://ci.dachs.dog/teams/mainframe-services/pipelines/price-service).
<hr>

#### Further Information
For more information visit the [Confluence](https://confluence.devops.mnscorp.net/display/SER/Enterprise+Services+Development) page.
Any questions, email the team at *grp-mainframeservicesteam@mnscorp.onmicrosoft.com*

## PR check
