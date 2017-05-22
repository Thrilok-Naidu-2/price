#!/usr/bin/env bash

which curl ; echo $?
which wget ; echo $?

echo $*

my_issue=`cat "$ID_PATH"`
message=$1
echo $message

curl -D- -u $JIRA_USER:$JIRA_PWD -X POST -d "{\"body\": \"$message\"}" -H "Content-Type: application/json" $JIRA_URL/$my_issue/comment

# wget -user $JIRA_USER -password $JIRA_PWD --method POST --header 'content-type: application/json' --body-data "{\"body\": \"$MSG\"}" $JIRA_URL/$my_issue/comment