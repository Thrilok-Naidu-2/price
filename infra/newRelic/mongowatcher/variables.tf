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
    filter_service = "app='price-i0020-mongowatcher-${var.env}' AND namespace_name='esi-${var.env}'"
}
