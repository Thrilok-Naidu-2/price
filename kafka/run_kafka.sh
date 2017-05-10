#!/usr/bin/env bash
set -e
set -o pipefail

KAFKA_HOST="$1"

# Create dir to mount EBS volume if it does not exist
if [ ! -d "/data" ]; then
  sudo mkdir /data
fi

# If the EBS volume is not formatted, format it
if [ "$(sudo file -s /dev/sdc)" == "/dev/sdc: data" ]; then
  sudo mkfs.ext4 -F -t ext4 /dev/sdc
  ## to get the UUID
  export uuid=`sudo -i blkid | grep "sdc" | awk -F"\"" {'print $2'}`

  sudo tee -a /etc/fstab >/dev/null <<EOF
  ## add entry to /etc/fstab file
  UUID=${uuid}   /data   ext4   defaults,nofail   1   2

EOF

sudo mount -a

fi

# Mounting the drive manually as a failsafe
sudo mount -a


# Restart docker service so it picks up the mounted EBS volume
sudo service docker restart

# Create network, so containers can communicate
if [ "$(docker network ls | grep "kafka-network")" == "" ]; then
  docker network create kafka-network
fi


# Run Zookeeper
docker run -d -p 2181:2181 --net=kafka-network -m 4g --memory-swap -1 --name zookeeper wurstmeister/zookeeper:3.4.6

# Run Kafka
# We want to keep messages indefinitely and max message size is 100MB
docker run -d -p 9092:9092 --net=kafka-network \
                                -m 6g \
                                --memory-swap -1 \
                                -e KAFKA_HEAP_OPTS="-Xmx4g \
                                   -Xms4g \
                                   -XX:MetaspaceSize=96m \
                                   -XX:+UseG1GC \
                                   -XX:MaxGCPauseMillis=20 \
                                   -XX:InitiatingHeapOccupancyPercent=35 \
                                   -XX:G1HeapRegionSize=16M \
                                   -XX:MinMetaspaceFreeRatio=50 \
                                   -XX:MaxMetaspaceFreeRatio=80" \
                                -e KAFKA_ADVERTISED_LISTENERS="PLAINTEXT://$KAFKA_HOST:9092" \
                                -e KAFKA_ADVERTISED_PORT=9092 \
                                -e KAFKA_LISTENERS="PLAINTEXT://kafka:9092" \
                                -e KAFKA_ZOOKEEPER_CONNECT=zookeeper:2181 \
                                -e KAFKA_LOG_RETENTION_HOURS=-1 \
                                -e KAFKA_MESSAGE_MAX_BYTES=100000000 \
                                -e KAFKA_REPLICA_FETCH_MAX_BYTES=100000000 \
                                -e KAFKA_LOG_DIRS="/data" \
                                -v /data/kafka:/data \
                                --name kafka wurstmeister/kafka:0.10.1.0-2