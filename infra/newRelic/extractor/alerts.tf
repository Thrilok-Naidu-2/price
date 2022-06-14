# List required Alerts->conditions/widgets
locals {

  alerts = {

  "Missing Price Info" = {
      title = "Missing Price Info"
      widget_type = "widget_line"
      query = "FROM Log SELECT count(*) WHERE ${local.filter_service} AND level='WARN' AND message LIKE '%Failing attribute%' SINCE 1 day ago TIMESERIES"
      channels = {
        prod = "jira"
      }
    }

    "ERROR at Extractor" = {
      title = "ERROR at Extractor"
      widget_type = "widget_line"
      query = "FROM Log SELECT count(*) WHERE ${local.filter_service} AND level='ERROR' SINCE 1 day ago TIMESERIES"
      channels = {
        prod = "grp-esdataservcies@mnscorp.onmicrosoft.com"
      }
    }

    "Promotion without promotion Id" = {
      title = "Promotion sent without promotion Id"
      widget_type = "widget_line"
      query = "FROM Log SELECT count(message) WHERE ${local.filter_service} AND container_name NOT LIKE '%parallel%' AND level='WARN' AND message LIKE '%Product:%has a promotion without promotion ID for node ID%' facet message SINCE 1 day ago TIMESERIES"
      description = "No Promotion Id in I0020"
      channels = {
        prod = "grp-esdataservcies@mnscorp.onmicrosoft.com"
      }
    }


  }

}
