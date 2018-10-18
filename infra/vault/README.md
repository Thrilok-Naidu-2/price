## VAULT

## Exporting application-credentials.yml to vault

To create a new vault secret or update an existing secret. If the secret is available in vault,
a prompt will ask for confirmation before update. This script does content manipulation before creating the vault secret
to make it as a helm values file. This can be used only for converting spring application-credentials.yml to vault secret for ES.
 

>Syntax

```
node export_credential_to_vault <git developer token> <vault sectret name> <file path>
```

>Example 

```
node export_credential_to_vault -redacted- product-service-extractor-credentials ../../extractor/src/main/resources/application-credentials.yml
```

## Importing files from vault

#### config.json

config.json contains vault secrets needed for the service with the associated filenames to be persisted to the workspace. The config is used by import_vault_secrets.js

#### import_vault_secrets

Will import all the application-credentials.yml from vault based on the config.json

>Syntax

```
node import_vault_secret <git developer token>
```

>Example 

```
node import_vault_secret -redacted-
```