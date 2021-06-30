data "pagerduty_vendor" "newrelic" {
  name = "New Relic"
}

resource "pagerduty_service_integration" "newrelic-web" {
  name    = "Price WebService New Relic Channel"
  service = pagerduty_service.price-web.id
  vendor  = data.pagerduty_vendor.newrelic.id
}

resource "pagerduty_service_integration" "newrelic-ext" {
  name    = "Price Extractor New Relic Channel"
  service = pagerduty_service.price-ext.id
  vendor  = data.pagerduty_vendor.newrelic.id
}

resource "pagerduty_service_integration" "newrelic-dex" {
  name    = "Price DataExtract New Relic Channel"
  service = pagerduty_service.price-dex.id
  vendor  = data.pagerduty_vendor.newrelic.id
}

resource "pagerduty_service_integration" "newrelic-jms" {
  name    = "Price JMSBridge New Relic Channel"
  service = pagerduty_service.price-jms.id
  vendor  = data.pagerduty_vendor.newrelic.id
}

resource "pagerduty_service_integration" "newrelic-extractor-average-price-event" {
  name    = "Price Extractor-average-price-event New Relic Channel"
  service = pagerduty_service.price-extractor-average-price-event.id
  vendor  = data.pagerduty_vendor.newrelic.id
}
