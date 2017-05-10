#!/usr/bin/env bash

export DOCKER_REGISTRY_USERNAME=admin
export DOCKER_REGISTRY_PASSWORD=<password>
gradlew -x test -x integrationTest -x acceptanceTest -PprojVersion=x.0.0 -Dspring.profiles.active=prod dockerPushImage
