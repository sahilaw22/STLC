# Module 2: Contact List Chained CRUD API Suite

This folder contains the Postman Collection v2.1.0, Environment, iteration test data, and verified Newman execution reports for Module 2 against `https://thinking-tester-contact-list.herokuapp.com`.

## Files Included

- `ContactList_Chained_CRUD.postman_collection.json`: 8 chained requests (`01_Login_User` through `08_Verify_Contact_Deleted`) with Ajv Draft-07 schema assertions and exact data assertions.
- `ContactList_Env.postman_environment.json`: Parameterized environment variables (`baseUrl`, `userEmail`, `userPassword`, `userFirstName`, `userLastName`, `autoRegisterIfMissing`, `authToken`, `userId`, `contactId`).
- `contacts_test_data.json`: Array of 2 distinct contact datasets containing initial creation fields, `upd_*` full-update (`PUT`) fields, and `patch_firstName` (`PATCH`) fields.
- `run-results/newman-run-report.json`: Raw JSON report exported by Newman.
- `run-results/newman-cli-output.txt`: Captured Newman CLI console output.
- `run-results/newman-run-summary.html`: Formatted HTML execution report generated from `run-results/newman-run-report.json`.

## Running in Postman UI

1. Open Postman and click **Import**.
2. Import `ContactList_Chained_CRUD.postman_collection.json` and `ContactList_Env.postman_environment.json`.
3. Select **ContactList_Env** in the top-right environment dropdown. To test a different user, update `userEmail`, `userPassword`, `userFirstName`, and `userLastName` in the environment (or include `userEmail`/`userPassword` overrides in a row of `contacts_test_data.json`).
4. Click the collection name **ContactList_Chained_CRUD** and click **Run**.
5. Under **Data**, click **Select File** and choose `contacts_test_data.json` (Iterations automatically sets to `2`).
6. Click **Run ContactList_Chained_CRUD** and verify all 16 requests (2 iterations x 8 requests) pass with 0 failed assertions.

## Running via Newman CLI

From inside `XX_Module_2`:

```powershell
npx --yes newman run ContactList_Chained_CRUD.postman_collection.json -e ContactList_Env.postman_environment.json -d contacts_test_data.json --reporters cli,json --reporter-json-export run-results/newman-run-report.json
```
