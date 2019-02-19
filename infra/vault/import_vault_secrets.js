var token = process.argv.slice(2)[0];
var querystring = require('querystring');
var https = require('https');

var host = 'vault.platform.mnscorp.net';
var loginURI = '/v1/auth/github/login';
var baseURI = '/v1/';
var https = require('https');
var clientToken;
var fs = require('fs');
var path = require('path');
var config;
var credentialFilePaths;
var keyFilePaths;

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
    importCredentialsAndKeys();
  });
}

function importCredentialsAndKeys(){
 for( i = 0; i < keyFilePaths.length; i++ ){
   vaultSecret = config.keys[keyFilePaths[i]]
   getCredentialsFromVault(vaultSecret, keyFilePaths[i],true);
  }
  for( i = 0; i < credentialFilePaths.length; i++ ){
   vaultSecret = config.credentials[credentialFilePaths[i]]
   getCredentialsFromVault(vaultSecret, credentialFilePaths[i],false);
  }
}

function getCredentialsFromVault(vaultSecret,credentialFile,isKey) {
 var header =  JSON.parse("{\"X-Vault-Token\":\""+ clientToken + "\"}")
  performRequest(baseURI + vaultSecret , 'GET', {}, header, function(data) {
    try{
        var cred = data.data.value;
        if(cred == undefined){
			cred=data.data.config;
		}
    }
    catch(err){
        console.log(vaultSecret + " missing in vault!");
        return;
    }
    if(!isKey)
     {
     cred = cred.split('\n').slice(2).join('\n');
             var credAry = cred.split('\n');
        for( i = 0; i < credAry.length; i++ ){
         credTemp = credAry[i].slice(4);
         credAry[i] = credTemp;
        }
        cred = credAry.join('\n')
        }
    var credPath = path.join(__dirname, '..', '..', credentialFile);
    writeCredentials(credPath, cred, credentialFile);
  });
}

function writeCredentials(credPath, cred, credentialFile) {
	// For jks file we need to Base64 decode
    if(credentialFile.indexOf("jks") > -1) {
        if (typeof Buffer.from === "function") {
			cred = Buffer.from(cred, 'base64'); // Node 5.10+
		} else {
			cred = new Buffer(cred, 'base64'); // older Node versions, now deprecated
		}
    }
    fs.writeFile(credPath, cred, function(err) {
        if(err) {
            return console.log(err);
        }
        console.log("Imported vault secret to " + credentialFile);
    });
}

function initConfig(){
 if (token == undefined){
    console.log("Token missing !");
    return
 }
 var jsonPath = path.join(__dirname, 'config.json');
 fs.readFile(jsonPath, 'utf8', function (err,data) {
  if (err) {
    return console.log(err);
  }
  config = JSON.parse(data)
  credentialFilePaths = Object.keys(config.credentials)
 keyFilePaths = Object.keys(config.keys)
  login();
 });
}

initConfig();
