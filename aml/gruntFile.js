module.exports = function (grunt) {
    var amlGrunt = require('api-aml-base')(grunt);
    var envConfiguration = require('./env-config');

    amlGrunt.setupFromAPIConfig({
            // The common parts that will be included in each environment
            apiproxy: 'product',
            org: 'marksandspencer',
            url_mgmt: 'https://api.enterprise.apigee.com',
            username: grunt.option('username'),
            password: grunt.option('password'),
            revision: grunt.option('revision'),
            xmlReplacements: amlGrunt.xmlReplacements(amlGrunt.Replacements),
            textReplacements: []
        }, {
            // Environment specific items; these extend the common environment
            dev: {
                env: "dev",
                "xmlReplacements": amlGrunt.xmlReplacements(envConfiguration.targetEndpoint()[grunt.option("env")])
            },
            test: {
                env: "test",
                "xmlReplacements": amlGrunt.xmlReplacements(envConfiguration.targetEndpoint()[grunt.option("env")])
            },
            sit1: {env: "sit1"},
            perf: {
                env: "test",
                "xmlReplacements": amlGrunt.xmlReplacements(envConfiguration.targetEndpoint()[grunt.option("env")])
            },
            stage: {env: "stage"},
            preprod: {
                env: "preprod",
                org: 'mns-prod',
                requiredFlag: "i-know-i-am-deploying-to-preproduction"
            },
            prod: {
                env: "prod",
                org: 'mns-prod',
                requiredFlag: "i-know-i-am-deploying-to-production"
            }
        }
    );
};