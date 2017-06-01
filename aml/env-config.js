exports.targetEndpoint = function () {

    return {
        'dev': {
            "HTTPTargetConnection": {
                "xpath": "//TargetEndpoint/HTTPTargetConnection/URL",
                "value": "http://price-service.dev.platform.mnscorp.net/api/price/v1",
                "files": {
                    "target/apiproxy/targets/default.xml": "apiproxy/targets/default.xml"
                }
            }
        },
        'test': {
            "HTTPTargetConnection": {
                "xpath": "//TargetEndpoint/HTTPTargetConnection/URL",
                "value": "http://price-service.platform.mnscorp.net/api/price/v1",
                "files": {
                    "target/apiproxy/targets/default.xml": "apiproxy/targets/default.xml"
                }
            }
        },
        'stage': {
            "HTTPTargetConnection": {
                "xpath": "//TargetEndpoint/HTTPTargetConnection/URL",
                "value": "http://price-service.platform.mnscorp.net/api/price/v1",
                "files": {
                    "target/apiproxy/targets/default.xml": "apiproxy/targets/default.xml"
                }
            }
        },       
        'perf': {
            "HTTPTargetConnection": {
                "xpath": "//TargetEndpoint/HTTPTargetConnection/URL",
                "value": "http://price-service.platform.mnscorp.net/api/price/v1",
                "files": {
                    "target/apiproxy/targets/default.xml": "apiproxy/targets/default.xml"
                }
            }
        },
        'preprod': {
            "HTTPTargetConnection": {
                "xpath": "//TargetEndpoint/HTTPTargetConnection/URL",
                "value": "http://price-service.platform.mnscorp.net/api/price/v1",
                "files": {
                    "target/apiproxy/targets/default.xml": "apiproxy/targets/default.xml"
                }
            }
        },
        'prod': {
            "HTTPTargetConnection": {
                "xpath": "//TargetEndpoint/HTTPTargetConnection/URL",
                "value": "http://price-service.platform.mnscorp.net/api/price/v1",
                "files": {
                    "target/apiproxy/targets/default.xml": "apiproxy/targets/default.xml"
                }
            }
        }

    }
};