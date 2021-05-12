# Creating alerts
module "alerts" {
  source = "../modules/alerts"
  service = var.service
  application = var.application
  env = var.env
  alerts = local.alerts
  jiraAuth = var.jiraAuth
}

# Creating dashboards
module "dashboard" {
  source = "../modules/dashboard"
  service = var.service
  application = var.application
  env = var.env
  dashboard = local.dashboard
}
