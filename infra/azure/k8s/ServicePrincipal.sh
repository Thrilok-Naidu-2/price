
#!/bin/bash
set -euo pipefail
IFS=$'\n\t'

# -e: immediately exit if any command has a non-zero exit status
# -o: prevents errors in a pipeline from being masked
# IFS new value is less likely to cause confusing bugs when looping arrays or arguments (e.g. $@)

usage() { echo "Usage: $0 -u <azure_username> -p <azure_password> -i <subscriptionId> -n <appname> -r <role> -t <tenantId>" 1>&2; exit 1; }

declare azUsername=""
declare azPassword=""
declare subscriptionId=""
declare appName=""
declare role=""
declare tenantId=""

# Initialize parameters specified from command line
while getopts ":u:p:i:r:n:t:" arg; do
	case "${arg}" in
	    u)
			azUsername=${OPTARG}
			;;
		p)
			azPassword=${OPTARG}
			;;
		i)
			subscriptionId=${OPTARG}
			;;
		r)
			role=${OPTARG}
			;;
		n)
			appName=${OPTARG}
			;;
		t)
			tenantId=${OPTARG}
			;;
		esac
done
shift $((OPTIND-1))

#Prompt for parameters is some required parameters are missing
if [[ -z "$azUsername" ]]; then
	echo "Azure Username:"
	read azUsername
	[[ "${azUsername:?}" ]]
fi

if [[ -z "$azPassword" ]]; then
	echo "azure Password:"
	read azPassword
	[[ "${azPassword:?}" ]]
fi


if [[ -z "$subscriptionId" ]]; then
	echo "Subscription Id:"
	read subscriptionId
	[[ "${subscriptionId:?}" ]]
fi

if [[ -z "$role" ]]; then
	echo "role:"
	read role
	[[ "${role:?}" ]]
fi

if [[ -z "$tenantId" ]]; then
	echo "tenantId:"
	read tenantId
fi

if [[ -z "$appName" ]]; then
	echo "Enter a name of the app"
	echo "appName:"
	read appName
fi

#login to azure using your credentials
az account show 1> /dev/null

if [ $? != 0 ];
then
	az login -u $azUsername -p $azPassword
fi

#set the default subscription id
az account set --subscription=$subscriptionId

set +e

#Check for existing RG
az ad sp show --id $appName 1> /dev/null

if [ $? != 0 ]; then
	echo "app with name" $appName "could not be found. Creating new app.."
	set -e
	(
		set -x
		az ad sp create-for-rbac -n "$appName" --role="$role" --scopes="/subscriptions/${subscriptionId}/"
	)
	else
	echo "app already exists"
fi


### display service principal
az ad sp show --id "http://price-app" -o json | python -c "import sys, json; print json.load(sys.stdin)['appId']"

###Granting access for the service principal to the subscription
###azure role assignment create --objectId ff863613-e5e2-4a6b-af07-fff6f2de3f4e -o Reader -c /subscriptions/{subscriptionId}/





