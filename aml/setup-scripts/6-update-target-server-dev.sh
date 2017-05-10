curl -u "$APIGEE_USERNAME:$APIGEE_PASS" -X PUT --header "Content-Type: application/json" -d @target-server-dev.json "https://api.enterprise.apigee.com/v1/organizations/$APIGEE_ORG/environments/$APIGEE_ENV/targetservers/$APIGEE_TARGETSERVERNAME" -v



