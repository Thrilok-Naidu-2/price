from datetime import timedelta
import datetime
from locust import HttpLocust, TaskSet, task
import json, random
import common_lib as lib


retailPriceListNodelds = ["09"]
retailStoreNodelds = ["5012068054616"]
wholesaleNodelds = ["88"]
minPriceNodelds = ["A9"]
retailPriceListproductIds = []
retailStoreproductIds = []
minPriceproductIds = []
wholesaleProductId = "000000000060160591"
updatedSince = datetime.datetime.now() + timedelta(days=-10)
startDate = datetime.date.today()
endDate = startDate + datetime.timedelta(days=14)

startDate = datetime.date.today()
startDate = startDate.replace(year=startDate.year-1,month=startDate.month-10)
startDate = startDate + datetime.timedelta(days=-10)
endDate = startDate + datetime.timedelta(days=14)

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


class WebTests(TaskSet):
    def on_start(self):
        self.pricelist_listing()
        self.store_listing()
        self.minprice_listing()

    @task(1)
    def get_last_updated_price(self):
        response = lib.get_http_request(self.client, url="/api/prices/v1/priceListByLastUpdatedDate",
                                        name="/api/prices/v1/priceListByLastUpdatedDate")
        if response.content is not None:
            parsed_response = json.loads(response.content)

    @task(1)
    def pricelist_listing(self):
        response = lib.get_http_request(self.client,
                                        url="/api/prices/v1/priceListByStartDate/PRICELIST/09?startDate=" + startDate.strftime('%Y-%m-%d') + "&endDate=" + endDate.strftime('%Y-%m-%d'))
        if retailPriceListproductIds.__len__() is 0:
            parsed_response = json.loads(response.content)
            for i in range(len(parsed_response["content"])):
                retailPriceListproductIds.append(parsed_response["content"][i]["productId"])

    @task(2)
    def store_listing(self):
        response = lib.get_http_request(self.client,
                                        url="/api/prices/v1/priceListByStartDate/STORE/5012068054616?startDate=" + startDate.strftime('%Y-%m-%d') + "&endDate=" + endDate.strftime('%Y-%m-%d'))
        if retailStoreproductIds.__len__() is 0:
            parsed_response = json.loads(response.content)
            for i in range(len(parsed_response["content"])):
                retailStoreproductIds.append(parsed_response["content"][i]["productId"])

    @task(2)
    def minprice_listing(self):
        response = lib.get_http_request(self.client,
                                        url="/api/prices/v1/priceListByStartDate/PRICELIST/A9?startDate=" + startDate.strftime('%Y-%m-%d') + "&endDate=" + endDate.strftime('%Y-%m-%d'))
        if minPriceproductIds.__len__() is 0:
            parsed_response = json.loads(response.content)
            for i in range(len(parsed_response["content"])):
                minPriceproductIds.append(parsed_response["content"][i]["productId"])

    @task(2)
    def getprice_product_id(self):
        response = lib.get_http_request(self.client, url="/api/prices/v1/" + random.choice(
            retailPriceListproductIds), name="/api/prices/v1/[productId]")
        parsed_response = json.loads(response.content)

    @task(3)
    def getprice_product_id_and_nodeid(self):
        response = lib.get_http_request(self.client, url="/api/prices/v1/retailPrice/" + random.choice(
            retailPriceListproductIds) + "/PRICELIST/" + random.choice(
            retailPriceListNodelds), name="/api/prices/v1/retailPrice/[level]/[nodeId]")
        parsed_response = json.loads(response.content)

    @task(3)
    def get_current_retail_price(self):
        response = lib.get_http_request(self.client, url="/api/prices/v1/currentRetailPrice/" + random.choice(
            retailStoreproductIds) + "/" + random.choice(
            retailStoreNodelds) + "?date=" + startDate.strftime('%Y-%m-%d'), name="/api/prices/v1/currentRetailPrice/[productId]/[nodeId]")
        parsed_response = json.loads(response.content)

    @task(3)
    def getprice_details_post_ids(self):
        lib.post_http_request(self.client, url="/api/prices/v1/retailPrice/PRICELIST/" + random.choice(
            retailPriceListNodelds), data=json.dumps({"productIds": retailPriceListproductIds}))

    @task(3)
    def get_min_price(self):
        response = lib.get_http_request(self.client, url="/api/prices/v1/minPrice/" + random.choice(
            minPriceproductIds) + "/PRICELIST/" + random.choice(
            minPriceNodelds), name="/api/prices/v1/minPrice/[productId]/[level]/[nodeId]")
        if response.content is not None:
            parsed_response = json.loads(response.content)

    @task(3)
    def get_wholesale_price(self):
        response = lib.get_http_request(self.client, url="/api/prices/v1/wholesalePrice/" +
                                                         wholesaleProductId + "/PRICELIST/" + random.choice(
            wholesaleNodelds), name="/api/prices/v1/wholesalePrice/[productId]/[level]/[nodeId]")
        if response.content is not None:
            parsed_response = json.loads(response.content)




class WebsiteUser(HttpLocust):
    task_set = WebTests
    # simulated user will wait between executing each task (in ms)
    min_wait = 3000
    max_wait = 5000


class DataextractUser(HttpLocust):
    task_set = DexTests
    # simulated user will wait between executing each task (in ms)
    min_wait = 15000
    max_wait = 29000
