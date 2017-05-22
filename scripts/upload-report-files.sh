#!/usr/bin/env bash

if [[ -n "$REPORTS_SERVER_RSA" ]]; then
    echo "$REPORTS_SERVER_RSA" >> ~/gpg-reps-private-key.key
    chmod 600 ~/gpg-reps-private-key.key
fi

# Argument passed in through concourse gives the version number of the application
version=$1
eVersion=`cat ${version}`
echo $eVersion

# The different types of tests make different folder names. Specify as param.
mv build/reports/tests/$TEST_NAME_IN build/reports/tests/$eVersion

# dynamically make the service name folder
ssh -i ~/gpg-reps-private-key.key -oStrictHostKeyChecking=no botman@test-report-server.uksouth.cloudapp.azure.com "mkdir -p /data/$SERVICE_NAME"

# The different types of tests go to different folder names in the Tomcat server. E.g. acceptanceTest -> at. Pass the name in as a param.
scp -pr -i ~/gpg-reps-private-key.key -oStrictHostKeyChecking=no build/reports/tests/$eVersion botman@test-report-server.uksouth.cloudapp.azure.com:/data/$SERVICE_NAME/$TEST_NAME_OUT/$eVersion

