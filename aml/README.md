### Init
- npm install
- if you get the below error `grunt- modules are not found error when running the deploy command`  then run the command
`patch -p1 < node_modules/api-aml-base/patches/module-not-found.diff`
- if it is a brand new api, need to run the init.sh script _(NOTE: This script needs more work , so run manually the commands )
- `grunt -env=dev --username=steven.gonsalvez@marks-and-spencer.com --password=<password>  `


### To run setup-proxy.sh

```bash
export APIGEE_USERNAME=
export APIGEEPASS=
export APIGEE_ORG=
export APIGEE_ENV=
expprt PROXY_NAME=
```


## TO DO

- correct the tests (apimocker not working with latest node version)
- rename the folder `tests-NOTWORKING` to `tests`
- edit the setup-proxy.sh to support multiple parameters for provisioning (make script like all other es scripts)
- Need to sort out for multiple environment