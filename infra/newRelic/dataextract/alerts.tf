# List required Alerts->conditions/widgets
locals {

  alerts = {

    "Dataextract upload failed" = {
      title = "Dataextract upload failed"
      widget_type = "widget_line"
      query = "FROM Log SELECT count(*) where ${local.filter_service} AND (message LIKE '%Exception while uploading the json file%' OR message LIKE '%Exception while uploading the zipped json file%') SINCE 1 day ago TIMESERIES"
    }
    "ERROR at Dataextract" = {
      title = "ERROR at Dataextract"
      query = "FROM Log SELECT count(*) where ${local.filter_service} AND level='ERROR' AND message NOT LIKE '%restarting%' AND message NOT LIKE '%API Exception%' AND stack_trace NOT LIKE '%HttpRequestMethodNotSupportedException%' SINCE 1 day ago TIMESERIES"
    }
    "RESTART at Dataextract" = {
      title = "RESTART at Dataextract"
      query = "FROM Log SELECT count(*) where ${local.filter_service} AND level='ERROR' AND message LIKE '%restarting%' SINCE 1 day ago TIMESERIES"
      threshold = 2
      threshold_duration = 600
    }
    "APIException at Dataextract" = {
      title = "APIException at Dataextract"
      query = "FROM Log SELECT count(*) where ${local.filter_service} AND level='ERROR' AND message LIKE '%API Exception%' SINCE 1 day ago TIMESERIES"
      threshold = 1
      threshold_duration = 600
    }
    "Low replicas for Dataextract" = {
      title = "Low replicas for Dataextract"
      query = "FROM K8sReplicasetSample SELECT Latest(podsDesired)-Latest(podsReady) where ${local.filter_replicaset} SINCE 1 day ago TIMESERIES"
      threshold = 1
      threshold_duration = 120
    }
  }

}
