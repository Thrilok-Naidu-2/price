#!/usr/bin/env bash
set -eux -o pipefail

usage() { echo "Usage: $0 -i <path of file containing version number> -r <releaseName> -c <chart> -v <valuesFile> -j <credentialsFile> -e <env> -n <namespace>" 1>&2; exit 1; }

declare version=""
declare chart=""
declare kubeenv=""
declare releaseName=""
declare valuesFile=""
declare credentialsFile=""

SCRIPT_PATH="`dirname \"$0\"`"
echo "$SCRIPT_PATH"


# Initialize parameters specified from command line
while getopts ":i:r:c:v:j:e:n:" arg; do
	case "${arg}" in
		i)
			version=${OPTARG}
			;;
		r)
			releaseName=${OPTARG}
			;;
		c)
			chart=${OPTARG}
			;;
		v)
			valuesFile=${OPTARG}
			;;
		j)
        	credentialsFile=${OPTARG}
        	;;
		e)
			kubeenv=${OPTARG}
			;;
		n)
			namespace=${OPTARG}
			;;
		esac
done

#Prompt for parameters is some required parameters are missing
if [[ -z "$version" ]]; then
	echo "version:"
	read version
	[[ "${version:?}" ]]
fi

if [[ -z "$chart" ]]; then
	echo "chart:"
	read chart
	[[ "${chart:?}" ]]
fi

if [[ -z "$valuesFile" ]]; then
	echo "valuesFile:"
	read valuesFile
	[[ "${valuesFile:?}" ]]
fi

if [[ -z "$credentialsFile" ]]; then
	echo "credentialsFile:"
	read credentialsFile
	[[ "${credentialsFile:?}" ]]
fi

if [[ -z "$releaseName" ]]; then
	echo "releaseName:"
	read releaseName
	[[ "${releaseName:?}" ]]
fi

if [[ -z "$kubeenv" ]]; then
	echo "kubeenv:"
	read kubeenv
	[[ "${kubeenv:?}" ]]
fi

if [[ -z "$namespace" ]]; then
	echo "namespace:centralservices "
	read namespace
	[[ "${namespace:?}" ]]
fi


echo "path of the script" $SCRIPT_PATH
tkubenv=${kubeenv// }
eVersion=`cat ${version}`

echo "the kubeenv is" $tkubenv
echo "the releaseName is " $releaseName
echo "the version number is" $eVersion
echo "the chart location is " $SCRIPT_PATH/$chart
echo "The values file is" $SCRIPT_PATH/$valuesFile
echo "The credentials file is" $SCRIPT_PATH/$credentialsFile


#kubectl create namespace $namespace --kubeconfig $SCRIPT_PATH/${tkubenv}-kubeconfig.yaml
export KUBECONFIG=$SCRIPT_PATH/../k8s/${tkubenv}-kubeconfig.yaml

echo "Starting deployment..."
(
	helm upgrade ${releaseName} --install $SCRIPT_PATH/${chart// } --values=${SCRIPT_PATH}/${chart// }/${valuesFile// } --values=${SCRIPT_PATH}/${chart// }/${credentialsFile// } --set dockerTag=${eVersion}  --debug --tiller-namespace ${namespace// }

)

if [ $?  == 0 ];
 then
	echo "Template has been successfully deployed"
	exit 0
else
    echo "Deployment failed"
    exit 1
fi
