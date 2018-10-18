var token = process.argv.slice(2)[0];
var vaultSecret = process.argv.slice(2)[1];
var fileName = process.argv.slice(2)[2];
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
    endpoint += '?' + querystring.stringify(dataString);
  }
  else {
    headers = JSON.parse("{\"X-Vault-Token\":\""+ clientToken + "\",\"Content-Type\":\"application/json\"}")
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
        if(responseString.length > 0){
            var responseObject = JSON.parse(responseString);
            success(responseObject);
      }
    });

    res.on('error', function(e) {
         console.error(e);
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
    checkAndPushCredToVault();

  });
}

function checkAndPushCredToVault(){
    var header =  JSON.parse("{\"X-Vault-Token\":\""+ clientToken + "\"}")
    performRequest(baseURI + vaultSecret , 'GET', {}, header, function(data) {
        try{
            var cred = data.data.value;
         }
        catch(err){
        /* This means secret look up failed and there is no vault secret in the given name.
        So a new secret can be created*/
            pushCredToVault();
            return;
        }
            if(cred.length > 0){
                console.log("Secret " + vaultSecret + " already exist in vault. Do you want to update it ? Y/N")
                var stdin = process.openStdin();
                stdin.addListener("data", function(d) {
                    var input = d.toString().trim();
                    process.stdin.destroy();
                   if(input == "Y" || input == "y"){
                        console.log("Updating secret !");
                        pushCredToVault()
                    }
                    else{
                        console.log("Aborting udpate !");
                        return;
                    }
                  });
            }
            else{
                console.log("Updating an empty secret");
                pushCredToVault();
            }
      });
}

function pushCredToVault() {
     var header =  JSON.parse("{\"X-Vault-Token\":\""+ clientToken + "\"}")
     var body = readFile(fileName);
     body = transformToValuesFileFormat(body);
     postBody = {"value":body};
     performRequest(baseURI + vaultSecret , 'POST', postBody , header, function(data) {
        console.log("Exported "+ fileName +" to vault secret "+vaultSecret);
     });
     console.log("Exported "+ fileName +" to vault secret "+vaultSecret);
}

function readFile(credentialFile){
    var contents = fs.readFileSync(credentialFile, 'utf8');
    return contents;
}

function transformToValuesFileFormat(data){
    var contents = "applicationcredentials:\n  application-credentials.yml: |\n    ";
    contents += data.replace(/\n/g,"\n    ");
    return contents;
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
