var token = process.argv.slice(2)[0];
var querystring = require('querystring');
var https = require('https');

var host = 'vault.platform.mnscorp.net';
var loginURI = '/v1/auth/github/login';
var baseURI = '/v1/projects/mainframeservices/';
var https = require('https');
var clientToken;
var fs = require('fs');
var config;
var credentialFilePaths;

function performRequest(endpoint, method, data,head, success) {
  var dataString = JSON.stringify(data);
  var headers = head;
  if (method == 'GET') {
    endpoint += '?' + querystring.stringify(data);
  }
  else {
    headers = {
      'Content-Type': 'application/json',
      'Content-Length': dataString.length
    };
  }
  var options = {
    host: host,
    path: endpoint,
    method: method,
    headers: headers
  };

  var req = https.request(options, function(res) {
    res.setEncoding('utf-8');
    var responseString = '';
    res.on('data', function(data) {
      responseString += data;
    });
    res.on('end', function() {
      var responseObject = JSON.parse(responseString);
      success(responseObject);
    });
  });
  req.write(dataString);
  req.end();
}

function login() {
  var postBody= JSON.parse("{\"token\":\""+ token+ "\"}")
  performRequest(loginURI, 'POST', postBody, {}, function(data) {
   try{
        clientToken = data.auth.client_token;
    }
    catch(err){
        console.log("Vault authentication failed");
        return;
    }
    importCredentials();
  });
}

function importCredentials(){
  for( i = 0; i < credentialFilePaths.length; i++ ){
   vaultSecret = config.credentials[credentialFilePaths[i]]
   getCredentialsFromVault(vaultSecret, credentialFilePaths[i]);
  }
}

function getCredentialsFromVault(vaultSecret,credentialFile) {
 var header =  JSON.parse("{\"X-Vault-Token\":\""+ clientToken + "\"}")
  performRequest(baseURI + vaultSecret , 'GET', {}, header, function(data) {
    try{
        var cred = data.data.value;
    }
    catch(err){
        console.log(vaultSecret + " missing in vault!");
        return;
    }
    cred = cred.split('\n').slice(2).join('\n');
    var credAry = cred.split('\n');
    for( i = 0; i < credAry.length; i++ ){
     credTemp = credAry[i].slice(4);
     credAry[i] = credTemp;
    }
    cred = credAry.join('\n')
    fs.writeFile("../../"+credentialFile+".yml", cred, function(err) {
        if(err) {
            return console.log(err);
        }
        console.log("Imported vault secret to "+credentialFile+".yml");
    });

  });
}

function initConfig(){
 if (token == undefined){
    console.log("Token missing !");
    return
 }
 fs.readFile('./config.json', 'utf8', function (err,data) {
  if (err) {
    return console.log(err);
  }
  config = JSON.parse(data)
  credentialFilePaths = Object.keys(config.credentials)
  login();
 });
}

initConfig();