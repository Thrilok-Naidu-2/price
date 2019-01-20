
# Python application to copy price messsages from interface topic to pricelist specific topics

This application automates the manual process (as described [here](https://confluence.platform.mnscorp.net/display/EE/Splitting+Price+Delta+Topic+Into+Dedicated+Topics)) of copying messages from main (delta) topic to pricelist specific dedicated topic 

### Congfiugrations required to run the application

All the configurations required to run the application needs to be done in the file [application.yaml](https://github.com/DigitalInnovation/service-whisks/blob/master/kafka-topic-splitter/application.yaml)

The structure of **application.yaml** file is as follows
```sh
dev:
  kafka:
    brokers: dev-eun-kafka-pip-0001.northeurope.cloudapp.azure.com:9092,dev-eun-kafka-pip-0002.northeurope.cloudapp.azure.com:9092,dev-eun-kafka-pip-0003.northeurope.cloudapp.azure.com:9092
    group: dev-price-topic-splitter-2
    retailReadTopic: I0020_V3_Deltas
    wholesaleReadTopic: I0036_V3_Deltas
    retailWriteTopicPrefix: I0020_V3
    wholesaleWriteTopicPrefix: I0036_V3
    retailUnknownPLTopic: I0020_V3_UNKNOWN
    wholesaleUnknownPLTopic: I0036_V3_UNKNOWN

prod:
  kafka:
    brokers: prod-eun-kafka-cls-pip-0001.northeurope.cloudapp.azure.com:9092,prod-eun-kafka-cls-pip-0002.northeurope.cloudapp.azure.com:9092,prod-eun-kafka-cls-pip-0003.northeurope.cloudapp.azure.com:9092
    group: prod-price-topic-splitter
    retailReadTopic: I0020_V3_Deltas
    wholesaleReadTopic: I0036_V3_Deltas
    retailWriteTopicPrefix: I0020_V3
    wholesaleWriteTopicPrefix: I0036_V3
    retailUnknownPLTopic: I0020_V3_UNKNOWN
    wholesaleUnknownPLTopic: I0036_V3_UNKNOWN

pricelists:
  retail: Z200,Z201,Z202,Z203,Z205,Z206,Z209,Z210,Z211,Z212,Z213,Z214,Z215,Z216,Z217,Z218,Z219,Z220,Z221,Z222,Z223,Z224,Z225,Z226,Z227,Z228,Z229,Z230,Z262,Z265,Z2A1,Z2A3,Z2A5,Z4A9
  wholesale: Z531,Z532,Z533,Z534,Z535,Z536,Z537,Z538,Z539,Z540,Z541,Z542,Z543,Z544,Z545,Z546,Z547,Z548,Z549,Z550,Z551,Z552,Z553,Z554,Z555,Z556,Z557,Z558,Z559,Z560,Z561,Z562,Z576,Z577,Z579,Z580,Z581,Z584,Z585,Z586,Z587,Z588,Z589,Z591,Z592,Z593,Z595,Z596,Z597,Z598,Z599,Z5A2,Z5A4,Z5A6,Z5A7,Z5A8
```

In this file, configurations can be made for running the application both in **dev** and **prod** environments. following are the description on each configuration property

- **brokers**: All the kafka brokers for the environments should be configured as comman seperated values.
- **group**: The consumer group to be used for the interface topic (from which the messages are read).
- **retailReadTopic**: The topic of the retail (I0020 interface) messages from which the message needs to be read/consumed by the application.
- **wholesaleReadTopic**: The topic of the wholesale (I0036 interface) messages from which the message needs to be written/produced by the application
- **retailWriteTopicPrefix**: The common prefix of the pricelist specific dedicated topics to which the retail (I0020 interface) messages needs to be written/produced by the application. The application expects all target topics to be named in the format *<common prefix>_<retail price list name>*. This property should be confiugred with the *<common prefix>*.
eg: I0020_V3_Z200 In this I0020_V3 is the common prefix and Z200 is the name of pricelist.
- **wholesaleWriteTopicPrefix**: The common prefix of the pricelist specific dedicated topics to which the wholesale (I0036 interface) messages needs to be written/produced by the application. The application expects all target topics to be named in the format *<common prefix>_<wholesale price list name>*. This property should be confiugred with the *<common prefix>*.
eg: I0036_V3_Z531 In this I0036_V3 is the common prefix and Z531 is the name of pricelist.
- **retailUnknownPLTopic**: The name of the topic to which an unidentified/unexpected reatil pricelist messages should be written/produced.
- **wholesaleUnknownPLTopic**: The name of the topic to which an unidentified/unexpected wholesale pricelist messages should be written/produced.
- **retail**: This property under **pricelists** should be configured with a comma seperated list of valid/expected retail pricelists.
- **wholesale**: This property under **pricelists** should be configured with a comma seperated list of valid/expected wholesale pricelists.

### Prerequisite to run the application
- Python3 should be availalbe, wherever the application is run.
- The python dependencies mentioned in the [requirements.txt](https://github.com/DigitalInnovation/service-whisks/blob/MFS-2326/kafka-topic-splitter/requirements.txt) should be installed.
- The confiugred Kafka brokers should be up and running in the cluster for the environment in which the application is going to be executed.
- The confiugured topics under the properties **retailReadTopic, wholesaleReadTopic, retailUnknownPLTopic, wholesaleUnknownPLTopic** should be available in Kafka brokers.
- Ths jmsbridge application for the respective interface (I0020 or I0036) should be up and running and should be writting/producing messages to the topics confugred for the corresponding interfaces. Ie **retailReadTopic** or **wholesaleReadTopic**.
- The target (dedicated pricelist specific) topics should be created as per the the naming convention described below
  The name of the topic should have two parts seperated by underscore (_). 
The first part (prefix) should be confiugred under the properties **retailWriteTopicPrefix** and **wholesaleWriteTopicPrefix** for retail and wholesale respectively.
The scond part should be the price list name and should be confiugred as one of the comma seperated values against **retail** and **wholesale** properties (under **pricelists**) for retail and wholesale pricelists respectively.

### Parameters required to run the application
  This python application requires two mandatory commandline parameters to run. The application will exist showing appropriate error messages if these parameters are not passed correctly. The parameters required are
  
  1. The environmet in which the application needs to be started. Allowed values for this first parameter are **dev** or **prod**. This parameter value will decide which confiugration needs to be retrieved from the conifugration file ([application.yaml](https://github.com/DigitalInnovation/service-whisks/blob/master/kafka-topic-splitter/application.yaml)). Any other value is considered as invalid and the application will exit showing an appropriate error message in teh logs.
  2. Second parameter specifies, for which interface (retail (I0020) or wholesale (I0036)) the application has to started. If the application needs to be started for retail (I0020) the value of the parameter should be **retail** and if it is wholesale (I0036) the value expected is **wholesale**. All other values will be considered invalid and will cause the application to exit showing error message in the logs.
  
 The above conditions resticts the application to be run with the following four combinations of parameters.
1. For retail messages in dev
```sh
$ python price_topic_splitter.py dev retail
```
2. For wholesale messages in dev
```sh
$ python price_topic_splitter.py dev wholesale
```
3. For retail messages in prod
```sh
$ python price_topic_splitter.py prod retail
```
4. For wholesale messages in prod
```sh
$ python price_topic_splitter.py prod wholesale
```
