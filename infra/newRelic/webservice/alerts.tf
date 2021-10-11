locals {

  alerts = {

    "Alert for 50x" = {
      title = "Alert for 50x"
      query = "FROM Log SELECT count(*) WHERE ${local.filter_service} AND (status_code=500 OR status_code=502 OR status_code=503 OR status_code=504) SINCE 1 week ago FACET status_code"
      threshold = 10
      threshold_duration = 120
    }
    "ERROR at webservice" = {
      title = "ERROR at webservice"
      query = "FROM Log SELECT count(*) WHERE ${local.filter_service} AND level='ERROR' AND message != 'Unexpected error occurred in scheduled task' SINCE 1 week ago TIMESERIES"
    }

  }

}
