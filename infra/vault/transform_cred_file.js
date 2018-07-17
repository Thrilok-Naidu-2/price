var fs = require('fs');
var config;
var credentialFilePaths;


function transformCredFile() {
var filePath = process.argv[2];
var cred='';
    cred=fs.readFileSync(filePath,'utf8')

    console.log(cred);
    cred = cred.split('\n').slice(2).join('\n');
    var credAry = cred.split('\n');
    for( i = 0; i < credAry.length; i++ ){
     credTemp = credAry[i].slice(4);
     credAry[i] = credTemp;
    }
    cred = credAry.join('\n');
    console.log(cred);
    fs.writeFileSync(filePath, cred);
 }

transformCredFile();
