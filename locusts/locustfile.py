from locust import HttpLocust, TaskSet, task
import json, random
import common_lib as lib

retailPriceListNodelds = ["05"]
retailStoreNodelds = ["1889"]
wholesaleNodelds = ["88"]
minPriceNodelds = ["A9"]
retailPriceListproductIds = []
retailStoreproductIds = []
minPriceproductIds = []
wholesaleProductId = "000000000060160591"


class DexTests(TaskSet):
    @task(1)
    def price_retail(self):
        lib.get_http_request(self.client,
                             url="/api/prices/v1/dataextract/retail?nodeId=" + random.choice(retailPriceListNodelds))

    @task(1)
    def price_wholesale(self):
        lib.get_http_request(self.client,
                             url="/api/prices/v1/dataextract/wholesale?nodeId=" + random.choice(wholesaleNodelds))

    @task(1)
    def price_minprice(self):
        lib.get_http_request(self.client,
                             url="/api/prices/v1/dataextract/minPrice?nodeId=" + random.choice(minPriceNodelds))

    @task(1)
    def price_retail_deltas(self):
        lib.get_http_request(self.client, url="/api/prices/v1/dataextract/retail/deltas?nodeId=" + random.choice(
            retailPriceListNodelds) + "&updatedSince=2017-11-08T16:39:45Z")

    @task(1)
    def price_wholesale_deltas(self):
        lib.get_http_request(self.client, url="/api/prices/v1/dataextract/wholesale/deltas?nodeId=" + random.choice(
            wholesaleNodelds) + "&updatedSince=2017-11-08T16:39:45Z")

    @task(1)
    def price_minprice_deltas(self):
        lib.get_http_request(self.client, url="/api/prices/v1/dataextract/minPrice/deltas?nodeId=" + random.choice(
            minPriceNodelds) + "&updatedSince=2017-11-08T16:39:45Z")


class WebTests(TaskSet):
    def on_start(self):
        self.pricelist_listing()
        self.store_listing()
        self.minprice_listing()

    @task(1)
    def pricelist_listing(self):
        response = lib.get_http_request(self.client,
                                        url="/api/prices/v1/priceListByStartDate/PRICELIST/05?startDate=2012-11-08&endDate=2018-11-08")
        print("*****Response****" + str(response.content))
        if retailPriceListproductIds.__len__() is 0:
            parsed_response = json.loads(response.content)
            for i in range(len(parsed_response["content"])):
                retailPriceListproductIds.append(parsed_response["content"][i]["productId"])
                print("****PriceList productIds*****" + retailPriceListproductIds[i])

    @task(2)
    def store_listing(self):
        response = lib.get_http_request(self.client,
                                        url="/api/prices/v1/priceListByStartDate/STORE/1889?startDate=2012-11-08&endDate=2018-11-08")
        if retailStoreproductIds.__len__() is 0:
            parsed_response = json.loads(response.content)
            for i in range(len(parsed_response["content"])):
                retailStoreproductIds.append(parsed_response["content"][i]["productId"])
                print("****Store productIds*****" + retailStoreproductIds[i])

    @task(3)
    def minprice_listing(self):
        response = lib.get_http_request(self.client,
                                        url="/api/prices/v1/priceListByStartDate/PRICELIST/A9?startDate=2012-11-08&endDate=2018-11-08")
        if minPriceproductIds.__len__() is 0:
            parsed_response = json.loads(response.content)
            for i in range(len(parsed_response["content"])):
                minPriceproductIds.append(parsed_response["content"][i]["productId"])
                print("****minPrice productIds*****" + minPriceproductIds[i])

    @task(4)
    def price_retail_priceList(self):
        response = lib.get_http_request(self.client, url="/api/prices/v1/" + random.choice(
            retailPriceListproductIds), name="/api/prices/v1/[productId]")
        parsed_response = json.loads(response.content)

    @task(5)
    def price_retail_(self):
        response = lib.get_http_request(self.client, url="/api/prices/v1/retailPrice/" + random.choice(
            retailPriceListproductIds) + "/PRICELIST/" + random.choice(
            retailPriceListNodelds), name="/api/prices/v1/retailPrice/[level]/[nodeId]")
        parsed_response = json.loads(response.content)

    # Need to fix a bug in currentRetailPrice. If the price in the current date is empty, an internal server error is occurring.

    # @task(7)
    # def price_retail_current(self):
    #     response = lib.get_http_request(self.client, url="/api/prices/v1/currentRetailPrice/" + random.choice(
    #         retailStoreproductIds) + "/" + random.choice(
    #         retailStoreNodelds), name="/api/prices/v1/currentRetailPrice/[productId]/[nodeId]")
    #     parsed_response = json.loads(response.content)

    @task(6)
    def product_details_post_ids(self):
        lib.post_http_request(self.client, url="/api/prices/v1/retailPrice/PRICELIST/" + random.choice(
            retailPriceListNodelds), data=json.dumps({"productIds": retailPriceListproductIds}))

    @task(8)
    def price_minprice_(self):
        response = lib.get_http_request(self.client, url="/api/prices/v1/minPrice/" + random.choice(
            minPriceproductIds) + "/PRICELIST/" + random.choice(
            minPriceNodelds), name="/api/prices/v1/minPrice/[productId]/[level]/[nodeId]")
        parsed_response = json.loads(response.content)

    @task(9)
    def price_retail_(self):
        response = lib.get_http_request(self.client, url="/api/prices/v1/wholesalePrice/" +
            wholesaleProductId + "/PRICELIST/" + random.choice(
            wholesaleNodelds), name="/api/prices/v1/wholesalePrice/[productId]/[level]/[nodeId]")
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
