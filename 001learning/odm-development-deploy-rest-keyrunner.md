# Deploy to Development and test REST with the browser and KeyRunner

Updated: 2026-12-18. Reference and onboarding guide for the Sample Review learning service.

[Learning plan](learning-plan.md) · [Milestone 12](milestone-12-deploy-development-api.md) · [Connect, publish, and synchronize](odm-cloud-connect-publish-sync.md)

## What this workflow does

```text
Eclipse: prepare deployment configuration
    → Publish configuration to the chosen Decision Center branch
    → Decision Center: deploy rules and XOM to Development
    → Rule Execution Server: inspect the installed version
    → Browser REST test / KeyRunner: send sample data and receive a decision
```

Think of Decision Center as the recipe workshop and Rule Execution Server as the kitchen. Publishing shares the editable recipe; deploying installs an executable version; calling the API supplies ingredients and gets a result. Git commit/push is a separate source-control action.

This guide uses synthetic learning inputs. It covers Development only. A successful deployment proves installation; executing a request checks behavior for that input.

## Recorded deployment and verification

| Item | Recorded value |
| --- | --- |
| Decision Center service | `sampleReviewRules` |
| Source branch | `learning-threshold-12` |
| Deployment configuration | `m12-development-reviewSample` |
| Configuration revision shown in deployment dialog | `v2.0` (artifact revision, not runtime version) |
| Configuration file | `sampleReviewRules/deployment/m12-development-reviewSample.dep` |
| Type / target | Nonproduction / Development Environment |
| Runtime RuleApp | `sampleReviewLearning/1.0` |
| Runtime ruleset | `reviewSample/1.0` |
| Explicit ruleset path | `/sampleReviewLearning/1.0/reviewSample/1.0` |
| Deployment report | `Report 2026-12-18_15-01-55-162` |
| Report time in browser | December 18, 2026, 9:01 AM |
| Deployment snapshot | `m12-development-reviewSample_2026-12-18_15-01-03-761` |
| Deployment result | Successful, confirmed by user from report; ruleset visible and enabled in RES |
| Browser execution | QC passed, measurements `[10, 12]` → `LOW`, reported by user after removing `measurementCount` |
| KeyRunner execution | User confirmed the supplied average-11 API setup worked; raw response/status was not captured in these notes |

The deployment snapshot name is also visible in the installed ruleset's `decisionservice.branch.name` property. It records deployment source; it is distinct from the editable `learning-threshold-12` branch and from the previously proposed M11 tested snapshot.

This is a pause point, not a claim that all Milestone 12 tests passed. Average 12, the other boundary/validation API cases, and curl execution have not been recorded. Milestone 11's local re-export and regression rerun remain explicitly skipped by agreement. No credentials or raw authenticated requests are included here.

## 1. Prepare the deployment configuration in Eclipse

Prerequisites: the learning service is already published, Eclipse is connected to the correct Decision Center branch, and the required Java XOM is published/managed for cloud execution. See the synchronization reference for initial setup. The `Deploy the XOM` option alone does not create the model or replace initial XOM setup.

Create/open the separate deployment configuration under `sampleReviewRules/deployment`. Keep `localReview.dep` for its existing local-export workflow. Both files are deployment configurations; their selected operations, RuleApp names, XOM handling, and destinations determine their purpose.

Use these settings:

| Setting | Value for this exercise |
| --- | --- |
| Name | `m12-development-reviewSample` |
| Type | Nonproduction |
| RuleApp Name | `sampleReviewLearning` |
| RuleApp Base Version | `1.0` |
| Deploy the XOM | Yes |
| Included decision operation | `reviewSample` only |
| Operation Enabled / Base Version | Checked / `1.0` |
| Ruleset version policy | Increment minor version numbers |
| Debug / Trace | Off |
| Target Servers | Development Environment only |

In **Decision Operations**, add `reviewSample`, select it, and check its settings. In **Target Servers**, use the plus button, select the existing nonproduction **Development Environment** connection, and finish. Save, reopen if needed, and confirm **Problems** contains no deployment validation errors. Review any warnings separately.

## 2. Publish the configuration to Decision Center

1. Open Eclipse's **Synchronize** view and refresh once. Wait for background work to finish.
2. Confirm the heading identifies `sampleReviewRules - learning-threshold-12`.
3. Expand `deployment`; select the outgoing `m12-development-reviewSample.dep` addition/change.
4. Right-click that file → **Publish**. Inspect any red conflict before choosing an override.
5. In the browser, refresh **Decision Center → sampleReviewRules → learning-threshold-12 → Deployments → Configurations**.
6. Open the configuration and confirm RuleApp, operation, and target.

Publishing the configuration does not execute a runtime deployment. IBM documents the outgoing **Publish** and incoming **Update** commands in its [synchronization guide](https://www.ibm.com/docs/en/odmoc?topic=designer-synchronization-commands-in-rule).

## 3. Check the shared environment and deploy

From the [cloud portal](https://cv-eims-mdf-odm.bpm.ibmcloud.com/), choose **Development environment → Rule Execution Server**. The direct console is [Development RES](https://cv-eims-mdf-odm.bpm.ibmcloud.com/odm/dev/res).

Before the first deployment, inspect **Explorer → RuleApps** for the intended RuleApp name. In this session, the user checked and did not find `sampleReviewLearning`. For a new team member, use an unused learning name or identify ownership before updating an existing one.

Runtime identity is the RuleApp/ruleset name and version path. A different Decision Center branch or configuration filename does not isolate deployments using the same runtime names. Incrementing ruleset versions retains earlier versions, but clients calling the latest version can pick up the new deployment. Separate RuleApps still share server capacity. See [IBM version policies](https://www.ibm.com/docs/en/odmoc?topic=applications-version-policies).

To deploy:

1. Return to **Decision Center → sampleReviewRules → learning-threshold-12 → Deployments → Configurations**.
2. Open the configuration and click **Deploy**, or hover over its list entry and use its Deploy action.
3. Select **Server → Development Environment**.
4. Check the proposed RuleApp and ruleset versions. Our first deployment showed `sampleReviewLearning/1.0`, `reviewSample`, **Latest: N/A**, **New: 1.0**.
5. Keep the generated deployment snapshot name. Leave **Include debug information** unchecked for this exercise.
6. Click **Deploy**, then **OK** in the started-status dialog.
7. Open **Reports**, select the new report, and verify successful deployment to Development. Record the actual versions and snapshot. The started-status dialog alone is not a success result.
8. Refresh Development RES and open **RuleApps → sampleReviewLearning/1.0 → reviewSample/1.0**.

The configuration's `v2.0` label is its Decision Center revision. Runtime RuleApp and ruleset versions are separately shown as `1.0`. See [IBM's deployment walkthrough](https://www.ibm.com/docs/en/odmoc?topic=cloud-task-5-testing-in-execution-server).

## 4. Execute a browser REST test

In the RES console used in this session:

1. Open `reviewSample/1.0` beneath `sampleReviewLearning/1.0`.
2. Click **Test ruleset** in the upper-right corner, beside **Upload ruleset**.
3. On the test page, confirm the title contains `/sampleReviewLearning/1.0/reviewSample/1.0` and choose **JSON** for **Execution Request**.

Older console layouts expose **Hosted Transparent Decision Services (HTDS) Options → Retrieve HTDS Description File → REST → JSON → Test**. Use the controls present in your version; the top-level **REST API** tab is not the button we used for this execution test. [IBM REST testing instructions](https://www.ibm.com/docs/en/odm/9.6.0?topic=rulesets-testing-ruleset-rest-execution)

Paste this valid JSON, without Markdown fences or backslashes added by chat formatting:

```json
{
  "__DecisionID__": "M12-AVG11",
  "sample": {
    "id": "M12-AVG11",
    "qcPassed": true,
    "measurements": [10, 12],
    "reviewResult": ""
  }
}
```

Click **Execute Request**. Inspect **Server Response**. The expected business result is `sample.reviewResult` equal to `LOW`: `(10 + 12) / 2 = 11`, below threshold 12. The user confirmed this result.

| Field | Meaning |
| --- | --- |
| `__DecisionID__` | Execution identifier/metadata for tracking the request |
| `sample.id` | Synthetic business sample identifier |
| `sample.qcPassed` | Boolean QC input; use `true`, not the string `"true"` |
| `sample.measurements` | Array of numeric measurements |
| `sample.reviewResult` | Initial result on the IN_OUT sample; rules set the returned decision |
| `measurementCount` | Calculated Java getter; omit from input |

The generated example included `measurementCount`, but sending it caused HTTP 500 in this session. Removing it made the same request succeed. The local `Sample.java` has `getMeasurementCount()` that returns the array length and no setter. Do not add a count setter just to satisfy the generated example. A calculated output property may appear in returned JSON without being valid input. The full server exception was not captured, so the exact deserializer exception is unconfirmed. [IBM JSON serialization documentation](https://www.ibm.com/docs/en/odm/9.6.0?topic=service-json-serialization-ruleset-xoms)

## 5. Locate the execution URL

To reproduce the exact successful browser request:

1. Open browser **Developer Tools → Network**.
2. Execute the test again.
3. Select the POST request containing `reviewSample`.
4. Copy **Request URL** from its request details. Copy the URL only, not session cookies or authorization headers.

IBM documents this versioned cloud execution endpoint, constructed here from our tenant and deployed names:

```text
https://cv-eims-mdf-odm.bpm.ibmcloud.com/odm/dev/DecisionService/rest/v1/sampleReviewLearning/1.0/reviewSample/1.0
```

The browser test's error screenshot showed the relative route `rest/sampleReviewLearning/1.0/reviewSample/1.0`, without `/v1`. Use the Request URL captured from the successful request when reproducing that route. The user confirmed KeyRunner worked after receiving these instructions, but did not report which URL variant was used. Neither variant is independently claimed as captured KeyRunner evidence here.

`dev` chooses Development. The two `1.0` components pin the RuleApp and ruleset versions. `/res` is the administration console; `/res/api/...` is a management API; the browser test-page address itself is not the execution endpoint. Send execution inputs with **POST**. [IBM cloud execution endpoint documentation](https://www.ibm.com/docs/en/odmoc?topic=rulesets-using-rest-api-call-ruleset)

## 6. Send the request from KeyRunner

Create a new HTTP request in KeyRunner and configure:

| Setting | Value |
| --- | --- |
| Method | POST |
| URL | The documented execution URL above, or the copied successful Request URL |
| Authorization | Basic Auth |
| Username | ODM service credential functional ID |
| Password | Corresponding service password |
| Content-Type header | `application/json` |
| Accept header | `application/json` |
| Body type | JSON |

Use the browser JSON above, optionally changing both identifiers to `M12-KEYRUNNER-AVG11`. Keep `measurementCount` out of the body. Click **Send**. Expect HTTP 200, a JSON response, and `sample.reviewResult` equal to `LOW`. Save the request to a learning collection for reuse. The user confirmed this KeyRunner test worked; the actual credential type and full response were not shared or stored.

KeyRunner exposes authorization, headers, body, and response details in its request workspace. Use locally configured sensitive variables/secret storage for credentials; keep passwords, tokens, cookies, and encoded Authorization values out of Git, shared exports, and screenshots. [KeyRunner API workspace](https://docs.keyrunner.app/docs/Desktop/api-workspace) and [JSON body instructions](https://docs.keyrunner.app/docs/RequestBodyTypes.html)

### Authentication differs from the browser

The browser already has an authenticated session. KeyRunner authenticates independently. IBM recommends API-only service credentials (functional ID and password), issued by an ODM cloud administrator. SAML/organizational SSO passwords cannot be used as service credentials. Supported local-account credentials are another documented option; follow the tenant's account policy. [IBM REST/SOAP authentication](https://www.ibm.com/docs/en/odmoc?topic=rules-authentication-rest-soap-invocation)

A 200 response containing HTML for a login page is not a successful decision response. When diagnosing authentication, disable automatic redirects if your client exposes that setting and inspect the original status and response. A redirect can hide an authentication failure. Do not copy browser session cookies as the integration's authentication setup.

## 7. Further tests when resuming

Keep the same deployed version and JSON shape. Change the identifiers and inputs, resetting `reviewResult` to an empty string for each request.

| Case | qcPassed | measurements | Expected reviewResult | Recorded API status |
| --- | --- | --- | --- | --- |
| Average 11 | true | `[10, 12]` | LOW | Browser and KeyRunner user-confirmed |
| Average exactly 12 | true | `[10, 14]` | HIGH | Pending |
| Average above 12 | true | `[12, 14]` | HIGH | Pending |
| Average exactly 10 | true | `[8, 12]` | LOW | Pending |
| Average below 10 | true | `[8, 10]` | LOW | Pending |
| QC failed | false | `[10, 12]` | HOLD | Pending |
| QC priority | false | `[11]` | HOLD | Pending |
| One measurement | true | `[11]` | REPEAT | Pending |
| Empty measurements | true | `[]` | REPEAT | Pending |

These are expected results from the agreed threshold-12 specification, not claims of completed API tests. The next useful check is the exact threshold: `[10, 14]` → `HIGH`. Test-environment deployment and local regression execution are separate activities.

## Troubleshooting and Eclipse grouping

### Changes appear in the editor but do not save

Observed error: `The deployment configuration does not reference any active decision operation`, even after selecting an operation. Source still lacked the operation/target and retained the old RuleApp name.

The Eclipse log reported `Attempted to beginRule ... does not match outer scope rule`, involving both `/my-odm-lib/sampleReviewRules/...` and `/sampleReviewRules/...`. The repository root was imported as a generic project alongside its child projects, exposing the same file through overlapping workspace paths. Closing that parent was insufficient. Removing only the parent project registration, preserving disk contents, resolved saving.

For this specific overlap, select only the redundant top-level `my-odm-lib` project → **Delete**, with **Delete project contents on disk unchecked**. Keep all four child projects. Restart and confirm saved values in Source. Do not delete the repository, its `.git` directory, or child projects.

### Keep all projects together using a working set

1. In **Project Explorer**, open its upper-right **⋮** menu.
2. Choose **Select Working Set… → New… → Resource → Next**.
3. Name the set `my-odm-lib`.
4. Include `001learning`, `sampleReviewRules`, `sampleReviewTests`, and `sampleReviewXOM`.
5. Finish and select the set.
6. Choose **Top Level Elements → Working Sets** from the same view menu.

A working set is like a playlist of existing projects: it groups their display without registering the repository root as another project. Files stay in the same folders and one Git repository still tracks them. [Eclipse Project Explorer documentation](https://help.eclipse.org/latest/topic/org.eclipse.platform.doc.user/reference/ref-27.htm)

### Publishing reports OperationCanceledException

A later failure logged a Synchronize-view UI/background locking problem and a deadlock-prevention interruption. Restarting Eclipse, refreshing once, waiting for background work, then publishing succeeded. This was a separate observed failure; a common underlying cause with the overlapping-project save issue was not established. If it recurs, inspect Error Log and dialog Details before changing configuration or resetting workspace metadata.

### REST request fails or gives an unexpected result

| Symptom | First check |
| --- | --- |
| HTTP 500 with generated `measurementCount` input | Remove the calculated input property; inspect Details if failure persists |
| Other HTTP 500 | Capture response/error details; investigate JSON mapping, XOM, and rule execution without assuming the same cause |
| Login HTML / redirect / authentication failure | API credentials, execution permissions, original status with redirects disabled |
| HTTP 404 | Environment, exact Request URL, RuleApp/ruleset names and installed versions |
| Average 11 returns HIGH | Input, exact deployed version, deployment snapshot and threshold source |
| Deployment says started | Open its report; started does not establish successful completion |

## Handoff and evidence to retain

For a reproducible team reference, record the source branch/snapshot, configuration, target, deployment report, exact runtime versions, actual execution URL, credential-free request, HTTP status, and business response. This guide records session evidence and a reusable request, but no raw response files have been archived with it. Keep future synthetic request/response evidence under `001learning/evidence/milestone-12/` after checking for secrets.

Paused after successful Development deployment and the average-11 browser/KeyRunner checks. Resume with the remaining boundary and validation cases; do not mark the whole milestone complete solely from this deployment and one input.
