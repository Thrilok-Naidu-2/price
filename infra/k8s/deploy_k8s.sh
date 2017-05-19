#!/usr/bin/env bash
usage() { echo "Usage: $0 -i <path of file containing version number> -n <namespace> -e <env>" 1>&2; exit 1; }

declare version=""
declare namespace=""
declare kubeenv=""


SCRIPT_PATH="`dirname \"$0\"`"
echo "$SCRIPT_PATH"


# Initialize parameters specified from command line
while getopts ":i:n:e:" arg; do
	case "${arg}" in
		i)
			version=${OPTARG}
			;;
		n)
			namespace=${OPTARG}
			;;
		e)
			kubeenv=${OPTARG}
			;;
		esac
done

#Prompt for parameters is some required parameters are missing
if [[ -z "$version" ]]; then
	echo "version:"
	read version
	[[ "${version:?}" ]]
fi

if [[ -z "$namespace" ]]; then
	echo "namespace:"
	read namespace
	[[ "${namespace:?}" ]]
fi

if [[ -z "$kubeenv" ]]; then
	echo "kubeenv:"
	read kubeenv
	[[ "${kubeenv:?}" ]]
fi

echo "path of the script" $SCRIPT_PATH
tkubenv=${kubeenv// }
eVersion=`cat ${version}`

echo "the kubeenv is" $tkubenv
echo "the version file is" $version
echo "the namespace is " $namespace
echo "the version number is" $eVersion

namespacePath=`echo "${SCRIPT_PATH// }/${namespace// }.yaml"`
echo $namespacePath
manifestPath=`echo "${SCRIPT_PATH// }/manifest.yml"`
echo $manifestPath

### Create namespace if it does not exist
#kubectl create namespace $namespace --kubeconfig $SCRIPT_PATH/${tkubenv}-kubeconfig.yaml
kubectl apply -f $namespacePath  --kubeconfig ${SCRIPT_PATH}/${tkubenv}-kubeconfig.yaml


#Replacing the {{version}} with the version
sed -i "s/{{version}}/$eVersion/" $manifestPath

# to debug the final file
#cat $manifestPath | grep price-service


echo "Starting deployment..."
(
	set -x
    kubectl apply -f $manifestPath --namespace ${namespace} --kubeconfig ${SCRIPT_PATH}/${tkubenv}-kubeconfig.yaml --record

)

if [ $?  == 0 ];
 then
	echo "Template has been successfully deployed"
	exit 0
else
    echo "Deployment failed"
    exit 1
fi
