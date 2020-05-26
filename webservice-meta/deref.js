
var deref = require('json-schema-deref');
var fs = require('fs');

var base = process.argv[2];

if (base == undefined) {
    // relative to current file position
    base = "../resources/contract/raml/";
}

var schemas = require('require-all')({
    dirname: __dirname + "/" + base,
    filter: /.*\.schema\.json$/,
    recursive: true
});

// assumption of folder structure in base folder
for (const folder in schemas) {
    for (const filename in schemas[folder]) {
        deref(schemas[folder][filename], {"baseFolder": base + folder}, function (err, fullSchema) {
                // the folders have been precreated, the fs only has permission to create lowest level file, not overlying folders.
                // For local testing uncomment out this line. Will create expanded json into own folder.
                // return fs.writeFile("./expanded-raml/" + folder + "/" + filename, JSON.stringify(fullSchema), function (err) {
                // For production use this line. Will overwrite the current schemas.
                return fs.writeFile("./" + base + folder + "/" + filename, JSON.stringify(fullSchema, null, ' '), function (err) {
                    if (err) {
                        return console.log(err);
                    }
                });
            }
        );
    }
}

