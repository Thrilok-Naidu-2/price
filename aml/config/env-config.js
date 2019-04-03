exports.targetEndpoint = function () {

    return {
        'dev': {
            "HTTPTargetConnection": {
                "xpath": "//TargetEndpoint/HTTPTargetConnection/URL",
                "value": "https://price-service.dev.platform.mnscorp.net/api/prices/v1",
                "files": {
                    "target/apiproxy/targets/default.xml": "apiproxy/targets/default.xml"
                }
            },
            "HTTPProxyConnection" : {
                "xpath" : "//ProxyEndpoint/HTTPProxyConnection/BasePath",
                "value" : "/api/prices/v1",
                "files" : {
                    "target/apiproxy/proxies/default.xml" : "apiproxy/proxies/default.xml"
                }
            }
        },
        'test': {
            "HTTPTargetConnection": {
                "xpath": "//TargetEndpoint/HTTPTargetConnection/URL",
                "value": "https://price-service.dev.platform.mnscorp.net/api/prices/v1",
                "files": {
                    "target/apiproxy/targets/default.xml": "apiproxy/targets/default.xml"
                }
            },
            "HTTPProxyConnection" : {
                "xpath" : "//ProxyEndpoint/HTTPProxyConnection/BasePath",
                "value" : "/api/prices/v1",
                "files" : {
                    "target/apiproxy/proxies/default.xml" : "apiproxy/proxies/default.xml"
                }
            }
        },
        'stage': {
            "HTTPTargetConnection": {
                "xpath": "//TargetEndpoint/HTTPTargetConnection/URL",
                "value": "https://price-service-stage.dev.platform.mnscorp.net/api/prices/v1",
                "files": {
                    "target/apiproxy/targets/default.xml": "apiproxy/targets/default.xml"
                }
            },
            "HTTPProxyConnection" : {
                "xpath" : "//ProxyEndpoint/HTTPProxyConnection/BasePath",
                "value" : "/api/prices/v1",
                "files" : {
                    "target/apiproxy/proxies/default.xml" : "apiproxy/proxies/default.xml"
                }
            }
        },       
        'perf': {
            "HTTPTargetConnection": {
                "xpath": "//TargetEndpoint/HTTPTargetConnection/URL",
                "value": "https://price-service.perf.services.mnscorp.net/api/prices/v1",
                "files": {
                    "target/apiproxy/targets/default.xml": "apiproxy/targets/default.xml"
                }
            },
            "HTTPProxyConnection" : {
                "xpath" : "//ProxyEndpoint/HTTPProxyConnection/BasePath",
                "value" : "/api/prices/v1",
                "files" : {
                    "target/apiproxy/proxies/default.xml" : "apiproxy/proxies/default.xml"
                }
            }
        },
        'preprod': {
            "HTTPTargetConnection": {
                "xpath": "//TargetEndpoint/HTTPTargetConnection/URL",
                "value": "https://price-service-preprod.perf.services.mnscorp.net/api/prices/v1",
                "files": {
                    "target/apiproxy/targets/default.xml": "apiproxy/targets/default.xml"
                }
            },
            "HTTPProxyConnection" : {
                "xpath" : "//ProxyEndpoint/HTTPProxyConnection/BasePath",
                "value" : "/api/prices/v1",
                "files" : {
                    "target/apiproxy/proxies/default.xml" : "apiproxy/proxies/default.xml"
                }
            }
        },
        'prod': {
            "HTTPTargetConnection": {
                "xpath": "//TargetEndpoint/HTTPTargetConnection/URL",
                "value": "https://price-service.prod.services.mnscorp.net/api/prices/v1",
                "files": {
                    "target/apiproxy/targets/default.xml": "apiproxy/targets/default.xml"
                }
            },
            "HTTPProxyConnection" : {
                "xpath" : "//ProxyEndpoint/HTTPProxyConnection/BasePath",
                "value" : "/api/prices/v1",
                "files" : {
                    "target/apiproxy/proxies/default.xml" : "apiproxy/proxies/default.xml"
                }
            }
        }

    }
};