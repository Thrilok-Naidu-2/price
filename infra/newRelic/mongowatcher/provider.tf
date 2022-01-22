# Configure terraform
terraform {

  backend "azurerm" {
    resource_group_name  = "esNewRelicTStates01"
    storage_account_name = "esnrterraformstates"
    container_name       = "tstates"
  }

  required_providers {
    newrelic = {
      source = "newrelic/newrelic"
      version = "2.21.1"
    }
    azurerm = {
      source  = "hashicorp/azurerm"
      version = "2.56.0"
    }
  }
}

# Configure the New Relic provider
provider "newrelic" {
  region = "US"
}
