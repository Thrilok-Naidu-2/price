# Configure terraform
terraform {

  required_providers {
    newrelic = {
      source = "newrelic/newrelic"
      version = "2.21.1"
    }
    pagerduty = {
      source  = "PagerDuty/pagerduty"
      version = "1.9.6"
    }
  }
}

provider "pagerduty" {
}
