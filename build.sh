#!/usr/bin/env bash

# this line is to skip all the tests
./gradlew build -x test -x integrationTest -x acceptanceTest

# this will be the command to not skip tests
# ./gradlew build