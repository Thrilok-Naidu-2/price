variable "service"{
    type = string
    default = "price-service"
}

variable "application"{
    type = string
    default = "dataextract"
}

variable "env"{
    type = string
}

variable "jiraAuth" {
    type = string
    sensitive   = true
}

locals {
    filter_service = "app='${var.service}-${var.application}-aop' AND namespace_name='esi-${var.env}'"
}
