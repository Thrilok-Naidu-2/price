# List dashboard->page->widgets
locals {

  dashboard = {
    "Metrics" = [
      {
        title = "Logs from ${var.env}"
        widget_type = "widget_line"
        query = "FROM Log SELECT count(*) WHERE ${local.filter_service} SINCE 1 day ago TIMESERIES"
      }
    ]
    "Alerts" = values(local.alerts)
  }

}
