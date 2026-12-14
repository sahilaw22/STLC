# Module 2 Guide: Postman Chained CRUD API Suite

This guide walks through building, running, and packaging the Module 2 API test suite for the Thinking Tester Contact List API (`https://thinking-tester-contact-list.herokuapp.com`). You will create a parameterized Postman Environment, an 8-request chained CRUD Postman Collection with Ajv Draft-07 JSON Schema validation, a 2-record JSON data file, Newman CLI and HTML execution reports, and the final submission archive.

---

## 1. Step 0: Environment, Toolchain, and API Preparation

Verify every required tool before creating collection files so execution issues do not appear late in the competition.

### Verified Local Toolchain

| Tool | Verified Version | Purpose in Module 2 |
|---|---|---|
| Postman Desktop or Postman Web | Collection v2.1.0 compatible | Author, import, debug, and run chained requests with Environment and Data Runner |
| Node.js | `v24.13.1` | Runtime required by Newman CLI |
| npm | `11.8.0` | Package runner (`npx`) to launch Newman without global install conflicts |
| Newman | `6.2.3` (`npx --yes newman`) | Headless CLI execution of Postman collections with JSON report export |
| Python (optional helper) | `3.13.12` | Renders `newman-run-summary.html` from `newman-run-report.json` and verifies zip archives |
| Target REST API | `https://thinking-tester-contact-list.herokuapp.com` | Live Contact List API under test |

### Verify CLI Prerequisites in PowerShell

Open PowerShell and run the following commands to confirm Node.js, npm, Newman, and live API connectivity:

```powershell
node -v
npm -v
npx --yes newman -v
Invoke-WebRequest -Uri "https://thinking-tester-contact-list.herokuapp.com/" -UseBasicParsing | Select-Object StatusCode
```

Expected output shows `v24.13.1` for Node.js, `11.8.0` for npm, `6.2.3` for Newman, and HTTP status `200` from the target host.

### Inspect the API Contract Before Writing Requests

Before authoring a single request in Postman, inspect the target API documentation or probe its endpoints so every header, status code, and payload field is confirmed. For the Contact List API, five details drive the design of the collection:

1. The application home page warns that Heroku purges the database periodically to keep costs down. Never assume a static pre-registered user already exists on the server.
2. User registration (`POST /users`) and login (`POST /users/login`) return both a `user` object (with `_id`) and a JWT `token`. Both endpoints require no `Authorization` header.
3. All contact endpoints require `Authorization: Bearer {{authToken}}`.
4. Creating a contact (`POST /contacts`) returns `201 Created`, while reading or updating returns `200 OK`, and deleting (`DELETE /contacts/:id`) returns `200 OK` with plain text `Contact deleted` instead of JSON.
5. Reading a deleted contact (`GET /contacts/:id`) returns `404 Not Found` with an empty body.

| Operation | Method and Path | Auth Required | Verified Success Status and Response Shape |
|---|---|---|---|
| Register User | `POST /users` | None | `201 Created`: `{"user":{"_id","firstName","lastName","email","__v"},"token":"..."}` |
| Login User | `POST /users/login` | None | `200 OK`: `{"user":{"_id","firstName","lastName","email","__v"},"token":"..."}` (`401` empty body on missing/wrong credentials) |
| Delete Current User | `DELETE /users/me` | Bearer | `200 OK`: empty body |
| Create Contact | `POST /contacts` | Bearer | `201 Created`: `{"_id","firstName","lastName","birthdate","email","phone","street1","street2","city","stateProvince","postalCode","country","owner","__v"}` |
| Get Contact List | `GET /contacts` | Bearer | `200 OK`: JSON array of contact objects |
| Get Single Contact | `GET /contacts/:id` | Bearer | `200 OK`: Contact object (`404 Not Found` empty body when deleted) |
| Full Update Contact | `PUT /contacts/:id` | Bearer | `200 OK`: Updated contact object |
| Partial Update Contact | `PATCH /contacts/:id` | Bearer | `200 OK`: Updated contact object |
| Delete Contact | `DELETE /contacts/:id` | Bearer | `200 OK`: plain text `"Contact deleted"` |

---

## 2. Sequential Build Sequence (Step 1 through Final Packaging)

Follow these steps in exact order to build `XX_Module_2` from an empty directory to a verified submission.

### Step 1: Create the Module Directory Layout

Create `State_Competition_XX_Deliverables\XX_Module_2` and its `run-results` subfolder inside your STLC workspace:

```powershell
mkdir "c:\Program Files (x86)\sahilaw\STLC\State_Competition_XX_Deliverables\XX_Module_2\run-results" -Force
```

Every deliverable artifact for Module 2 belongs directly inside this folder:

```text
State_Competition_XX_Deliverables\XX_Module_2\
  ContactList_Chained_CRUD.postman_collection.json
  ContactList_Env.postman_environment.json
  contacts_test_data.json
  README.md
  run-results\
    newman-run-report.json
    newman-run-summary.html
    newman-cli-output.txt
```

### Step 2: Create the Parameterized Postman Environment (`ContactList_Env`)

Open Postman, click Environments in the left sidebar, click the `+` button, and name the environment `ContactList_Env`. Add the nine variables listed below. Set `userPassword` and `authToken` to type `secret`, and keep runtime output variables (`authToken`, `userId`, `contactId`) blank initially so the collection populates them dynamically.

| Variable | Initial / Default Value | Type | Role in Chained Flow |
|---|---|---|---|
| `baseUrl` | `https://thinking-tester-contact-list.herokuapp.com` | `default` | Target server root URL without a trailing slash |
| `userEmail` | `indiskills_state_2025_xx@example.com` | `default` | Unique test account email to prevent collisions with public users |
| `userPassword` | `StatePass!2025` | `secret` | Password for login and automatic user registration |
| `userFirstName` | `State` | `default` | First name used if `01_Login_User` auto-registers the user |
| `userLastName` | `Competitor` | `default` | Last name used if `01_Login_User` auto-registers the user |
| `autoRegisterIfMissing` | `true` | `default` | Enables `POST /users` fallback when `/users/login` returns `401` |
| `authToken` | *(empty)* | `secret` | Populated by `01_Login_User` and sent as `Bearer {{authToken}}` |
| `userId` | *(empty)* | `default` | Populated by `01_Login_User` and compared against `contact.owner` |
| `contactId` | *(empty)* | `default` | Populated by `02_Create_Contact`, consumed by requests `03` to `08`, and unset in `08` |

Use `pm.variables.get('key')` inside scripts when reading user inputs (`baseUrl`, `userEmail`, `userPassword`, `userFirstName`, `userLastName`, `autoRegisterIfMissing`) and contact fields. Because Postman's variable precedence places iteration data above environment variables, `pm.variables.get(...)` lets an evaluator override `userEmail` or `userPassword` either in the Environment or inside a row of `contacts_test_data.json` without editing any request.

### Step 3: Create the Postman Collection (`ContactList_Chained_CRUD`)

Click Collections in the left sidebar, click `+`, select Blank collection, and name it `ContactList_Chained_CRUD`. Prefix every request name with a two-digit sequence number (`01_` through `08_`) so Postman Collection Runner and Newman execute the requests in exact CRUD dependency order:

1. `01_Login_User` (`POST {{baseUrl}}/users/login`)
2. `02_Create_Contact` (`POST {{baseUrl}}/contacts`)
3. `03_Get_Contact_By_Id` (`GET {{baseUrl}}/contacts/{{contactId}}`)
4. `04_Get_Contact_List` (`GET {{baseUrl}}/contacts`)
5. `05_Update_Contact_PUT` (`PUT {{baseUrl}}/contacts/{{contactId}}`)
6. `06_Partial_Update_Contact_PATCH` (`PATCH {{baseUrl}}/contacts/{{contactId}}`)
7. `07_Delete_Contact` (`DELETE {{baseUrl}}/contacts/{{contactId}}`)
8. `08_Verify_Contact_Deleted` (`GET {{baseUrl}}/contacts/{{contactId}}`)

### Step 4: Build `01_Login_User` (`POST {{baseUrl}}/users/login`)

1. Add a `POST` request named `01_Login_User` with URL `{{baseUrl}}/users/login`.
2. In Headers, add `Content-Type: application/json`. Do not add an `Authorization` header.
3. In Body, select `raw` and `JSON`, then enter:
```json
{
  "email": "{{userEmail}}",
  "password": "{{userPassword}}"
}
```
4. Open the Scripts tab and select Pre-request. Add the script that unsets any stale `contactId`, checks `baseUrl`, `userEmail`, and `userPassword`, sends a preflight `pm.sendRequest` to `POST {{baseUrl}}/users/login`, and registers the user via `POST {{baseUrl}}/users` if the preflight call returns `401` and `autoRegisterIfMissing` is `"true"`.
5. Select Post-response (Tests) in the Scripts tab. Load Ajv (`require('ajv')`), instantiate `new Ajv({ allErrors: true })`, define `loginSchema` requiring `user` (`_id`, `firstName`, `lastName`, `email`, `__v`) and `token`, assert HTTP `200`, validate the response against `loginSchema`, assert `json.user.email` matches `userEmail` (case-insensitive) and `json.token` is non-empty, and save `authToken` and `userId` into `pm.environment`.

### Step 5: Build `02_Create_Contact` (`POST {{baseUrl}}/contacts`)

1. Add a `POST` request named `02_Create_Contact` with URL `{{baseUrl}}/contacts`.
2. Add headers `Authorization: Bearer {{authToken}}` and `Content-Type: application/json`.
3. Set the raw JSON body using placeholders for all 11 contact fields (`firstName`, `lastName`, `birthdate`, `email`, `phone`, `street1`, `street2`, `city`, `stateProvince`, `postalCode`, `country`).
4. In the Post-response test script, define `contactSchema` requiring `_id`, `firstName`, `lastName`, `owner`, and `__v` while typing the optional contact fields as strings. Assert status `201`, validate `contactSchema` with Ajv, loop over all 11 fields to confirm `json[field]` equals `pm.variables.get(field)`, verify `json.owner` equals `pm.environment.get('userId')`, and call `pm.environment.set('contactId', json._id)`.

### Step 6: Build `03_Get_Contact_By_Id` (`GET {{baseUrl}}/contacts/{{contactId}}`)

1. Add a `GET` request named `03_Get_Contact_By_Id` with URL `{{baseUrl}}/contacts/{{contactId}}`.
2. Add header `Authorization: Bearer {{authToken}}`.
3. In the Post-response test script, assert status `200`, validate `contactSchema` with Ajv, assert `json._id` equals `contactId`, assert `json.owner` equals `userId`, and assert all 11 contact fields match the active dataset.

### Step 7: Build `04_Get_Contact_List` (`GET {{baseUrl}}/contacts`)

1. Add a `GET` request named `04_Get_Contact_List` with URL `{{baseUrl}}/contacts`.
2. Add header `Authorization: Bearer {{authToken}}`.
3. In the Post-response test script, wrap `contactSchema` inside `contactListSchema` (`type: 'array'`, `minItems: 1`, `items: contactSchema`). Assert status `200`, validate the response array with Ajv, locate the object where `item._id === contactId`, and confirm its `firstName`, `lastName`, `email`, and `owner` match the created contact.

### Step 8: Build `05_Update_Contact_PUT` (`PUT {{baseUrl}}/contacts/{{contactId}}`)

1. Add a `PUT` request named `05_Update_Contact_PUT` with URL `{{baseUrl}}/contacts/{{contactId}}`.
2. Add headers `Authorization: Bearer {{authToken}}` and `Content-Type: application/json`.
3. Set the raw JSON body using the `upd_*` variables (`{{upd_firstName}}` through `{{upd_country}}`).
4. In the Post-response test script, assert status `200`, validate `contactSchema` with Ajv, confirm `_id` and `owner` remain unchanged, and loop over the 11 fields to verify `json[field]` equals `pm.variables.get('upd_' + field)`.

### Step 9: Build `06_Partial_Update_Contact_PATCH` (`PATCH {{baseUrl}}/contacts/{{contactId}}`)

1. Add a `PATCH` request named `06_Partial_Update_Contact_PATCH` with URL `{{baseUrl}}/contacts/{{contactId}}`.
2. Add headers `Authorization: Bearer {{authToken}}` and `Content-Type: application/json`.
3. Set the raw JSON body to send only the single updated property:
```json
{
  "firstName": "{{patch_firstName}}"
}
```
4. In the Post-response test script, assert status `200`, validate `contactSchema` with Ajv, confirm `json.firstName` equals `patch_firstName`, and confirm `json.lastName` (`upd_lastName`), `json.email` (`upd_email`), `json._id`, and `json.owner` remained untouched by the partial update.

### Step 10: Build `07_Delete_Contact` (`DELETE {{baseUrl}}/contacts/{{contactId}}`)

1. Add a `DELETE` request named `07_Delete_Contact` with URL `{{baseUrl}}/contacts/{{contactId}}`.
2. Add header `Authorization: Bearer {{authToken}}`.
3. In the Post-response test script, assert status `200` and assert `pm.response.text().trim()` equals `'Contact deleted'`. Do not call `pm.response.json()` here because this endpoint returns plain text rather than JSON.

### Step 11: Build `08_Verify_Contact_Deleted` (`GET {{baseUrl}}/contacts/{{contactId}}`)

1. Add a `GET` request named `08_Verify_Contact_Deleted` with URL `{{baseUrl}}/contacts/{{contactId}}`.
2. Add header `Authorization: Bearer {{authToken}}`.
3. In the Post-response test script, assert status `404` and call `pm.environment.unset('contactId')` so the next iteration begins without a stale contact identifier.

### Step 12: Create `contacts_test_data.json`

Create `XX_Module_2\contacts_test_data.json` as a JSON array with two distinct contact objects (`Aarav Sharma` and `Diya Nair`). Each object must define all 11 creation keys, all 11 `upd_*` keys for the `PUT` request, and `patch_firstName` for the `PATCH` request. You can paste the exact file from Section 3 directly.

### Step 13: Export Files and Execute in Postman Collection Runner

1. In Postman, click the `...` menu on `ContactList_Chained_CRUD`, choose Export, select Collection v2.1, and save as `XX_Module_2\ContactList_Chained_CRUD.postman_collection.json`.
2. Select `ContactList_Env` in Environments, click `...`, choose Export, and save as `XX_Module_2\ContactList_Env.postman_environment.json`.
3. Select `ContactList_Env` from the top-right environment selector, click `ContactList_Chained_CRUD`, and click Run.
4. Under Data, click Select File and choose `XX_Module_2\contacts_test_data.json`. Postman automatically sets Iterations to `2`.
5. Click Run ContactList_Chained_CRUD and verify all 16 requests and 42 assertions pass across both iterations.

### Step 14: Execute via Newman CLI and Generate Reports

Run the collection headless from `XX_Module_2` using Newman to produce the machine-readable JSON report and capture the CLI console output:

```powershell
cd "c:\Program Files (x86)\sahilaw\STLC\State_Competition_XX_Deliverables\XX_Module_2"
npx --yes newman run ContactList_Chained_CRUD.postman_collection.json -e ContactList_Env.postman_environment.json -d contacts_test_data.json --reporters cli,json --reporter-json-export run-results/newman-run-report.json | Tee-Object -FilePath run-results/newman-cli-output.txt
```

Generate `run-results\newman-run-summary.html` using either Newman's `htmlextra` reporter or the zero-dependency Python script below:

Option A: Run Newman with `newman-reporter-htmlextra` in a single pass:

```powershell
npx --yes -p newman -p newman-reporter-htmlextra newman run ContactList_Chained_CRUD.postman_collection.json -e ContactList_Env.postman_environment.json -d contacts_test_data.json --reporters cli,json,htmlextra --reporter-json-export run-results/newman-run-report.json --reporter-htmlextra-export run-results/newman-run-summary.html
```

Option B: Render a self-contained HTML summary directly from `run-results\newman-run-report.json` with Python standard library modules:

```powershell
@'
import json, pathlib

def esc(val):
    return str(val).replace('&', '&amp;').replace('<', '&lt;').replace('>', '&gt;').replace('"', '&quot;')

report = json.loads(pathlib.Path('run-results/newman-run-report.json').read_text(encoding='utf-8'))
stats = report['run']['stats']
executions = list({(ex['cursor']['iteration'], ex['cursor']['position']): ex for ex in report['run']['executions']}.values())
rows = []
for idx, ex in enumerate(executions, 1):
    it = ex['cursor']['iteration'] + 1
    name = esc(ex['item']['name'])
    method = esc(ex['request']['method'])
    code = ex['response']['code']
    status = esc(ex['response']['status'])
    ms = ex['response']['responseTime']
    checks = ''.join(
        f"<li style='color:{'#cf222e' if a.get('error') else '#1a7f37'}'>"
        f"{'FAIL' if a.get('error') else 'PASS'}: {esc(a['assertion'])}</li>"
        for a in ex.get('assertions', [])
    )
    rows.append(f"<tr><td>{idx}</td><td>Iteration {it}</td><td>{name}</td><td>{method}</td><td>{code} {status}</td><td>{ms} ms</td><td><ul>{checks}</ul></td></tr>")

doc = (
    "<!DOCTYPE html><html lang='en'><head><meta charset='UTF-8'><title>Newman Summary</title>"
    "<style>body{font-family:Segoe UI,Arial,sans-serif;margin:24px}table{border-collapse:collapse;width:100%}"
    "th,td{border:1px solid #d0d7de;padding:8px;text-align:left;vertical-align:top}th{background:#f3f4f6}</style></head><body>"
    f"<h1>ContactList_Chained_CRUD Execution Summary</h1>"
    f"<p>Iterations: {stats['iterations']['total']} (failed: {stats['iterations']['failed']}) | "
    f"Requests: {stats['items']['total']} (failed: {stats['items']['failed']}) | "
    f"Assertions: {stats['assertions']['total']} (failed: {stats['assertions']['failed']})</p>"
    f"<table><thead><tr><th>#</th><th>Iteration</th><th>Request</th><th>Method</th><th>Status</th><th>Time</th><th>Assertions</th></tr></thead>"
    f"<tbody>{''.join(rows)}</tbody></table></body></html>"
)
pathlib.Path('run-results/newman-run-summary.html').write_text(doc, encoding='utf-8')
'@ | python -
```

Add `XX_Module_2\README.md` summarizing the files and run commands.

### Step 15: Package `XX_Deliverables.zip`

Once Modules 1, 2, and 3 are complete inside `State_Competition_XX_Deliverables\`, create `XX_Deliverables.zip` at the root of `State_Competition_XX_Deliverables\` containing `XX_Module_1\`, `XX_Module_2\`, and `XX_Module_3\` (excluding compiled `automation-project\target\classes\` and `automation-project\target\test-classes\` from Module 1). Verify the zip archive with Python before submitting:

```powershell
python -c "import zipfile; z = zipfile.ZipFile(r'c:\Program Files (x86)\sahilaw\STLC\State_Competition_XX_Deliverables\XX_Deliverables.zip'); print('Corrupt file:', z.testzip()); print('Module 2 entries:', [n for n in z.namelist() if n.startswith('XX_Module_2/')])"
```

---

## 3. Complete A-to-Z Copy-Pasteable Deliverable Files

Every code block below matches the exact contents of the verified files under `State_Competition_XX_Deliverables\XX_Module_2\`.

### 3.1 `ContactList_Env.postman_environment.json`

Save this file to `State_Competition_XX_Deliverables\XX_Module_2\ContactList_Env.postman_environment.json`:

```json
{
  "id": "b7c2d8f0-4a12-4d91-9e15-100000000002",
  "name": "ContactList_Env",
  "values": [
    {
      "key": "baseUrl",
      "value": "https://thinking-tester-contact-list.herokuapp.com",
      "type": "default",
      "enabled": true
    },
    {
      "key": "userEmail",
      "value": "indiskills_state_2025_xx@example.com",
      "type": "default",
      "enabled": true
    },
    {
      "key": "userPassword",
      "value": "StatePass!2025",
      "type": "secret",
      "enabled": true
    },
    {
      "key": "userFirstName",
      "value": "State",
      "type": "default",
      "enabled": true
    },
    {
      "key": "userLastName",
      "value": "Competitor",
      "type": "default",
      "enabled": true
    },
    {
      "key": "autoRegisterIfMissing",
      "value": "true",
      "type": "default",
      "enabled": true
    },
    {
      "key": "authToken",
      "value": "",
      "type": "secret",
      "enabled": true
    },
    {
      "key": "userId",
      "value": "",
      "type": "default",
      "enabled": true
    },
    {
      "key": "contactId",
      "value": "",
      "type": "default",
      "enabled": true
    }
  ],
  "_postman_variable_scope": "environment"
}
```

### 3.2 `contacts_test_data.json`

Save this file to `State_Competition_XX_Deliverables\XX_Module_2\contacts_test_data.json`:

```json
[
  {
    "firstName": "Aarav",
    "lastName": "Sharma",
    "birthdate": "1994-05-14",
    "email": "aarav.sharma.api01@example.com",
    "phone": "8005551001",
    "street1": "101 MG Road",
    "street2": "Suite 4B",
    "city": "Bengaluru",
    "stateProvince": "KA",
    "postalCode": "560001",
    "country": "India",
    "upd_firstName": "Aarav",
    "upd_lastName": "Verma",
    "upd_birthdate": "1994-05-15",
    "upd_email": "aarav.verma.api01@example.com",
    "upd_phone": "8005552002",
    "upd_street1": "202 Indiranagar 100ft Rd",
    "upd_street2": "Floor 2",
    "upd_city": "Bengaluru",
    "upd_stateProvince": "KA",
    "upd_postalCode": "560038",
    "upd_country": "India",
    "patch_firstName": "AaravPatch"
  },
  {
    "firstName": "Diya",
    "lastName": "Nair",
    "birthdate": "1997-11-22",
    "email": "diya.nair.api02@example.com",
    "phone": "8005553003",
    "street1": "45 Marine Drive",
    "street2": "Apt 12",
    "city": "Kochi",
    "stateProvince": "KL",
    "postalCode": "682031",
    "country": "India",
    "upd_firstName": "Diya",
    "upd_lastName": "Menon",
    "upd_birthdate": "1997-11-23",
    "upd_email": "diya.menon.api02@example.com",
    "upd_phone": "8005554004",
    "upd_street1": "88 Panampilly Nagar",
    "upd_street2": "Wing C",
    "upd_city": "Kochi",
    "upd_stateProvince": "KL",
    "upd_postalCode": "682036",
    "upd_country": "India",
    "patch_firstName": "DiyaPatch"
  }
]
```

### 3.3 `ContactList_Chained_CRUD.postman_collection.json`

Save this file to `State_Competition_XX_Deliverables\XX_Module_2\ContactList_Chained_CRUD.postman_collection.json`:

```json
{
  "info": {
    "_postman_id": "a1b2c3d4-5678-4901-8abc-100000000001",
    "name": "ContactList_Chained_CRUD",
    "description": "Chained CRUD API test suite for the Thinking Tester Contact List API (Login, Create, Get by ID, Get List, PUT Update, PATCH Update, Delete, and Verify 404). Parameterized for any user with Ajv Draft-07 schema and exact payload assertions.",
    "schema": "https://schema.getpostman.com/json/collection/v2.1.0/collection.json"
  },
  "item": [
    {
      "name": "01_Login_User",
      "event": [
        {
          "listen": "prerequest",
          "script": {
            "type": "text/javascript",
            "exec": [
              "pm.environment.unset('contactId');",
              "",
              "const baseUrl = pm.variables.get('baseUrl');",
              "const email = pm.variables.get('userEmail');",
              "const password = pm.variables.get('userPassword');",
              "const firstName = pm.variables.get('userFirstName') || 'State';",
              "const lastName = pm.variables.get('userLastName') || 'Competitor';",
              "const autoRegister = String(pm.variables.get('autoRegisterIfMissing') || 'true').toLowerCase() === 'true';",
              "",
              "if (!baseUrl || !email || !password) {",
              "    throw new Error('Missing required variables: baseUrl, userEmail, or userPassword');",
              "}",
              "",
              "pm.sendRequest({",
              "    url: `${baseUrl}/users/login`,",
              "    method: 'POST',",
              "    header: { 'Content-Type': 'application/json' },",
              "    body: {",
              "        mode: 'raw',",
              "        raw: JSON.stringify({ email, password })",
              "    }",
              "}, function (err, res) {",
              "    if (err) {",
              "        console.error('Pre-request login check failed:', err);",
              "        return;",
              "    }",
              "    if (res.code === 401 && autoRegister) {",
              "        pm.sendRequest({",
              "            url: `${baseUrl}/users`,",
              "            method: 'POST',",
              "            header: { 'Content-Type': 'application/json' },",
              "            body: {",
              "                mode: 'raw',",
              "                raw: JSON.stringify({ firstName, lastName, email, password })",
              "            }",
              "        }, function (regErr, regRes) {",
              "            if (regErr) {",
              "                console.error('Auto-register user failed:', regErr);",
              "            } else {",
              "                console.log('Auto-register user HTTP status:', regRes.code);",
              "            }",
              "        });",
              "    }",
              "});"
            ]
          }
        },
        {
          "listen": "test",
          "script": {
            "type": "text/javascript",
            "exec": [
              "const Ajv = require('ajv');",
              "const ajv = new Ajv({ allErrors: true });",
              "",
              "const loginSchema = {",
              "    $schema: 'http://json-schema.org/draft-07/schema#',",
              "    type: 'object',",
              "    required: ['user', 'token'],",
              "    additionalProperties: true,",
              "    properties: {",
              "        user: {",
              "            type: 'object',",
              "            required: ['_id', 'firstName', 'lastName', 'email', '__v'],",
              "            additionalProperties: true,",
              "            properties: {",
              "                _id: { type: 'string', minLength: 1 },",
              "                firstName: { type: 'string', minLength: 1 },",
              "                lastName: { type: 'string', minLength: 1 },",
              "                email: { type: 'string', minLength: 3 },",
              "                __v: { type: 'integer' }",
              "            }",
              "        },",
              "        token: { type: 'string', minLength: 10 }",
              "    }",
              "};",
              "",
              "pm.test('Status code is 200 OK', function () {",
              "    pm.response.to.have.status(200);",
              "});",
              "",
              "const json = pm.response.json();",
              "",
              "pm.test('Login response matches Ajv Draft-07 schema', function () {",
              "    const valid = ajv.validate(loginSchema, json);",
              "    pm.expect(valid, ajv.errorsText()).to.be.true;",
              "});",
              "",
              "pm.test('Logged-in user email matches configured userEmail', function () {",
              "    const expectedEmail = String(pm.variables.get('userEmail')).toLowerCase();",
              "    pm.expect(String(json.user.email).toLowerCase()).to.eql(expectedEmail);",
              "    pm.expect(json.token).to.be.a('string').and.not.be.empty;",
              "});",
              "",
              "pm.environment.set('authToken', json.token);",
              "pm.environment.set('userId', json.user._id);"
            ]
          }
        }
      ],
      "request": {
        "method": "POST",
        "header": [
          {
            "key": "Content-Type",
            "value": "application/json",
            "type": "text"
          }
        ],
        "body": {
          "mode": "raw",
          "raw": "{\n  \"email\": \"{{userEmail}}\",\n  \"password\": \"{{userPassword}}\"\n}",
          "options": {
            "raw": {
              "language": "json"
            }
          }
        },
        "url": {
          "raw": "{{baseUrl}}/users/login",
          "host": [
            "{{baseUrl}}"
          ],
          "path": [
            "users",
            "login"
          ]
        }
      },
      "response": []
    },
    {
      "name": "02_Create_Contact",
      "event": [
        {
          "listen": "test",
          "script": {
            "type": "text/javascript",
            "exec": [
              "const Ajv = require('ajv');",
              "const ajv = new Ajv({ allErrors: true });",
              "",
              "const contactSchema = {",
              "    $schema: 'http://json-schema.org/draft-07/schema#',",
              "    type: 'object',",
              "    required: ['_id', 'firstName', 'lastName', 'owner', '__v'],",
              "    additionalProperties: true,",
              "    properties: {",
              "        _id: { type: 'string', minLength: 1 },",
              "        firstName: { type: 'string', minLength: 1 },",
              "        lastName: { type: 'string', minLength: 1 },",
              "        birthdate: { type: 'string' },",
              "        email: { type: 'string' },",
              "        phone: { type: 'string' },",
              "        street1: { type: 'string' },",
              "        street2: { type: 'string' },",
              "        city: { type: 'string' },",
              "        stateProvince: { type: 'string' },",
              "        postalCode: { type: 'string' },",
              "        country: { type: 'string' },",
              "        owner: { type: 'string', minLength: 1 },",
              "        __v: { type: 'integer' }",
              "    }",
              "};",
              "",
              "pm.test('Status code is 201 Created', function () {",
              "    pm.response.to.have.status(201);",
              "});",
              "",
              "const json = pm.response.json();",
              "",
              "pm.test('Created contact matches Ajv Draft-07 schema', function () {",
              "    const valid = ajv.validate(contactSchema, json);",
              "    pm.expect(valid, ajv.errorsText()).to.be.true;",
              "});",
              "",
              "pm.test('Created contact payload fields and owner match request data', function () {",
              "    const fields = ['firstName', 'lastName', 'birthdate', 'email', 'phone', 'street1', 'street2', 'city', 'stateProvince', 'postalCode', 'country'];",
              "    fields.forEach(function (field) {",
              "        pm.expect(json[field], `Field mismatch for ${field}`).to.eql(pm.variables.get(field));",
              "    });",
              "    pm.expect(json.owner).to.eql(pm.environment.get('userId'));",
              "});",
              "",
              "pm.environment.set('contactId', json._id);"
            ]
          }
        }
      ],
      "request": {
        "method": "POST",
        "header": [
          {
            "key": "Authorization",
            "value": "Bearer {{authToken}}",
            "type": "text"
          },
          {
            "key": "Content-Type",
            "value": "application/json",
            "type": "text"
          }
        ],
        "body": {
          "mode": "raw",
          "raw": "{\n  \"firstName\": \"{{firstName}}\",\n  \"lastName\": \"{{lastName}}\",\n  \"birthdate\": \"{{birthdate}}\",\n  \"email\": \"{{email}}\",\n  \"phone\": \"{{phone}}\",\n  \"street1\": \"{{street1}}\",\n  \"street2\": \"{{street2}}\",\n  \"city\": \"{{city}}\",\n  \"stateProvince\": \"{{stateProvince}}\",\n  \"postalCode\": \"{{postalCode}}\",\n  \"country\": \"{{country}}\"\n}",
          "options": {
            "raw": {
              "language": "json"
            }
          }
        },
        "url": {
          "raw": "{{baseUrl}}/contacts",
          "host": [
            "{{baseUrl}}"
          ],
          "path": [
            "contacts"
          ]
        }
      },
      "response": []
    },
    {
      "name": "03_Get_Contact_By_Id",
      "event": [
        {
          "listen": "test",
          "script": {
            "type": "text/javascript",
            "exec": [
              "const Ajv = require('ajv');",
              "const ajv = new Ajv({ allErrors: true });",
              "",
              "const contactSchema = {",
              "    $schema: 'http://json-schema.org/draft-07/schema#',",
              "    type: 'object',",
              "    required: ['_id', 'firstName', 'lastName', 'owner', '__v'],",
              "    additionalProperties: true,",
              "    properties: {",
              "        _id: { type: 'string', minLength: 1 },",
              "        firstName: { type: 'string', minLength: 1 },",
              "        lastName: { type: 'string', minLength: 1 },",
              "        birthdate: { type: 'string' },",
              "        email: { type: 'string' },",
              "        phone: { type: 'string' },",
              "        street1: { type: 'string' },",
              "        street2: { type: 'string' },",
              "        city: { type: 'string' },",
              "        stateProvince: { type: 'string' },",
              "        postalCode: { type: 'string' },",
              "        country: { type: 'string' },",
              "        owner: { type: 'string', minLength: 1 },",
              "        __v: { type: 'integer' }",
              "    }",
              "};",
              "",
              "pm.test('Status code is 200 OK', function () {",
              "    pm.response.to.have.status(200);",
              "});",
              "",
              "const json = pm.response.json();",
              "",
              "pm.test('Fetched contact matches Ajv Draft-07 schema', function () {",
              "    const valid = ajv.validate(contactSchema, json);",
              "    pm.expect(valid, ajv.errorsText()).to.be.true;",
              "});",
              "",
              "pm.test('Fetched contact _id, owner, and all fields match created contact', function () {",
              "    pm.expect(json._id).to.eql(pm.environment.get('contactId'));",
              "    pm.expect(json.owner).to.eql(pm.environment.get('userId'));",
              "    const fields = ['firstName', 'lastName', 'birthdate', 'email', 'phone', 'street1', 'street2', 'city', 'stateProvince', 'postalCode', 'country'];",
              "    fields.forEach(function (field) {",
              "        pm.expect(json[field], `Field mismatch for ${field}`).to.eql(pm.variables.get(field));",
              "    });",
              "});"
            ]
          }
        }
      ],
      "request": {
        "method": "GET",
        "header": [
          {
            "key": "Authorization",
            "value": "Bearer {{authToken}}",
            "type": "text"
          }
        ],
        "url": {
          "raw": "{{baseUrl}}/contacts/{{contactId}}",
          "host": [
            "{{baseUrl}}"
          ],
          "path": [
            "contacts",
            "{{contactId}}"
          ]
        }
      },
      "response": []
    },
    {
      "name": "04_Get_Contact_List",
      "event": [
        {
          "listen": "test",
          "script": {
            "type": "text/javascript",
            "exec": [
              "const Ajv = require('ajv');",
              "const ajv = new Ajv({ allErrors: true });",
              "",
              "const contactSchema = {",
              "    $schema: 'http://json-schema.org/draft-07/schema#',",
              "    type: 'object',",
              "    required: ['_id', 'firstName', 'lastName', 'owner', '__v'],",
              "    additionalProperties: true,",
              "    properties: {",
              "        _id: { type: 'string', minLength: 1 },",
              "        firstName: { type: 'string', minLength: 1 },",
              "        lastName: { type: 'string', minLength: 1 },",
              "        birthdate: { type: 'string' },",
              "        email: { type: 'string' },",
              "        phone: { type: 'string' },",
              "        street1: { type: 'string' },",
              "        street2: { type: 'string' },",
              "        city: { type: 'string' },",
              "        stateProvince: { type: 'string' },",
              "        postalCode: { type: 'string' },",
              "        country: { type: 'string' },",
              "        owner: { type: 'string', minLength: 1 },",
              "        __v: { type: 'integer' }",
              "    }",
              "};",
              "",
              "const contactListSchema = {",
              "    $schema: 'http://json-schema.org/draft-07/schema#',",
              "    type: 'array',",
              "    minItems: 1,",
              "    items: contactSchema",
              "};",
              "",
              "pm.test('Status code is 200 OK', function () {",
              "    pm.response.to.have.status(200);",
              "});",
              "",
              "const json = pm.response.json();",
              "",
              "pm.test('Contact list matches Ajv Draft-07 array schema', function () {",
              "    const valid = ajv.validate(contactListSchema, json);",
              "    pm.expect(valid, ajv.errorsText()).to.be.true;",
              "});",
              "",
              "pm.test('Created contactId is present in contact list with matching data', function () {",
              "    const targetId = pm.environment.get('contactId');",
              "    const matched = json.find(function (item) { return item._id === targetId; });",
              "    pm.expect(matched, `Contact ${targetId} not found in list`).to.be.an('object');",
              "    pm.expect(matched.firstName).to.eql(pm.variables.get('firstName'));",
              "    pm.expect(matched.lastName).to.eql(pm.variables.get('lastName'));",
              "    pm.expect(matched.email).to.eql(pm.variables.get('email'));",
              "    pm.expect(matched.owner).to.eql(pm.environment.get('userId'));",
              "});"
            ]
          }
        }
      ],
      "request": {
        "method": "GET",
        "header": [
          {
            "key": "Authorization",
            "value": "Bearer {{authToken}}",
            "type": "text"
          }
        ],
        "url": {
          "raw": "{{baseUrl}}/contacts",
          "host": [
            "{{baseUrl}}"
          ],
          "path": [
            "contacts"
          ]
        }
      },
      "response": []
    },
    {
      "name": "05_Update_Contact_PUT",
      "event": [
        {
          "listen": "test",
          "script": {
            "type": "text/javascript",
            "exec": [
              "const Ajv = require('ajv');",
              "const ajv = new Ajv({ allErrors: true });",
              "",
              "const contactSchema = {",
              "    $schema: 'http://json-schema.org/draft-07/schema#',",
              "    type: 'object',",
              "    required: ['_id', 'firstName', 'lastName', 'owner', '__v'],",
              "    additionalProperties: true,",
              "    properties: {",
              "        _id: { type: 'string', minLength: 1 },",
              "        firstName: { type: 'string', minLength: 1 },",
              "        lastName: { type: 'string', minLength: 1 },",
              "        birthdate: { type: 'string' },",
              "        email: { type: 'string' },",
              "        phone: { type: 'string' },",
              "        street1: { type: 'string' },",
              "        street2: { type: 'string' },",
              "        city: { type: 'string' },",
              "        stateProvince: { type: 'string' },",
              "        postalCode: { type: 'string' },",
              "        country: { type: 'string' },",
              "        owner: { type: 'string', minLength: 1 },",
              "        __v: { type: 'integer' }",
              "    }",
              "};",
              "",
              "pm.test('Status code is 200 OK', function () {",
              "    pm.response.to.have.status(200);",
              "});",
              "",
              "const json = pm.response.json();",
              "",
              "pm.test('PUT updated contact matches Ajv Draft-07 schema', function () {",
              "    const valid = ajv.validate(contactSchema, json);",
              "    pm.expect(valid, ajv.errorsText()).to.be.true;",
              "});",
              "",
              "pm.test('PUT response reflects all updated fields and preserves _id and owner', function () {",
              "    pm.expect(json._id).to.eql(pm.environment.get('contactId'));",
              "    pm.expect(json.owner).to.eql(pm.environment.get('userId'));",
              "    const fields = ['firstName', 'lastName', 'birthdate', 'email', 'phone', 'street1', 'street2', 'city', 'stateProvince', 'postalCode', 'country'];",
              "    fields.forEach(function (field) {",
              "        pm.expect(json[field], `Updated field mismatch for ${field}`).to.eql(pm.variables.get('upd_' + field));",
              "    });",
              "});"
            ]
          }
        }
      ],
      "request": {
        "method": "PUT",
        "header": [
          {
            "key": "Authorization",
            "value": "Bearer {{authToken}}",
            "type": "text"
          },
          {
            "key": "Content-Type",
            "value": "application/json",
            "type": "text"
          }
        ],
        "body": {
          "mode": "raw",
          "raw": "{\n  \"firstName\": \"{{upd_firstName}}\",\n  \"lastName\": \"{{upd_lastName}}\",\n  \"birthdate\": \"{{upd_birthdate}}\",\n  \"email\": \"{{upd_email}}\",\n  \"phone\": \"{{upd_phone}}\",\n  \"street1\": \"{{upd_street1}}\",\n  \"street2\": \"{{upd_street2}}\",\n  \"city\": \"{{upd_city}}\",\n  \"stateProvince\": \"{{upd_stateProvince}}\",\n  \"postalCode\": \"{{upd_postalCode}}\",\n  \"country\": \"{{upd_country}}\"\n}",
          "options": {
            "raw": {
              "language": "json"
            }
          }
        },
        "url": {
          "raw": "{{baseUrl}}/contacts/{{contactId}}",
          "host": [
            "{{baseUrl}}"
          ],
          "path": [
            "contacts",
            "{{contactId}}"
          ]
        }
      },
      "response": []
    },
    {
      "name": "06_Partial_Update_Contact_PATCH",
      "event": [
        {
          "listen": "test",
          "script": {
            "type": "text/javascript",
            "exec": [
              "const Ajv = require('ajv');",
              "const ajv = new Ajv({ allErrors: true });",
              "",
              "const contactSchema = {",
              "    $schema: 'http://json-schema.org/draft-07/schema#',",
              "    type: 'object',",
              "    required: ['_id', 'firstName', 'lastName', 'owner', '__v'],",
              "    additionalProperties: true,",
              "    properties: {",
              "        _id: { type: 'string', minLength: 1 },",
              "        firstName: { type: 'string', minLength: 1 },",
              "        lastName: { type: 'string', minLength: 1 },",
              "        birthdate: { type: 'string' },",
              "        email: { type: 'string' },",
              "        phone: { type: 'string' },",
              "        street1: { type: 'string' },",
              "        street2: { type: 'string' },",
              "        city: { type: 'string' },",
              "        stateProvince: { type: 'string' },",
              "        postalCode: { type: 'string' },",
              "        country: { type: 'string' },",
              "        owner: { type: 'string', minLength: 1 },",
              "        __v: { type: 'integer' }",
              "    }",
              "};",
              "",
              "pm.test('Status code is 200 OK', function () {",
              "    pm.response.to.have.status(200);",
              "});",
              "",
              "const json = pm.response.json();",
              "",
              "pm.test('PATCH updated contact matches Ajv Draft-07 schema', function () {",
              "    const valid = ajv.validate(contactSchema, json);",
              "    pm.expect(valid, ajv.errorsText()).to.be.true;",
              "});",
              "",
              "pm.test('PATCH updates firstName while keeping lastName, email, _id, and owner unchanged', function () {",
              "    pm.expect(json._id).to.eql(pm.environment.get('contactId'));",
              "    pm.expect(json.owner).to.eql(pm.environment.get('userId'));",
              "    pm.expect(json.firstName).to.eql(pm.variables.get('patch_firstName'));",
              "    pm.expect(json.lastName).to.eql(pm.variables.get('upd_lastName'));",
              "    pm.expect(json.email).to.eql(pm.variables.get('upd_email'));",
              "});"
            ]
          }
        }
      ],
      "request": {
        "method": "PATCH",
        "header": [
          {
            "key": "Authorization",
            "value": "Bearer {{authToken}}",
            "type": "text"
          },
          {
            "key": "Content-Type",
            "value": "application/json",
            "type": "text"
          }
        ],
        "body": {
          "mode": "raw",
          "raw": "{\n  \"firstName\": \"{{patch_firstName}}\"\n}",
          "options": {
            "raw": {
              "language": "json"
            }
          }
        },
        "url": {
          "raw": "{{baseUrl}}/contacts/{{contactId}}",
          "host": [
            "{{baseUrl}}"
          ],
          "path": [
            "contacts",
            "{{contactId}}"
          ]
        }
      },
      "response": []
    },
    {
      "name": "07_Delete_Contact",
      "event": [
        {
          "listen": "test",
          "script": {
            "type": "text/javascript",
            "exec": [
              "pm.test('Status code is 200 OK', function () {",
              "    pm.response.to.have.status(200);",
              "});",
              "",
              "pm.test('Response body confirms contact deletion', function () {",
              "    pm.expect(pm.response.text().trim()).to.eql('Contact deleted');",
              "});"
            ]
          }
        }
      ],
      "request": {
        "method": "DELETE",
        "header": [
          {
            "key": "Authorization",
            "value": "Bearer {{authToken}}",
            "type": "text"
          }
        ],
        "url": {
          "raw": "{{baseUrl}}/contacts/{{contactId}}",
          "host": [
            "{{baseUrl}}"
          ],
          "path": [
            "contacts",
            "{{contactId}}"
          ]
        }
      },
      "response": []
    },
    {
      "name": "08_Verify_Contact_Deleted",
      "event": [
        {
          "listen": "test",
          "script": {
            "type": "text/javascript",
            "exec": [
              "pm.test('Status code is 404 Not Found for deleted contact', function () {",
              "    pm.response.to.have.status(404);",
              "});",
              "",
              "pm.environment.unset('contactId');"
            ]
          }
        }
      ],
      "request": {
        "method": "GET",
        "header": [
          {
            "key": "Authorization",
            "value": "Bearer {{authToken}}",
            "type": "text"
          }
        ],
        "url": {
          "raw": "{{baseUrl}}/contacts/{{contactId}}",
          "host": [
            "{{baseUrl}}"
          ],
          "path": [
            "contacts",
            "{{contactId}}"
          ]
        }
      },
      "response": []
    }
  ]
}
```

### 3.4 Annotated Breakdown of Pre-Request and Test Scripts

Review this request-by-request breakdown to understand how variables, Ajv schema validation, and assertions chain across the collection:

1. `01_Login_User` Pre-request script calls `pm.environment.unset('contactId')` so a previously interrupted run never leaks an old ID into the current iteration. It reads `baseUrl`, `userEmail`, `userPassword`, `userFirstName`, `userLastName`, and `autoRegisterIfMissing` through `pm.variables.get(...)`, throws an explicit error if required credentials are missing, and sends an asynchronous `pm.sendRequest` to `POST {{baseUrl}}/users/login`. When the API responds with `401` and `autoRegister` is `true`, the callback immediately sends a second `pm.sendRequest` to `POST {{baseUrl}}/users` to register the user before the main login request fires.
2. `01_Login_User` Test script imports `Ajv`, sets `{ allErrors: true }` so schema failures report every invalid property at once, and validates `loginSchema` (`user` object plus `token` string of at least 10 characters). It then compares `json.user.email` to `userEmail` in lowercase, asserts `json.token` is non-empty, and stores `authToken` and `userId` via `pm.environment.set(...)`.
3. `02_Create_Contact` Test script defines `contactSchema` with five required keys (`_id`, `firstName`, `lastName`, `owner`, `__v`) and optional string properties for the remaining contact fields, with `additionalProperties: true` so Mongoose metadata does not fail validation. After asserting HTTP `201` and Ajv schema compliance, it iterates over all 11 field names, checks each response field against `pm.variables.get(field)`, checks `json.owner === pm.environment.get('userId')`, and saves `json._id` to `contactId`.
4. `03_Get_Contact_By_Id` Test script asserts HTTP `200`, runs `contactSchema`, confirms `json._id` matches `contactId` and `json.owner` matches `userId`, and verifies all 11 fields persisted identically on the server.
5. `04_Get_Contact_List` Test script nests `contactSchema` inside `contactListSchema` (`type: 'array'`, `minItems: 1`). After validating the full array structure, it uses `json.find(...)` to locate the object matching `contactId` and verifies `firstName`, `lastName`, `email`, and `owner`.
6. `05_Update_Contact_PUT` Test script asserts HTTP `200`, runs `contactSchema`, confirms `_id` and `owner` did not change, and verifies all 11 fields now equal `pm.variables.get('upd_' + field)`.
7. `06_Partial_Update_Contact_PATCH` Test script asserts HTTP `200`, runs `contactSchema`, confirms `firstName` updated to `patch_firstName`, and proves partial-update safety by checking that `lastName` and `email` retained their `upd_*` values while `_id` and `owner` stayed constant.
8. `07_Delete_Contact` Test script asserts HTTP `200` and trims `pm.response.text()` to verify exact equality with `'Contact deleted'`.
9. `08_Verify_Contact_Deleted` Test script asserts HTTP `404` on `GET /contacts/{{contactId}}` and executes `pm.environment.unset('contactId')` so Iteration 2 starts cleanly.

---

## 4. Execution and Verified Run Evidence

### Verified Newman Command

Run Newman from inside `XX_Module_2\`, capturing both the JSON report and the CLI console transcript:

```powershell
cd "c:\Program Files (x86)\sahilaw\STLC\State_Competition_XX_Deliverables\XX_Module_2"
npx --yes newman run ContactList_Chained_CRUD.postman_collection.json -e ContactList_Env.postman_environment.json -d contacts_test_data.json --reporters cli,json --reporter-json-export run-results/newman-run-report.json | Tee-Object -FilePath run-results/newman-cli-output.txt
```

### Verified Run Metrics (`newman-run-report.json` and `newman-cli-output.txt`)

| Metric | Verified Result | Notes |
|---|---|---|
| Iterations | `2 / 2` (`0` failed) | Iteration 1: Aarav Sharma; Iteration 2: Diya Nair |
| Collection requests executed | `16 / 16` (`0` failed) | 8 collection items per iteration across 2 iterations |
| Total HTTP requests sent | `19` (`0` failed) | 16 main requests plus 3 `pm.sendRequest` pre-request calls |
| Pre-request scripts executed | `2` (`0` failed) | `01_Login_User` pre-request script ran once per iteration |
| Test scripts executed | `16` (`0` failed) | One test script per collection request |
| Assertions | `42 / 42` passed (`0` failed) | 21 assertions per iteration (`3+3+3+3+3+3+2+1`) |
| Total run duration | `7.2s` (`7,233ms`) | Measured from `started` to `completed` in `newman-run-report.json` |
| Average response time | `295ms` (`295.58ms`) | Min `242ms`, Max `1010ms`, Standard deviation `169ms` |
| Total data received | `4.53kB` (approx) | Across all 19 HTTP responses |

Why `19` HTTP requests appear for `16` collection items: in Iteration 1, the Heroku database did not yet hold `indiskills_state_2025_xx@example.com`, so `01_Login_User`'s pre-request script received `401 Unauthorized`, called `POST /users` (`201 Created`), and then the main `01_Login_User` request executed (`200 OK`). In Iteration 2, the account already existed, so the pre-request login check returned `200 OK` immediately without calling `POST /users` again.

### Verified CLI Console Output (`run-results/newman-cli-output.txt`)

```text
newman

ContactList_Chained_CRUD

Iteration 1/2

→ 01_Login_User
  POST https://thinking-tester-contact-list.herokuapp.com/users/login [401 Unauthorized, 659B, 1010ms]
  POST https://thinking-tester-contact-list.herokuapp.com/users [201 Created, 1.28kB, 328ms]
  ┌
  │ 'Auto-register user HTTP status:', 201
  └
  POST https://thinking-tester-contact-list.herokuapp.com/users/login [200 OK, 1.27kB, 282ms]
  √  Status code is 200 OK
  √  Login response matches Ajv Draft-07 schema
  √  Logged-in user email matches configured userEmail

→ 02_Create_Contact
  POST https://thinking-tester-contact-list.herokuapp.com/contacts [201 Created, 1.08kB, 252ms]
  √  Status code is 201 Created
  √  Created contact matches Ajv Draft-07 schema
  √  Created contact payload fields and owner match request data

→ 03_Get_Contact_By_Id
  GET https://thinking-tester-contact-list.herokuapp.com/contacts/6b200271d14c960015160021 [200 OK, 1.08kB, 243ms]
  √  Status code is 200 OK
  √  Fetched contact matches Ajv Draft-07 schema
  √  Fetched contact _id, owner, and all fields match created contact

→ 04_Get_Contact_List
  GET https://thinking-tester-contact-list.herokuapp.com/contacts [200 OK, 1.08kB, 245ms]
  √  Status code is 200 OK
  √  Contact list matches Ajv Draft-07 array schema
  √  Created contactId is present in contact list with matching data

→ 05_Update_Contact_PUT
  PUT https://thinking-tester-contact-list.herokuapp.com/contacts/6b200271d14c960015160021 [200 OK, 1.09kB, 247ms]
  √  Status code is 200 OK
  √  PUT updated contact matches Ajv Draft-07 schema
  √  PUT response reflects all updated fields and preserves _id and owner

→ 06_Partial_Update_Contact_PATCH
  PATCH https://thinking-tester-contact-list.herokuapp.com/contacts/6b200271d14c960015160021 [200 OK, 1.1kB, 250ms]
  √  Status code is 200 OK
  √  PATCH updated contact matches Ajv Draft-07 schema
  √  PATCH updates firstName while keeping lastName, email, _id, and owner unchanged

→ 07_Delete_Contact
  DELETE https://thinking-tester-contact-list.herokuapp.com/contacts/6b200271d14c960015160021 [200 OK, 758B, 249ms]
  √  Status code is 200 OK
  √  Response body confirms contact deletion

→ 08_Verify_Contact_Deleted
  GET https://thinking-tester-contact-list.herokuapp.com/contacts/6b200271d14c960015160021 [404 Not Found, 668B, 246ms]
  √  Status code is 404 Not Found for deleted contact

Iteration 2/2

→ 01_Login_User
  POST https://thinking-tester-contact-list.herokuapp.com/users/login [200 OK, 1.28kB, 270ms]
  POST https://thinking-tester-contact-list.herokuapp.com/users/login [200 OK, 1.28kB, 265ms]
  √  Status code is 200 OK
  √  Login response matches Ajv Draft-07 schema
  √  Logged-in user email matches configured userEmail

→ 02_Create_Contact
  POST https://thinking-tester-contact-list.herokuapp.com/contacts [201 Created, 1.07kB, 251ms]
  √  Status code is 201 Created
  √  Created contact matches Ajv Draft-07 schema
  √  Created contact payload fields and owner match request data

→ 03_Get_Contact_By_Id
  GET https://thinking-tester-contact-list.herokuapp.com/contacts/6b20027453b8e800153a5194 [200 OK, 1.07kB, 245ms]
  √  Status code is 200 OK
  √  Fetched contact matches Ajv Draft-07 schema
  √  Fetched contact _id, owner, and all fields match created contact

→ 04_Get_Contact_List
  GET https://thinking-tester-contact-list.herokuapp.com/contacts [200 OK, 1.07kB, 242ms]
  √  Status code is 200 OK
  √  Contact list matches Ajv Draft-07 array schema
  √  Created contactId is present in contact list with matching data

→ 05_Update_Contact_PUT
  PUT https://thinking-tester-contact-list.herokuapp.com/contacts/6b20027453b8e800153a5194 [200 OK, 1.07kB, 250ms]
  √  Status code is 200 OK
  √  PUT updated contact matches Ajv Draft-07 schema
  √  PUT response reflects all updated fields and preserves _id and owner

→ 06_Partial_Update_Contact_PATCH
  PATCH https://thinking-tester-contact-list.herokuapp.com/contacts/6b20027453b8e800153a5194 [200 OK, 1.09kB, 250ms]
  √  Status code is 200 OK
  √  PATCH updated contact matches Ajv Draft-07 schema
  √  PATCH updates firstName while keeping lastName, email, _id, and owner unchanged

→ 07_Delete_Contact
  DELETE https://thinking-tester-contact-list.herokuapp.com/contacts/6b20027453b8e800153a5194 [200 OK, 758B, 246ms]
  √  Status code is 200 OK
  √  Response body confirms contact deletion

→ 08_Verify_Contact_Deleted
  GET https://thinking-tester-contact-list.herokuapp.com/contacts/6b20027453b8e800153a5194 [404 Not Found, 668B, 245ms]
  √  Status code is 404 Not Found for deleted contact

┌─────────────────────────┬─────────────────────┬─────────────────────┐
│                         │            executed │              failed │
├─────────────────────────┼─────────────────────┼─────────────────────┤
│              iterations │                   2 │                   0 │
├─────────────────────────┼─────────────────────┼─────────────────────┤
│                requests │                  19 │                   0 │
├─────────────────────────┼─────────────────────┼─────────────────────┤
│            test-scripts │                  16 │                   0 │
├─────────────────────────┼─────────────────────┼─────────────────────┤
│      prerequest-scripts │                   2 │                   0 │
├─────────────────────────┼─────────────────────┼─────────────────────┤
│              assertions │                  42 │                   0 │
├─────────────────────────┴─────────────────────┴─────────────────────┤
│ total run duration: 7.2s                                            │
├─────────────────────────────────────────────────────────────────────┤
│ total data received: 4.53kB (approx)                                │
├─────────────────────────────────────────────────────────────────────┤
│ average response time: 295ms [min: 242ms, max: 1010ms, s.d.: 169ms] │
└─────────────────────────────────────────────────────────────────────┘
```

### Summary of `run-results/` Artifacts

1. `run-results/newman-run-report.json`: Complete raw Newman run export containing environment metadata, every HTTP request/response payload, timing breakdown, and individual assertion outcomes.
2. `run-results/newman-cli-output.txt`: Plain-text terminal output showing all 16 collection requests, response codes, latency per call, and the summary grid (`42` assertions, `0` failed).
3. `run-results/newman-run-summary.html`: Self-contained HTML report rendered from `newman-run-report.json` showing the `PASSED` status badge, summary metric cards (`2/2` iterations, `16/16` collection requests, `42/42` assertions), the Iteration Datasets table, and per-request assertion details.

---

## 5. Competition Adaptation Playbook

Competition prompts change the target API, authentication scheme, payload shape, or resource hierarchy. Use the checklist, architecture table, and modification patterns below to adapt this Postman suite without rebuilding from scratch.

### Pre-Submission Checklist for API Modules

1. Confirm `baseUrl`, credentials, and all resource endpoints contain zero hardcoded local machine paths or personal email collisions.
2. Confirm runtime tokens (`authToken`, `userId`, `contactId`) start blank in the exported environment file so a clean run populates them rather than relying on stale values.
3. Confirm the collection runs cleanly from scratch when the target database is empty (for example, after a server reset or container restart).
4. Confirm every request verifies HTTP status code, JSON Schema structure (with Ajv Draft-07), and exact payload values from the iteration data file.
5. Confirm the data file contains at least the minimum required datasets (two or more distinct records) and cleans up created records (`DELETE` + post-delete verification).
6. Confirm exported `.postman_collection.json`, `.postman_environment.json`, data file, `README.md`, and `run-results/` reports sit inside `XX_Module_2\` and pass a fresh Newman execution with `0` failures.
7. Confirm `XX_Deliverables.zip` includes `XX_Module_2\` at the root level alongside `XX_Module_1\` and `XX_Module_3\`.

### Architecture Mapping Table

| Suite Layer | Current Artifact / Key in `XX_Module_2` | Responsibility | What Changes for a New Competition API |
|---|---|---|---|
| Environment Variables | `ContactList_Env.postman_environment.json` (`baseUrl`, `userEmail`, `userPassword`, `authToken`, `userId`, `contactId`) | Stores target host, credentials, and chained runtime IDs | Rename `userEmail`/`userPassword` to `apiKey`, `clientId`/`clientSecret`, or `username`; rename `contactId` to the target resource ID (e.g., `orderId`) |
| Data File | `contacts_test_data.json` (array of 2 objects with initial, `upd_*`, `patch_*` keys) | Drives multiple iterations and decouples test values from requests | Update field names to match the new domain entity (e.g., `title`, `status`, `amount`, `upd_status`) while keeping at least 2 distinct objects |
| Pre-request Chain | `01_Login_User` pre-request (`pm.sendRequest` login + `/users` signup fallback, `pm.environment.unset('contactId')`) | Guarantees a clean iteration state and ensures the auth principal exists | Replace with OAuth2 token exchange, Basic Auth encoding, CSRF token fetch, or remove if the API uses a static API key |
| Response Schema | Ajv Draft-07 schemas (`loginSchema`, `contactSchema`, `contactListSchema`) | Enforces structural types, required keys, and array shapes on every JSON response | Update `required`, `properties`, and nested wrapper paths (`data`, `items`) to match the new API contract |
| Cleanup | `07_Delete_Contact` + `08_Verify_Contact_Deleted` (`pm.environment.unset('contactId')`) | Removes test data on the server and resets chained IDs before the next iteration | Update delete HTTP status (`200` vs `204`), response body check, and post-delete verification status (`404` vs `410`) |

### Modification Patterns for Alternate Competition APIs

#### Pattern 1: Alternate Authentication Schemes

1. API Key in header or query parameter: Remove `01_Login_User` or keep a lightweight health-check request as `01_Health_Check`. Store `apiKey` as a `secret` variable in the environment, then add header `X-API-Key: {{apiKey}}` (or query parameter `?api_key={{apiKey}}`) on requests `02` through `08`.
2. HTTP Basic Auth: Store `username` and `password` in the environment and add a collection-level or request-level Basic Auth header, or compute it in a pre-request script:
```javascript
const user = pm.variables.get('username');
const pass = pm.variables.get('password');
const encoded = CryptoJS.enc.Base64.stringify(CryptoJS.enc.Utf8.parse(`${user}:${pass}`));
pm.environment.set('basicAuthHeader', `Basic ${encoded}`);
```
Then send `Authorization: {{basicAuthHeader}}` on protected requests.
3. Session Cookie authentication: When login returns `Set-Cookie` instead of a JSON `token`, Postman and Newman store cookies automatically in the cookie jar for the host. Update `loginSchema` in `01_Login_User` to omit `token`, verify `pm.cookies.has('sessionId')` (using the API's cookie name), and omit the `Authorization: Bearer` header on subsequent requests.
4. OAuth2 `client_credentials` flow: Replace `01_Login_User`'s request body with `application/x-www-form-urlencoded` (`grant_type=client_credentials`, `client_id={{clientId}}`, `client_secret={{clientSecret}}`, `scope={{scope}}`), assert `access_token` and `token_type` in the test script, and store `pm.environment.set('authToken', json.access_token)`.

#### Pattern 2: Nested Response Envelopes and Varying ID Keys

Many REST APIs wrap payloads inside an envelope such as `{"status":"success","data":{"id":"...","attributes":{...}}}` or return `uuid` / `id` instead of MongoDB's `_id`. Update three places consistently:

1. Ajv schema: Wrap the entity properties inside `data` and switch `_id` to the actual key name:
```javascript
const envelopeSchema = {
    $schema: 'http://json-schema.org/draft-07/schema#',
    type: 'object',
    required: ['status', 'data'],
    properties: {
        status: { type: 'string' },
        data: {
            type: 'object',
            required: ['id', 'name'],
            properties: {
                id: { type: 'string', minLength: 1 },
                name: { type: 'string', minLength: 1 }
            }
        }
    }
};
```
2. Extraction and assertions: Read `const record = json.data;` before asserting fields, and chain with `pm.environment.set('resourceId', record.id);`.
3. Paginated list responses (`GET /resources`): If the list endpoint returns `{"items":[...],"total":5}` instead of a root array, update `contactListSchema` to `type: 'object', required: ['items', 'total']` with `items: { type: 'array', minItems: 1, items: contactSchema }`, and search `json.items.find(...)`.

#### Pattern 3: `PUT` vs `PATCH` Update Semantics

1. APIs supporting only `PUT` or only `PATCH`: Keep the request method the API implements, and remove or split the unsupported step. When only `PATCH` exists, test both a multi-field update (`upd_*`) and a single-field update (`patch_*`) across two consecutive `PATCH` requests.
2. Update endpoints returning `204 No Content`: Some REST services return `204` with an empty body on `PUT` or `PATCH`. In that case, assert `pm.response.to.have.status(204)` on the update request, then insert a `GET {{baseUrl}}/resources/{{resourceId}}` verification request immediately afterward to run the Ajv schema and field assertions against the persisted state.

#### Pattern 4: HTTP Status Code Variations

1. Create returning `200 OK` instead of `201 Created`: Update `pm.response.to.have.status(201)` in `02_Create_*` to match the API's documented status code (or use `pm.expect(pm.response.code).to.be.oneOf([200, 201])` only if the specification explicitly allows both).
2. Delete returning `204 No Content` or JSON confirmation: For `204 No Content`, assert `pm.response.to.have.status(204)` and `pm.expect(pm.response.text()).to.be.empty`. For JSON confirmation such as `{"deleted": true}`, parse `const json = pm.response.json();` and assert `json.deleted === true`.
3. Post-delete `GET` returning `410 Gone` or `200` with `null`: Update `08_Verify_*_Deleted` to assert the exact documented code (`404` or `410`) before calling `pm.environment.unset('resourceId')`.

#### Pattern 5: Dynamic Ajv Schema Adjustments

1. Strict contract enforcement: Change `additionalProperties: true` to `additionalProperties: false` when the competition rubric requires catching unexpected server fields, and explicitly list every allowed field in `properties`.
2. Nullable optional fields: When an API returns `"birthdate": null` instead of omitting optional properties, update that property type in Ajv from `{ type: 'string' }` to `{ type: ['string', 'null'] }`.
3. Numeric, boolean, and enum fields: Use `{ type: 'number' }` (or `'integer'`), `{ type: 'boolean' }`, and `enum: ['OPEN', 'CLOSED']` when testing orders, invoices, or tasks with constrained statuses.

#### Pattern 6: Multi-Resource Chaining (`User -> Project -> Task`)

When a competition scenario chains parent and child entities, expand the collection sequence while keeping the clean teardown invariant:

1. `01_Login_User`: Authenticate and set `authToken` and `userId`.
2. `02_Create_Project`: `POST {{baseUrl}}/projects` with Bearer auth, validate project schema, and set `projectId`.
3. `03_Create_Task`: `POST {{baseUrl}}/projects/{{projectId}}/tasks` (or `POST {{baseUrl}}/tasks` with `"projectId": "{{projectId}}"` in the body), validate task schema, verify `json.projectId === pm.environment.get('projectId')`, and set `taskId`.
4. `04_Get_Task_By_Id` through `06_Update_Task`: Read and update `{{taskId}}` and confirm `projectId` remains linked.
5. `07_Delete_Task` and `08_Verify_Task_Deleted`: Delete the child resource first and assert `404`, unsetting `taskId`.
6. `09_Delete_Project` and `10_Verify_Project_Deleted`: Delete the parent resource second and assert `404`, unsetting `projectId` so the next data iteration begins with no orphan parent or child records.
