terraform {
  required_version = ">= 0.12"
  backend "azurerm" {
    resource_group_name  = "esPagerDutyTStates01"
    storage_account_name = "espdterraformstates"
    container_name       = "tstates"
    key                  = "price"
  }

  required_providers {
    pagerduty = {
      source  = "PagerDuty/pagerduty"
      version = "1.9.6"
    }
    github = {
      source  = "integrations/github"
      version = "4.5.0"
    }
    azurerm = {
      source  = "hashicorp/azurerm"
      version = "2.56.0"
    }
    newrelic = {
      source  = "newrelic/newrelic"
      version = "~> 2.9.0"
    }
  }
}

provider "pagerduty" {
}

provider "newrelic" {
  account_id = "2990960"
  region     = "EU"
}
