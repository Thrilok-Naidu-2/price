/**
 * Created by b8280463 on 24/02/2017.
 */
var ApiMocker = require('apimocker');
var options = {};
var apiMocker = ApiMocker.createServer(options)
    .setConfigFile('config.json')
    .start();
