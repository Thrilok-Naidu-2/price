# List required Alerts->conditions/widgets
locals {

  alerts = {
    "ERROR at event-generator-all" = {
      title = "ERROR at event-generator-all"
      query = "FROM Log SELECT count(*) where ${local.filter_service} AND level='ERROR' SINCE 1 day ago TIMESERIES"
      channels = {
        prod = "jira"
      }
    }

  }

}
