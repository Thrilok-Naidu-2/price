from locust import HttpLocust, TaskSet, task
import json, random
import common_lib as lib

productIds = []
barcodes = []
strokeNumbers = []
productDescriptions = []
hierarchyLevel8Values = set()

class DexTests(TaskSet):

    @task(1)
    def product_supply_chain(self):
        lib.get_http_request(self.client, url="/api/products/v1/context/dataextract/supplyChainMethod")

    @task(1)
    def product_delivery_data(self):
        lib.get_http_request(self.client, url="/api/products/v1/context/dataextract/deliveryData")

class WebTests(TaskSet):

    def on_start(self):
        self.product_listing()

    @task(3)
    def product_listing(self):
        response = lib.get_http_request(self.client, url="/api/products/v1/listing")
        if productIds.__len__() is 0:
            parsed_response = json.loads(response.content)
            for i in range(parsed_response["products"]["listing"]["size"]):
                productIds.append(parsed_response["products"]["listing"]["content"][i]["productId"])
                productDescriptions.append(parsed_response["products"]["listing"]["content"][i]["productDescriptions"][0]["textDesc"])
                try:
                    barcodes.append(parsed_response["products"]["listing"]["content"][i]["barcodes"]["UPC"])
                except KeyError:
                    pass
                try:
                    strokeNumbers.append(parsed_response["products"]["listing"]["content"][i]["strokeNumber"])
                except KeyError:
                    pass

    @task(12)
    def product_details_id(self):
        response = lib.get_http_request(self.client, url="/api/products/v1/id/" + random.choice(productIds), name="/api/products/v1/id/[id]")
        parsed_response = json.loads(response.content)
        try:
            hierarchyLevel8Values.add(parsed_response["hierarchyLevel8"])
        except KeyError:
            pass

    @task(2)
    def bom_by_product_id(self):
        lib.get_http_request(self.client, url="/api/products/v1/bom/id/" + random.choice(productIds), name="/api/products/v1/bom/id/[id]")

    @task(2)
    def product_by_barcode(self):
        lib.get_http_request(self.client, url="/api/products/v1/details", params={"barcode": random.choice(barcodes)}, name="/api/products/v1/search?barcode=[barcode]")

    @task(7)
    def product_details_post_ids(self):
        lib.post_http_request(self.client, url="/api/products/v1/ids", data=json.dumps({"productId": productIds}))

    @task(9)
    def product_details_post_barcodes(self):
        lib.post_http_request(self.client, url="/api/products/v1/details/barcodes", data=json.dumps({"barcodes": barcodes}))

    @task(2)
    def product_details_post_items(self):
        lib.post_http_request(self.client, url="/api/products/v1/listing/items", data=json.dumps({"hierarchyLevel8": list(hierarchyLevel8Values)}))

    @task(2)
    def product_details_post_strokes(self):
        lib.post_http_request(self.client, url="/api/products/v1/listing/strokes", data=json.dumps({"strokeNumber": strokeNumbers}))

    @task(12)
    def product_search_name(self):
        lib.get_http_request(self.client, url="/api/products/v1/search", params={"productId": random.choice(productIds)}, name="/api/products/v1/search?productId=[productId]")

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