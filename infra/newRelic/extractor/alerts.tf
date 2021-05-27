# List required Alerts->conditions/widgets
locals {

  alerts = {


    "ERROR at Extractor" = {
      title = "ERROR at Extractor"
      widget_type = "widget_line"
      query = "query = "FROM Log SELECT count(*) WHERE ${local.filter_service} AND level='ERROR' SINCE 1 day ago TIMESERIES"
    }


  }

}
