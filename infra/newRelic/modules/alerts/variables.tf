variable "service"{
    type = string
}

variable "application"{
    type = string
}

variable "env"{
    type = string
}

variable "jiraAuth" {
    type = string
    sensitive   = true
}

variable "alerts"{
    type = any
}

locals {

    defaultChannels = {
        dev = ""
        stage = "jira"
        prod = "pagerDuty"
    }

    emailChannels     = {for k,v in var.alerts: k=>try(v.channels[var.env],local.defaultChannels[var.env]) if length(regexall("[@]+",try(v.channels[var.env],local.defaultChannels[var.env])))>0}
    jiraChannels      = {for k,v in var.alerts: k=>try(v.channels[var.env],local.defaultChannels[var.env]) if try(v.channels[var.env],try(v.channels,local.defaultChannels[var.env]))=="jira"}
    pagerDutyChannels = {for k,v in var.alerts: k=>try(v.channels[var.env],local.defaultChannels[var.env]) if try(v.channels[var.env],try(v.channels,local.defaultChannels[var.env]))=="pagerDuty"}

    uniqueEmailChannels = distinct([for k,v in local.emailChannels: v])
    alertsToEmailChannels = {for k,v in var.alerts: k=>try(index(local.uniqueEmailChannels,v.channels[var.env]),"") if length(regexall("[@]+",try(v.channels[var.env],"")))>0}
}