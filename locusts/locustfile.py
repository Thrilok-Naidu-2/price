from datetime import timedelta
import datetime
from locust import HttpLocust, TaskSet, task
import json, random
import common_lib as lib


retailPriceListNodelds = ["09"]
retailPriceListproductIds = []
startDate = datetime.date.today()
endDate = startDate + datetime.timedelta(days=14)

startDate = datetime.date.today()
startDate = startDate.replace(year=startDate.year-1)
startDate = startDate + datetime.timedelta(days=-10)
endDate = startDate + datetime.timedelta(days=14)

updatedSince = datetime.datetime.now() + timedelta(days=-10)


class WebTests(TaskSet):
    def on_start(self):
        self.pricelist_listing()


    @task(1)
    def pricelist_listing(self):
        response = lib.get_http_request(self.client,
                                        url="/api/prices/v1/priceListByStartDate/PRICELIST/09?startDate=" + startDate.strftime('%Y-%m-%d') + "&endDate=" + endDate.strftime('%Y-%m-%d'), name="/api/prices/v1/priceListByStartDate/[level]/[nodeId]")
        if retailPriceListproductIds.__len__() is 0:
            parsed_response = json.loads(response.content)
            for i in range(len(parsed_response["content"])):
                retailPriceListproductIds.append(parsed_response["content"][i]["productId"])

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

    @task(1)
    def getprice_details_post_ids(self):
        lib.post_http_request(self.client, url="/api/prices/v1/retailPrice/PRICELIST/" + random.choice(
            retailPriceListNodelds), data=json.dumps({"productIds": retailPriceListproductIds}), name="/api/prices/v1/retailPrice/[level]/[nodeId]")

    @task(3)
    def admin_label_get_ids(self):
        response = lib.get_http_request(self.client, url="/api/prices/v1/admin/" + random.choice(
            retailPriceListproductIds) , name="/api/prices/v1/admin/[productId]")
        parsed_response = json.loads(response.content)
    
    @task(1)
    def admin_label_post_ids(self):
        lib.post_http_request(self.client, url="/api/prices/v1/admin/labelType/" + random.choice(
            retailPriceListproductIds), data=json.dumps({"labelType": "N"}) , name="/api/prices/v1/admin/labelType/[productId]")
    
		
    @task(3)
    def price_retail(self):
        lib.get_http_request(self.client,
                             url="/api/prices/v1/dataextract/retail?nodeId=" + random.choice(retailPriceListNodelds), name="/api/prices/v1/dataextract/retail")

    @task(3)
    def price_retail_deltas(self):
        lib.get_http_request(self.client, url="/api/prices/v1/dataextract/retail/deltas?nodeId=" + random.choice(
            retailPriceListNodelds) + "&updatedSince=" + updatedSince.strftime('%Y-%m-%dT%H:%M:%S.000Z'), name="/api/prices/v1/dataextract/retail/deltas")
  			
           			

  


class WebsiteUser(HttpLocust):
    task_set = WebTests
    # simulated user will wait between executing each task (in ms)
    min_wait = 3000
    max_wait = 5000
