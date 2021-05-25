data "pagerduty_vendor" "newrelic" {
  count   = var.env=="prod"? 1 : 0
  name    = "New Relic"
}

data "pagerduty_service" "pagerduty" {
  count   = var.env=="prod"? 1 : 0
  name    = join(" " , ["ES",title(split("-",var.service)[0]),title(var.application),"Service"])
}

# Creating new relic integration key in pagerduty
resource "pagerduty_service_integration" "pagerduty-newrelic-integration" {
  count   = var.env=="prod"? 1 : 0
  name    = join(" " , [title(split("-",var.service)[0]),title(var.application),"New Relic Channel"])
  service = data.pagerduty_service.pagerduty[0].id
  vendor  = data.pagerduty_vendor.newrelic[0].id
}

# Creating PagerDuty channel for the application in new relic
resource "newrelic_alert_channel" "newrelic_pagerduty_channel" {
  count   = var.env=="prod"? 1 : 0
  name    = "Pagerduty Channel for ${var.service} ${var.application} in ${var.env}"
  type    = "pagerduty"

  # Configuration PagerDuty key for the service
  config {
    service_key = pagerduty_service_integration.pagerduty-newrelic-integration[0].integration_key
  }
}

# Creating Jira channel for the application in new relic
resource "newrelic_alert_channel" "newrelic_jira_channel" {
  count = var.env=="stage"? 1 : 0
  name   = "Jira Channel for ${var.service} ${var.application} in ${var.env}"
  type   = "webhook"

  # Configuration Jira api call
  config {
    base_url       = "https://jira.marksandspencer.app/rest/api/2/issue"
    payload_type   = "application/json"
    headers        = { Authorization = var.jiraAuth }
    payload_string = <<EOF
{"fields": {"project": {"key": "ESS"},"summary": "Issue in ${var.service} ${var.application} in ${var.env}","description": "$CONDITION_NAME \n $INCIDENT_URL","issuetype": {"name": "Issue"}}}
EOF
  }
}

# Creating new relic policy
resource "newrelic_alert_policy" "newrelic_policy" {
  name                = "Policy for ${var.service} ${var.application} in ${var.env}"
  incident_preference = "PER_CONDITION"

  # Add the provisioned channels to the policy.
  channel_ids = flatten([
  var.env=="prod"?[newrelic_alert_channel.newrelic_pagerduty_channel[0].id]:[],
  var.env=="stage"?[newrelic_alert_channel.newrelic_jira_channel[0].id]:[]
  ])
}

# Template for Alert condition
resource "newrelic_nrql_alert_condition" "alert" {
  for_each = var.alerts
  policy_id                      = newrelic_alert_policy.newrelic_policy.id
  type                           = try( each.value.type, "static")
  name                           = try( each.value.name, each.key)
  description                    = try( each.value.title, "Alert from ${var.service} ${var.application} in ${var.env}")
  enabled                        = try( each.value.enabled, true)
  violation_time_limit_seconds   = try( each.value.violation_time_limit, 3600)
  value_function                 = try( each.value.value_function,"single_value")

  fill_option                    = try( each.value.fill_option, "static")
  fill_value                     = try( each.value.fill_value, 1.0)

  aggregation_window             = try( each.value.aggregation_window, 60)
  expiration_duration            = try( each.value.expiration_duration, 120)
  open_violation_on_expiration   = try( each.value.open_violation_on_expiration, false)
  close_violations_on_expiration = try( each.value.close_violations_on_expiration, false)

  nrql {
    query                        = split("SINCE" , each.value.query)[0]
    evaluation_offset            = try( each.value.evaluation_offset, 1)
  }

  critical {
    operator                     = try( each.value.operator, "above")
    threshold                    = try( each.value.threshold, 0)
    threshold_duration           = try( each.value.threshold_duration, 60)
    threshold_occurrences        = try( each.value.threshold_occurrences, "at_least_once")
  }

}
