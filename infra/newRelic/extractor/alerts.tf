# List required Alerts->conditions/widgets
locals {

  alerts = {

    "Missing Price Info" = {
      title = "Missing Price Info"
      widget_type = "widget_line"
      query = "FROM Log SELECT count(*) WHERE ${local.filter_service} AND level='WARN' AND message LIKE '%Failing attribute%' SINCE 1 day ago TIMESERIES"
    }
    "ERROR at Extractor" = {
      title = "ERROR at Extractor"
      widget_type = "widget_line"
      query = "FROM Log SELECT ${local.filter_service} AND count(*) WHERE level='ERROR' SINCE 1 day ago TIMESERIES"
    }

  }

}
