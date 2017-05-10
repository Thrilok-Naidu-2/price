curl -u "$APIGEE_USERNAME:$APIGEE_PASS" -X POST "https://api.enterprise.apigee.com/v1/organizations/$APIGEE_ORG/apis" --data-binary @proxy.json -H "Content-Type: application/json" -v
