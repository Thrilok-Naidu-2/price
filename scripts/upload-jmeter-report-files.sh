#!/usr/bin/env bash


echo "$REPORTS_SERVER_RSA" >> ~/gpg-reps-private-key.key
chmod 600 ~/gpg-reps-private-key.key


# Jmeter tests run on trigger so use timestamp as version

eVersion=`date +%Y-%M-%dT%T`
echo $eVersion

# this command is to rename the html report into index.html so it will be picked up and displayed correctly by the server
mv jmeter/build/jmeter-report/`ls jmeter/build/jmeter-report/*-extReport.html | awk -F"/" {'print $4'}` jmeter/build/jmeter-report/index.html

# The different types of tests go to different folder names in the Tomcat server. E.g. acceptanceTest -> at. Pass the name in as a param.
scp -pr -i ~/gpg-reps-private-key.key -oStrictHostKeyChecking=no jmeter/build/jmeter-report sgonsalvez@test-report-server.uksouth.cloudapp.azure.com:/data/$SERVICE_NAME/$TEST_NAME_OUT/$eVersion