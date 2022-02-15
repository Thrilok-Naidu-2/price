
data "pagerduty_escalation_policy" "escalation_policy" {
  name = "ES Escalation Policy"
}

resource "pagerduty_service" "price-web" {
  name                    = var.price-web-service
  description             = "A restful web app written in Spring Boot for exposing price domain and deployed in k8s"
  acknowledgement_timeout = 400
  escalation_policy       = data.pagerduty_escalation_policy.escalation_policy.id
  alert_creation          = "create_alerts_and_incidents"
  alert_grouping          = "time"
  alert_grouping_timeout  = 10
  incident_urgency_rule {
    type    = "constant"
    urgency = "severity_based"
  }
}

resource "pagerduty_service" "price-dex" {
  name                    = var.price-dex-service
  description             = "A restful web app for price domain deployed in k8s to push filtered database dumps to blobstorage"
  acknowledgement_timeout = 600
  escalation_policy       = data.pagerduty_escalation_policy.escalation_policy.id
  alert_creation          = "create_alerts_and_incidents"
  alert_grouping          = "time"
  alert_grouping_timeout  = 10
  incident_urgency_rule {
    type    = "constant"
    urgency = "severity_based"
  }
}


resource "pagerduty_service" "price-ext" {
  name                    = var.price-ext-service
  description             = "A Spring Boot Kafka consumer to enrich and transform price domain data from SAP with MongoAtlas as backend. Deployed in k8s"
  acknowledgement_timeout = 600
  escalation_policy       = data.pagerduty_escalation_policy.escalation_policy.id
  alert_creation          = "create_alerts_and_incidents"
  alert_grouping          = "time"
  alert_grouping_timeout  = 10
  incident_urgency_rule {
    type    = "constant"
    urgency = "severity_based"
  }
}

resource "pagerduty_service" "price-jms" {
  name                    = var.price-jms-service
  description             = "A dumb bridge between a MQ queue (refer dependentService) and a kafka topic"
  acknowledgement_timeout = 600
  escalation_policy       = data.pagerduty_escalation_policy.escalation_policy.id
  alert_creation          = "create_alerts_and_incidents"
  alert_grouping          = "time"
  alert_grouping_timeout  = 10
  incident_urgency_rule {
    type    = "constant"
    urgency = "severity_based"
  }
}

resource "pagerduty_service" "price-store-jms" {
  name                    = var.price-store-jms-service
  description             = "A dumb bridge between a MQ queue (refer dependentService) and a kafka topic"
  acknowledgement_timeout = 600
  escalation_policy       = data.pagerduty_escalation_policy.escalation_policy.id
  alert_creation          = "create_alerts_and_incidents"
  alert_grouping          = "time"
  alert_grouping_timeout  = 10
  incident_urgency_rule {
    type    = "constant"
    urgency = "severity_based"
  }
}

resource "pagerduty_service" "price-wholesale-jms" {
  name                    = var.price-wholesale-jms-service
  description             = "A dumb bridge between a MQ queue (refer dependentService) and a kafka topic"
  acknowledgement_timeout = 600
  escalation_policy       = data.pagerduty_escalation_policy.escalation_policy.id
  alert_creation          = "create_alerts_and_incidents"
  alert_grouping          = "time"
  alert_grouping_timeout  = 10
  incident_urgency_rule {
    type    = "constant"
    urgency = "severity_based"
  }
}

resource "pagerduty_service" "price-extractor-average-price-event" {
  name                    = var.price-extractor-average-price-event-service
  description             = "A Spring Boot Kafka consumer to enrich and transform price domain data from SAP with MongoAtlas as backend. Deployed in k8s"
  acknowledgement_timeout = 600
  escalation_policy       = data.pagerduty_escalation_policy.escalation_policy.id
  alert_creation          = "create_alerts_and_incidents"
  alert_grouping          = "time"
  alert_grouping_timeout  = 10
  incident_urgency_rule {
    type    = "constant"
    urgency = "severity_based"
  }
}


data "pagerduty_business_service" "es-business-service" {
  name = "Enterprise Services"
}

// ext -> web
resource "pagerduty_service_dependency" "serving_price_web" {
  dependency {
    dependent_service {
      id   = pagerduty_service.price-web.id
      type = "service"
    }
    supporting_service {
      id   = pagerduty_service.price-ext.id
      type = "service"
    }
  }
}

// ext -> web
resource "pagerduty_service_dependency" "serving_price_dex" {
  dependency {
    dependent_service {
      id   = pagerduty_service.price-dex.id
      type = "service"
    }
    supporting_service {
      id   = pagerduty_service.price-ext.id
      type = "service"
    }
  }
}

// ext -> jms bridge
resource "pagerduty_service_dependency" "serving_price_ext" {
  dependency {
    dependent_service {
      id   = pagerduty_service.price-ext.id
      type = "service"
    }
    supporting_service {
      id   = pagerduty_service.price-jms.id
      type = "service"
    }
  }
}

// ext -> store jms bridge
resource "pagerduty_service_dependency" "serving_price_ext_01" {
  dependency {
    dependent_service {
      id   = pagerduty_service.price-ext.id
      type = "service"
    }
    supporting_service {
      id   = pagerduty_service.price-store-jms.id
      type = "service"
    }
  }
}

// ext -> wholesale jms bridge
resource "pagerduty_service_dependency" "serving_price_ext_02" {
  dependency {
    dependent_service {
      id   = pagerduty_service.price-ext.id
      type = "service"
    }
    supporting_service {
      id   = pagerduty_service.price-wholesale-jms.id
      type = "service"
    }
  }
}

// dex -> end-consumers
resource "pagerduty_service_dependency" "serving_end_consumers_01" {
  dependency {
    dependent_service {
      id   = data.pagerduty_business_service.es-business-service.id
      type = "business_service"
    }
    supporting_service {
      id   = pagerduty_service.price-dex.id
      type = "service"
    }
  }
}

// web -> end-consumers
resource "pagerduty_service_dependency" "serving_end_consumers_02" {
  dependency {
    dependent_service {
      id   = data.pagerduty_business_service.es-business-service.id
      type = "business_service"
    }
    supporting_service {
      id   = pagerduty_service.price-web.id
      type = "service"
    }
  }
}

//TODO Create pagerDuty service for catchweight and add dependency for price-extractor-average-price-event as catchweight
