steps to connect to mq

1) ssh botman@ext.dev.mq.core.apps.mnscorp.net

2) docker exec -it $(docker ps -aqf "name=AZMQGW01") bash
AZMQGW01 - Queue manager

3) /opt/mqm/bin/dmpmqmsg -m AZMQGW01 -i MS_AZ.LANDED_COST_PRICE_I0417.BACKOUT  -o MS_AZ.FLUME_TEST.ERQ -r#1
above command is to move the 1 (-r#1)  message from one queue (MS_AZ.LANDED_COST_PRICE_I0417.BACKOUT) to another(MS_AZ.FLUME_TEST.ERQ)

for more information on dmpmqmsg (ibm mq utility) please refer to the below link
https://www.ibm.com/support/knowledgecenter/en/SSFKSJ_8.0.0/com.ibm.mq.ref.adm.doc/q117660_.htm


steps for deployment

1) Steps to pass the property variables to change the default properties i.e mq properties and kafka properties (if needed)

a) go to deployment.yaml in helm folder

b) you can see the below line in deployment yaml
  env:
    - name: JAVA_OPTS
    value: -Dspring.profiles.active={{ .Values.profile }} -Dmq.queue=MS_AZ.LANDED_COST_PRICE_I0417.ERQ -Dkafka.bootstrap-server=kafka-staging-server.uksouth.cloudapp.azure.com:9092 -Dkafka.topic=TESTI0417 -Xmx{{ .Values.jvm }} -Xms{{ .Values.jvm }}

change the environment variables in the above line


2) Get the latest version of the jmsbridge and update the docker file of the service jmsbridge

please do the deployment again either thru command prompt or concourse