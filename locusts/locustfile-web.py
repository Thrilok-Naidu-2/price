from datetime import timedelta
import datetime
from locust import HttpLocust, TaskSet, task
import json, random
import common_lib as lib


retailPriceListNodelds = ["09"]
retailPriceListproductIds = []
retailPriceGln = ["5012068039552"]
wholesalePriceListNodeIds = ["48"]

startDate = datetime.date.today()
startDate = startDate.replace(year=startDate.year-1)
startDate = startDate + datetime.timedelta(days=-10)
endDate = startDate + datetime.timedelta(days=14)

updatedSince = datetime.datetime.now() + timedelta(days=-10)


class WebTests(TaskSet):
    def on_start(self):
        self.pricelist_listing()


    @task(4)
    def pricelist_listing(self):
        response = lib.get_http_request(self.client,
                                        url="/api/prices/v1/priceListByStartDate/PRICELIST/09?startDate=" + startDate.strftime('%Y-%m-%d') + "&endDate=" + endDate.strftime('%Y-%m-%d'), name="/api/prices/v1/priceListByStartDate/[level]/[nodeId]")
        if retailPriceListproductIds.__len__() is 0:
            parsed_response = json.loads(response.content)
            for i in range(len(parsed_response["content"])):
                retailPriceListproductIds.append(parsed_response["content"][i]["productId"])

    @task(5)
    def getprice_product_id(self):
        response = lib.get_http_request(self.client, url="/api/prices/v1/" + random.choice(
            retailPriceListproductIds), name="/api/prices/v1/[productId]")
        parsed_response = json.loads(response.content)

    @task(5)
    def getcurrentprice_product_id_and_nodeid(self):
        response = lib.get_http_request(self.client, url="/api/prices/v1/currentRetailPrice/" + random.choice(
            retailPriceListproductIds) + "/" + random.choice(
            retailPriceGln), name="/api/prices/v1/currentRetailPrice/[productId]/[nodeId]")
        parsed_response = json.loads(response.content)

    @task(4)
    def getprice_product_id_and_nodeid(self):
        response = lib.get_http_request(self.client, url="/api/prices/v1/retailPrice/" + random.choice(
            retailPriceListproductIds) + "/PRICELIST/" + random.choice(
            retailPriceListNodelds), name="/api/prices/v1/retailPrice/[level]/[nodeId]")
        parsed_response = json.loads(response.content)

    @task(5)
    def getprice_details_post_ids(self):
        lib.post_http_request(self.client, url="/api/prices/v1/retailPrice/PRICELIST/" + random.choice(
            retailPriceListNodelds), data=json.dumps({"productIds": retailPriceListproductIds}), name="/api/prices/v1/retailPrice/[level]/[nodeId]")

    @task(5)
        def get_wholesale_price_details_post_ids(self):
            lib.post_http_request(self.client, url="/api/prices/v1/wholesalePrice/PRICELIST/" + random.choice(
                wholesalePriceListNodeIds), data=json.dumps({"productIds": retailPriceListproductIds}), name="/api/prices/v1/wholesalePrice/[level]/[nodeId]")

    @task(10)
    def admin_label_get_ids(self):
        response = lib.get_http_request(self.client, url="/api/prices/v1/admin/" + random.choice(
            retailPriceListproductIds) , name="/api/prices/v1/admin/[productId]")
        parsed_response = json.loads(response.content)
        
    @task(10)	
    def admin_label_post_ids(self):	
        lib.post_http_request(self.client, url="/api/prices/v1/admin/labelType/" + random.choice(	
            retailPriceListproductIds), data=json.dumps({"labelType": "N"}) , name="/api/prices/v1/admin/labelType/[productId]")


class WebsiteUser(HttpLocust):
    task_set = WebTests
    # simulated user will wait between executing each task (in ms)
    min_wait = 1000
    max_wait = 1000
