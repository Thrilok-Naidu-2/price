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

locals {
    filter_service = "app='price-dataextract-service-aop' AND namespace_name='esi-${var.env}'"
    filter_child_pod = "pod_name like '%price-${var.application}%' AND namespace_name='esi-${var.env}'"
    filter_replicaset = "replicasetName='price-service-dataextract' AND namespace_name='esi-${var.env}'"

}
