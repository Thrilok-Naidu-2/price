locals {

  alerts = {

    "Spring Conversion Exception in jmsbridge" = {
      query = "FROM Log SELECT count(*) WHERE ${local.filter_service} AND message LIKE '%SpringConversionException%' SINCE 1 day ago"
    }

  }

}
