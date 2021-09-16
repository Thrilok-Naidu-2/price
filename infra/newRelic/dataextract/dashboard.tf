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
    "Status" = [
      {
        title = "Child pods"
        widget_type = "widget_table"
        query = "FROM Log SELECT max(timestamp) where ${local.filter_child_pod} FACET pod_name SINCE 1 day ago "
        column = 1
        row = 1
        widget_height = 5
        widget_width = 6
      },
      {
        title = "Endpoint"
        widget_type = "widget_line"
        query = "FROM Log SELECT count(message) where ${local.filter_child_pod} and message like '%Request URL%' FACET message since 1 week ago TIMESERIES"
        column = 7
        row = 1
        widget_height = 3
        widget_width = 6
      },
      {
        title = "Endpoint"
        widget_type = "widget_pie"
        query = "FROM Log SELECT count(message) where ${local.filter_child_pod} and message like '%Request URL%' FACET message since 1 week ago "
        column = 7
        row = 4
        widget_height = 2
        widget_width = 6
      },
      {
        title = "Links to blob"
        widget_type = "widget_table"
        query = "FROM Log SELECT uniques(message) where ${local.filter_child_pod} and message like '%URI%' since 1 week ago "
        column = 1
        row = 6
        widget_height = 3
        widget_width = 9
      },
      {
        title = "Logging of Child Pod creation message"
        widget_type = "widget_line"
        query = "FROM Log SELECT count(*) WHERE ${local.filter_service} AND message like '%podName:%' SINCE 1 day ago facet message TIMESERIES"
        column = 10
        row = 6
        widget_height = 3
        widget_width = 3
      },
      {
        title = "Zip extraction upload started"
        widget_type = "widget_line"
        query = "FROM Log SELECT count(message) where ${local.filter_child_pod} and message like '%Zip extraction upload started%' FACET message since 1 week ago TIMESERIES "
        column = 1
        row = 14
        widget_height = 3
        widget_width = 3
      },
      {
        title = "Before upload file content"
        widget_type = "widget_line"
        query = "FROM Log SELECT count(message) where ${local.filter_child_pod} and message like '%before upload file content length%' FACET message since 1 week ago TIMESERIES "
        column = 4
        row = 14
        widget_height = 3
        widget_width = 3
      },
      {
        title = "After upload file content"
        widget_type = "widget_line"
        query = "FROM Log SELECT count(message) where ${local.filter_child_pod} and message like '%After upload file content length%' FACET message since 1 week ago TIMESERIES "
        column = 7
        row = 14
        widget_height = 3
        widget_width = 3
      },
      {
        title = "Zip extract upload finished"
        widget_type = "widget_line"
        query = "FROM Log SELECT count(message) where ${local.filter_child_pod} and message like '%Zip extract upload finished%' FACET message since 1 week ago TIMESERIES"
        column = 10
        row = 14
        widget_height = 3
        widget_width = 3
      },
      {
        title = "Full extract upload finished"
        widget_type = "widget_line"
        query = "FROM Log SELECT count(message) where ${local.filter_child_pod} and message like '%Full extract upload finished%' FACET message since 1 week ago TIMESERIES "
        column = 1
        row = 17
        widget_height = 3
        widget_width = 3
      },
      {
        title = "Sending completion event"
        widget_type = "widget_line"
        query = "FROM Log SELECT count(message) where ${local.filter_child_pod} and message like '%Sending completion event%' FACET message since 1 week ago TIMESERIES "
        column = 4
        row = 17
        widget_height = 3
        widget_width = 3
      },
      {
        title = "Extraction upload finished"
        widget_type = "widget_line"
        query = "FROM Log SELECT count(message) where ${local.filter_child_pod} and message like '%Extraction upload finished%' FACET message since 1 week ago TIMESERIES "
        column = 7
        row = 17
        widget_height = 3
        widget_width = 3
      },
      {
        title = "Started DataExtractApplication"
        widget_type = "widget_line"
        query = "FROM Log SELECT count(message) where ${local.filter_child_pod} and message like '%Started DataExtractApplication%' FACET message since 1 week ago TIMESERIES "
        column = 10
        row = 17
        widget_height = 3
        widget_width = 3
      },
      {
        title = "Extraction upload started"
        widget_type = "widget_line"
        query = "FROM Log SELECT count(message) where ${local.filter_child_pod} and message like '%Extraction upload started%' and message not like '%zip extraction%' FACET message since 1 week ago TIMESERIES "
        column = 1
        row = 20
        widget_height = 3
        widget_width = 3
      },
      {
        title = "Database Streaming Started"
        widget_type = "widget_line"
        query = "FROM Log SELECT count(message) where ${local.filter_child_pod} and message like '%Database Streaming Started%' FACET message since 1 week ago TIMESERIES "
        column = 4
        row = 20
        widget_height = 3
        widget_width = 3
      },
      {
        title = "Extraction Streaming started"
        widget_type = "widget_line"
        query = "FROM Log SELECT count(message) where ${local.filter_child_pod} and message like '%Extraction Streaming started%' FACET message since 1 week ago TIMESERIES "
        column = 7
        row = 20
        widget_height = 3
        widget_width = 3
      },
      {
        title = "Error Thrown in Event Hub connection aborted"
        widget_type = "widget_line"
        query = "FROM Log SELECT count(message) where ${local.filter_child_pod} and message like '%Error Thrown in Event Hub connection aborted%' FACET message since 1 week ago TIMESERIES "
        column = 10
        row = 20
        widget_height = 3
        widget_width = 3
      }
    ]
  }

}
