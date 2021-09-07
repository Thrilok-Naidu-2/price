variable "service"{
    type = string
}

variable "application"{
    type = string
}

variable "env"{
    type = string
}

variable "dashboard"{
    type = any
}

locals{
    widget_types = ["widget_billboard", "widget_pie", "widget_bar", "widget_bullet", "widget_funnel",
                    "widget_heatmap", "widget_histogram", "widget_line", "widget_table",
                    "widget_area", "widget_markdown"]

    dashboard = {
        for page, widgets in var.dashboard :
            page => {
            for widget_type in local.widget_types :
                widget_type => [for widget in widgets : widget if widget_type==try( widget.widget_type ,"widget_billboard")]
            }
    }
}