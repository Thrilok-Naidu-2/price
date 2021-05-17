#!/usr/bin/env bash
set -eu -o pipefail

#service name
service=$1
echo $service

#app name
app=$2
echo $app

#environment
env=$3
echo "Environment:"$env

#save current directory
current_dir=$PWD

#path
path="infra/newRelic/"$app
cd $path

terraform init -backend-config="key=$service/$app/$env.tfstate"

terraform apply -var="service=$service" -var="application=$app" -var="env=$env" -var="jiraAuth=$JIRA_AUTH" -auto-approve

cd $current_dir

echo "done."