#### Generating binding files using container ibmcom:mq9



# Steps to generate it in the container on mac

`mkdir /tmp/data`

`docker login registry.pulp.devops.mnscorp.net -u admin -p <you know the password>`

```
sudo docker run \
  --env LICENSE=accept \
  --env MQ_QMGR_NAME=AZMQGW01 \
  --volume /tmp/data:/tmp \
  --publish 9414:1414 \
  --name AZMQGW01 \
  --detach \
  registry.pulp.devops.mnscorp.net/mq/azmqgw01:1.0.20

```
#### login to the container

``docker exec -it $(docker ps -aqf "name=AZMQGW01") bash``


- path to java

`/opt/mqm/java/jre64/jre/bin`

- path to the jmsAdmin
`/opt/mqm/java/bin`


#### copying local files into container

- first way

docker cp connection.scp $(docker ps -aqf "name=AZMQGW01"):/tmp

- second way . 

copy the file to the mounted path and it will be available on the container path. eg: on your mac

`cp connection.scp /tmp/data` and inside the container , it should be visible at /tmp.

#### generate
Use the JMSAdmin util to generate the bindings file , copy it to /tmp on the container , and it will be visible in the host
at `/tmp/data`



#### Freestyling

- you could mount any drive - for example your whole git drive onto the container at /tmp or any paticular path

- once you know the steps to generate it using the JMS admin and you mounted the drive , you could execute any command
when you do the `sudo docker run` - research running a command in docker - so that way , we could make a script in github , mount that
drive as part of docker run and specify the command as the /path/<script> for the docker run (and that would create a bindings ) , which would be available in the s
same mounted drive and we could commit directly. !

### comments