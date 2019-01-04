from datetime import timedelta
import datetime
from locust import HttpLocust, TaskSet, task
import json, random
import common_lib as lib


retailPriceListNodelds = ["09"]
retailStoreNodelds = ["5012068054616"]
wholesaleNodelds = ["88"]
minPriceNodelds = ["A9"]
updatedSince = datetime.datetime.now() + timedelta(days=-10)


class DexTests(TaskSet):
    @task(3)
    def price_retail(self):
        lib.get_http_request(self.client,
                             url="/api/prices/v1/dataextract/retail?nodeId=" + random.choice(retailPriceListNodelds))

    @task(3)
    def price_wholesale(self):
        lib.get_http_request(self.client,
                             url="/api/prices/v1/dataextract/wholesale?nodeId=" + random.choice(wholesaleNodelds))

    @task(3)
    def price_minprice(self):
        lib.get_http_request(self.client,
                             url="/api/prices/v1/dataextract/minPrice?nodeId=" + random.choice(minPriceNodelds))

    @task(3)
    def price_retail_deltas(self):
        lib.get_http_request(self.client, url="/api/prices/v1/dataextract/retail/deltas?nodeId=" + random.choice(
            retailPriceListNodelds) + "&updatedSince=" + updatedSince.strftime('%Y-%m-%dT%H:%M:%S.000Z'))

    @task(3)
    def price_wholesale_deltas(self):
        lib.get_http_request(self.client, url="/api/prices/v1/dataextract/wholesale/deltas?nodeId=" + random.choice(
            wholesaleNodelds) + "&updatedSince=" + updatedSince.strftime('%Y-%m-%dT%H:%M:%S.000Z'))

    @task(3)
    def price_minprice_deltas(self):
        lib.get_http_request(self.client, url="/api/prices/v1/dataextract/minPrice/deltas?nodeId=" + random.choice(
            minPriceNodelds) + "&updatedSince=" + updatedSince.strftime('%Y-%m-%dT%H:%M:%S.000Z'))


class DataextractUser(HttpLocust):
    task_set = DexTests
    # simulated user will wait between executing each task (in ms)
    min_wait = 15000
    max_wait = 29000
