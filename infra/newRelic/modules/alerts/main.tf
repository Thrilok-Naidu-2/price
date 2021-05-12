data "pagerduty_vendor" "newrelic" {
  name = "New Relic"
}

data "pagerduty_service" "pagerduty" {
  name = join(" " , ["ES",title(split("-",var.service)[0]),title(var.application),"Service"])
}

resource "pagerduty_service_integration" "pagerduty-newrelic-integration" {
  name = join(" " , [title(split("-",var.service)[0]),title(var.application),"New Relic Channel"])
  service = data.pagerduty_service.pagerduty.id
  vendor  = data.pagerduty_vendor.newrelic.id
}

# Creating PagerDuty channel for the application
resource "newrelic_alert_channel" "newrelic_pagerduty_channel" {
  name = " pagerduty channel for ${var.service}-${var.application}-${var.env}"
  type = "pagerduty"

  # Configuration PagerDuty key for the service
  config {
    service_key = pagerduty_service_integration.pagerduty-newrelic-integration.integration_key
  }
}

# Creating PagerDuty policy
resource "newrelic_alert_policy" "newrelic_pagerduty_policy" {
  name = " pagerduty policy for ${var.service}-${var.application}-${var.env}"
  incident_preference = "PER_CONDITION"

  # Add the provisioned channels to the policy.
  channel_ids = [
    newrelic_alert_channel.newrelic_pagerduty_channel.id
  ]
}

# Template for Alert condition
resource "newrelic_nrql_alert_condition" "alert" {
  for_each = var.alerts
  policy_id                    = newrelic_alert_policy.newrelic_pagerduty_policy.id
  type                         = try( each.value.type, "static")
  name                         = try( each.value.name, each.key)
  description                  = try( each.value.title, "Alert from ${var.service} ${var.application} in ${var.env}")
  enabled                      = try( each.value.enabled, true)
  violation_time_limit_seconds         = try( each.value.violation_time_limit, 3600)
  value_function               = try( each.value.value_function,"single_value")

  fill_option          = try( each.value.fill_option, "static")
  fill_value           = try( each.value.fill_value, 1.0)

  aggregation_window             = try( each.value.aggregation_window, 60)
  expiration_duration            = try( each.value.expiration_duration, 120)
  open_violation_on_expiration   = try( each.value.open_violation_on_expiration, false)
  close_violations_on_expiration = try( each.value.close_violations_on_expiration, var.env=="prod"?true:false)

  nrql {
    query             = split("SINCE" , each.value.query)[0]
    evaluation_offset = try( each.value.evaluation_offset, 1)
  }

  dynamic "critical" {
    for_each = try( each.value.severity=="critical"?{threshold=1}:{threshold=100000}, var.env=="prod"?{threshold=1}:{threshold=100000})
    iterator = severity
    content {
      operator              = try( each.value.operator, "above")
      threshold             = try( each.value.threshold, severity.value)
      threshold_duration    = try( each.value.threshold_duration, 60)
      threshold_occurrences = try( each.value.threshold_occurrences, "at_least_once")
    }
  }

  dynamic "warning" {
    for_each = try( each.value.severity!="critical"?{threshold=1}:{}, var.env!="prod"?{threshold=1}:{})
    iterator = severity
    content {
      operator = try( each.value.operator, "above")
      threshold = try( each.value.threshold, severity.value)
      threshold_duration = try( each.value.threshold_duration, 60)
      threshold_occurrences = try( each.value.threshold_occurrences, "at_least_once")
    }
  }

}