import yaml
import logging
import datetime
from os import environ
from kafka import TopicPartition, KafkaConsumer, KafkaProducer, OffsetAndMetadata
from lxml import objectify

if environ.get("ENVIRONMENT") is None:
    logging.error(str(datetime.datetime.now()) + " Topic splitter app can't be started without setting 'ENVIRONMENT' as an environment variable . Set any of the three ('dev', 'stage' or 'prod') values")
    exit()
if environ.get("PRICE_TYPE") is None:
    logging.error(str(datetime.datetime.now()) + " Topic splitter app can't be started without setting 'PRICE_TYPE' as an environment variable . Set either 'retail' or 'wholesale' as PRICE_TYPE")
    exit()
environment = environ.get("ENVIRONMENT")
price_list_type = environ.get("PRICE_TYPE")
if environment not in  ['dev', 'stage', 'prod']:
    logging.error(str(datetime.datetime.now()) + " Invalid environment value (ie: '" + environment + "') set as environment variable . Set any of the three ('dev', 'stage' or 'prod') values")
    exit()
if price_list_type not in ['retail', 'wholesale']:
    logging.error(str(datetime.datetime.now()) + " Invalid pricelist type value (ie: '" + price_list_type + "') passed as argument. Enter either 'retail' or 'wholesale'")
    exit()
def yaml_loader(file):
    with open(file, "r") as file_descriptor:
        data = yaml.load(file_descriptor)
    return data

data = yaml_loader("application.yaml")
kafka_config = data.get(environment).get('kafka');
brokers = kafka_config.get('brokers').strip().split(",")
group = kafka_config.get('group')
read_topic = kafka_config.get(price_list_type + 'ReadTopic').strip()
write_topic_prefix = kafka_config.get(price_list_type + 'WriteTopicPrefix').strip()
comma_seperated_price_lists = data.get('pricelists').get(price_list_type).strip()
price_lists = comma_seperated_price_lists.split(",")
unknown_pl_topic = kafka_config.get(price_list_type + 'UnknownPLTopic').strip()

logging.info(str(datetime.datetime.now()) + " Environment is " + environment + " and Price List type is " + price_list_type)
logging.info(str(datetime.datetime.now()) + " Brokers are " + str(brokers))
while True:
    try:
        consumer = KafkaConsumer(group_id=group,
                             auto_offset_reset='earliest',
                             bootstrap_servers=brokers,
                             enable_auto_commit=False)
        producer = KafkaProducer(compression_type='gzip',
                         bootstrap_servers=brokers,
                         max_request_size=500000000)
        partition=TopicPartition(read_topic, 0)
        print(partition)
        consumer.assign([partition])
        current_offset = consumer.position(partition)
        logging.info(str(datetime.datetime.now()) + " Current offset is " + str(current_offset))
        if current_offset != 0:
            current_offset = current_offset + 1

        consumer.seek(partition, current_offset)
        for msg in consumer:
            try:
                root = objectify.fromstring(msg.value)
                integration_extension = root.Header.xpath("//*[local-name() = 'IntegrationExtension']")[0]
                price_list = integration_extension.xpath("ReceiverPartnerNum")[0].text
                if price_list in price_lists:
                    producer.send(write_topic_prefix + "_" + price_list, msg.value)
                    logging.info(str(datetime.datetime.now()) + " Message at offset " + str(msg.offset) + " with price list " + price_list + " pushed to topic: " + write_topic_prefix + "_" + price_list)
                else:
                    producer.send(unknown_pl_topic, msg.value)
                    logging.info(str(datetime.datetime.now()) + " Message at offset " + str(msg.offset) + " with price list " + price_list + " pushed to topic: " + unknown_pl_topic)
                producer.flush()
                consumer.commit({partition: OffsetAndMetadata(msg.offset, None)})
            except Exception as ex:
                logging.error(str(datetime.datetime.now()) + " Exception in read/write of message at offset" + str(msg.offset))
                logging.error(str(ex))
    except Exception as ex:
        logging.error(str(datetime.datetime.now()) + " Exception occured.. Retrying")
        logging.error(str(ex))





