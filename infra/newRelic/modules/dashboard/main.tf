# Template for dashboard
resource "newrelic_one_dashboard" "dashboard" {
  name = "${var.service}-${var.application}-${var.env}"
  dynamic "page" {
    for_each = local.dashboard
    content {
      name = page.key
      dynamic "widget_billboard" {
        for_each = page.value.widget_billboard
        iterator = widget
        content {
          title = try( widget.value.title, widget.value.query)
          row = try( widget.value.row, 0)
          column = try( widget.value.column, 0)
          width = try( widget.value.widget_width, 4)
          height = try( widget.value.widget_height, 3)

          nrql_query {
            query = widget.value.query
          }
        }
      }

      dynamic "widget_pie" {
        for_each = page.value.widget_pie
        iterator = widget
        content {
          title = try( widget.value.title, widget.value.query)
          row = try( widget.value.row, 0)
          column = try( widget.value.column, 0)
          width = try( widget.value.widget_width, 4)
          height = try( widget.value.widget_height, 3)

          nrql_query {
            query = widget.value.query
          }
        }
      }

      dynamic "widget_bar" {
        for_each = page.value.widget_bar
        iterator = widget
        content {
          title = try( widget.value.title, widget.value.query)
          row = try( widget.value.row, 0)
          column = try( widget.value.column, 0)
          width = try( widget.value.widget_width, 4)
          height = try( widget.value.widget_height, 3)

          nrql_query {
            query = widget.value.query
          }
        }
      }

      dynamic "widget_bullet" {
        for_each = page.value.widget_bullet
        iterator = widget
        content {
          title = try( widget.value.title, widget.value.query)
          row = try( widget.value.row, 0)
          column = try( widget.value.column, 0)
          width = try( widget.value.widget_width, 4)
          height = try( widget.value.widget_height, 3)

          nrql_query {
            query = widget.value.query
          }
        }
      }

      dynamic "widget_funnel" {
        for_each = page.value.widget_funnel
        iterator = widget
        content {
          title = try( widget.value.title, widget.value.query)
          row = try( widget.value.row, 0)
          column = try( widget.value.column, 0)
          width = try( widget.value.widget_width, 4)
          height = try( widget.value.widget_height, 3)

          nrql_query {
            query = widget.value.query
          }
        }
      }

      dynamic "widget_heatmap" {
        for_each = page.value.widget_heatmap
        iterator = widget
        content {
          title = try( widget.value.title, widget.value.query)
          row = try( widget.value.row, 0)
          column = try( widget.value.column, 0)
          width = try( widget.value.widget_width, 4)
          height = try( widget.value.widget_height, 3)

          nrql_query {
            query = widget.value.query
          }
        }
      }

      dynamic "widget_histogram" {
        for_each = page.value.widget_histogram
        iterator = widget
        content {
          title = try( widget.value.title, widget.value.query)
          row = try( widget.value.row, 0)
          column = try( widget.value.column, 0)
          width = try( widget.value.widget_width, 4)
          height = try( widget.value.widget_height, 3)

          nrql_query {
            query = widget.value.query
          }
        }
      }

      dynamic "widget_line" {
        for_each = page.value.widget_line
        iterator = widget
        content {
          title = try( widget.value.title, widget.value.query)
          row = try( widget.value.row, 0)
          column = try( widget.value.column, 0)
          width = try( widget.value.widget_width, 4)
          height = try( widget.value.widget_height, 3)

          nrql_query {
            query = widget.value.query
          }
        }
      }

      dynamic "widget_table" {
        for_each = page.value.widget_table
        iterator = widget
        content {
          title = try( widget.value.title, widget.value.query)
          row = try( widget.value.row, 0)
          column = try( widget.value.column, 0)
          width = try( widget.value.widget_width, 4)
          height = try( widget.value.widget_height, 3)

          nrql_query {
            query = widget.value.query
          }
        }
      }

      dynamic "widget_area" {
        for_each = page.value.widget_area
        iterator = widget
        content {
          title = try( widget.value.title, widget.value.query)
          row = try( widget.value.row, 0)
          column = try( widget.value.column, 0)
          width = try( widget.value.widget_width, 4)
          height = try( widget.value.widget_height, 3)

          nrql_query {
            query = widget.value.query
          }
        }
      }

      dynamic "widget_markdown" {
        for_each = page.value.widget_markdown
        iterator = widget
        content {
          title = try( widget.value.title, widget.value.query)
          row = try( widget.value.row, 0)
          column = try( widget.value.column, 0)
          width = try( widget.value.widget_width, 4)
          height = try( widget.value.widget_height, 3)
        }
      }
    }
  }
}