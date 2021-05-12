#!/usr/bin/env bash
set -eu -o pipefail

#environment
env=$1
echo "Environment:"$env

#service name
service=$2
echo $service

#app name
app=$3
echo $app

#save current directory
current_dir=$PWD

#path
path="infra/newRelic/"$app
cd $path

terraform init -backend-config="key=$service/$app/$env.tfstate"

terraform apply -var="env=$env" -auto-approve

cd $current_dir

echo "done."
