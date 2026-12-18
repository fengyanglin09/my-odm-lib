# Milestone 12 — Deploy and call the Development API

Status (2026-12-18): paused after successful Development deployment and user-confirmed average-11 REST execution in the browser and KeyRunner. Broader boundary/validation API checks remain pending; the milestone is not marked complete.

**Working reference:** [Deployment, browser REST testing, and KeyRunner](odm-development-deploy-rest-keyrunner.md). It records the actual console labels, request JSON, authentication setup, troubleshooting, and pause point.

[Learning plan](learning-plan.md) · [Previous milestone](milestone-11-author-test-sync.md) · [Synchronization reference](odm-cloud-connect-publish-sync.md)

## Goal and scope

Deploy the tested threshold-12 learning rules to Development, identify their executable version, and invoke `reviewSample` through its REST execution API. First use the browser's testing interface, then repeat the request with an external API client. KeyRunner was used successfully in this session; curl below is an optional alternative, not an executed check. Work through one checkpoint at a time using the actual tenant screens.

Decision Center holds the editable recipe. Deployment installs a particular recipe version in the runtime kitchen. An API request supplies the ingredients and receives the decision.

Use only our `sampleReviewRules` service and synthetic sample inputs. Existing shared services, including EIMS Nursing, remain read-only. Test-environment deployment belongs to Milestone 13; Production is outside this course. The following checkpoints describe the workflow; the progress record below distinguishes completed work from remaining checks.

## Starting evidence

- Decision Center source: `sampleReviewRules`, branch `learning-threshold-12`.
- Operation: `reviewSample`; ruleflow: `reviewSampleFlow`; parameter: `sample`, IN_OUT.
- Classification after validation: average < 12 → LOW; average ≥ 12 → HIGH.
- Milestone 11: baseline cloud tests passed 9/9; old expectations detected two changes; the user reported 9/9 with threshold-12 expectations. The synchronized local table also contains both 12 conditions.
- At the user's request, the repeated local export, test-expectation edits, and local regression rerun were skipped. Local runtime archives last inspected were dated December 16. They are not evidence for threshold-12 execution.
- `m11-threshold-12-tested` was proposed but its creation has not been confirmed. Capture or identify the tested source revision before deployment. If the branch has changed since its passing run, rerun its cloud test suite.
- December 18 update: configuration `m12-development-reviewSample` was published and deployed to Development as `sampleReviewLearning/1.0/reviewSample/1.0`. The user confirmed average 11 → LOW in the browser and that the KeyRunner request worked. The exact KeyRunner URL variant, credential type, and raw response were not shared; see the reference for the documented URL and how to capture the actual request URL.

## What changes at this milestone?

| Action | Result |
| --- | --- |
| Save a rule in Decision Center | New editable source revision |
| Run the cloud test suite | Evidence for the selected source and test inputs |
| Synchronize with Eclipse | Updated source copy in the developer workspace |
| Deploy to Development | Executable RuleApp/ruleset and required XOM on the selected runtime |
| Call the execution API | Decision for one request using the addressed deployed version |

Deploy from the tested Decision Center branch for this exercise. The existing `localReview.dep` is our local-export configuration; preserve it and use a separate Development configuration. A RuleApp name, a Decision Center service name, and a deployment-configuration name can differ.

## Checkpoint 1 — Inspect the source and deployment controls

1. Open Development **Decision Center → Library → sampleReviewRules → learning-threshold-12**.
2. Confirm the table still contains < 12 → LOW and ≥ 12 → HIGH. Locate the passing threshold-12 report and record its time/source. Confirm or create the tested snapshot if needed; record its actual name.
3. Open **Deployments**. Inspect the existing configurations and available create action. Do not assume a particular plus icon is present in every version.
4. Inspect the available Development target and your ability to create/edit a configuration. If the controls are absent, capture the screen or exact permission message. IBM documents configuration-manager requirements for browser configuration editing; an authorized administrator may need to provide the configuration.

**Evidence:** source branch/revision, passing report, snapshot status, and deployment screen. See [IBM: deploying from Decision Center](https://www.ibm.com/docs/en/odmoc?topic=applications-deploying-from-decision-center).

## Checkpoint 2 — Prepare a Development deployment configuration

Use these settings as a worksheet and verify them against the actual form. The configuration and RuleApp names below were used in the December 18 deployment:

| Setting | Intended value |
| --- | --- |
| Configuration name | `m12-development-reviewSample` |
| Source | `sampleReviewRules / learning-threshold-12` at the tested revision |
| Type | Nonproduction |
| Operation | `reviewSample` for this first API exercise |
| RuleApp name | `sampleReviewLearning` (checked absent before the first deployment) |
| RuleApp/ruleset versions | Explicit values recorded from the wizard and resulting deployment |
| Destination | Development Rule Execution Server only |
| Java XOM | Required model included or correctly referenced by this deployment |

1. Create a separate configuration, or inspect an existing dedicated learning configuration before reusing it.
2. Include `reviewSample` and inspect its ruleset name. `reviewPlate` can be a later extension; it is not required for the first API lesson.
3. Select the Development target offered by the tenant. The Testing and Simulation Runtime used for cloud tests is not evidence of an application deployment to Development.
4. Review the Java XOM handling. Cloud tests prove the test runtime could execute this model, but do not prove the Development target already has the required XOM. Do not carry over **Deploy the XOM = No** from the local Java-runner exercise without checking the runtime configuration.
5. Inspect version policy and existing target versions. If the proposed learning RuleApp is new, 1.0/1.0 is a reasonable starting proposal; if it exists, choose and record the appropriate new version deliberately. The actual deployment report is authoritative.
6. Save, then inspect the deployment summary for source, operations, destination, versions, and XOM before executing it.

IBM describes deployment configurations and XOM handling in [deploying from Decision Center](https://www.ibm.com/docs/en/odmoc?topic=applications-deploying-from-decision-center). The reference guide records the actual Eclipse configuration and publication flow used in our tenant.

## Checkpoint 3 — Deploy and identify the executable version

1. Run the reviewed configuration against Development. Wait for its deployment report and inspect errors or warnings; saving a configuration alone does not deploy it.
2. Record the deployment report/time and any deployment snapshot created. Record the actual RuleApp and ruleset names/versions.
3. From the cloud portal, launch **Development → Rule Execution Server**. Use its Explorer to locate that exact RuleApp/ruleset version.
4. Inspect the deployed operation, parameter contract, and XOM information available there. Resolve any missing-model or build errors before testing requests.

**Evidence:** successful deployment report and the matching deployed ruleset. IBM's [deployment tutorial](https://www.ibm.com/docs/en/odmoc?topic=designer-task-5-deploying-your-decision-service) covers finding a deployed ruleset and its HTDS testing options.

## Checkpoint 4 — Inspect the API contract and execute in the browser

1. Open the deployed `reviewSample` ruleset. In our current console, click **Test ruleset** at the upper right. Older layouts use **Hosted Transparent Decision Services (HTDS) → Retrieve HTDS Description File**.
2. Select REST and explicit RuleApp/ruleset versions where offered. Avoid a “latest” shortcut for the recorded lesson endpoint, because it can resolve to a later deployment.
3. Inspect the generated request and response schema. Copy its request example; verify the wrapper, field names, booleans, and array representation before editing it. Do not assume the Excel scenario layout is the JSON format.
4. Populate the request with synthetic ID `M12-AVG11`, QC passed = true, measurements [10, 12], and initial review result `""`, as in the working reference payload. Follow the schema for required/optional fields.
5. Execute and inspect the returned sample's review result. Expected: **LOW**, because the average is 11. Record the HTTP result, decision, and exact executed version.
6. Repeat with measurements [10, 14]. Expected: **HIGH**, because the average is exactly 12.

The average-11 case distinguishes the new threshold from the old one. A valid HTTP response alone is insufficient; inspect the decision field too.

Save the verified schema-compatible request as `001learning/evidence/milestone-12/request-average-11.json`. Capture a synthetic response alongside it after inspecting it for authentication/session information. The reference guide now includes the working request JSON. Omit `measurementCount`: sending this calculated property caused HTTP 500, and removing it made the request succeed. Raw response files have not yet been archived.

## Checkpoint 5 — Repeat with KeyRunner; optional curl alternative

The user confirmed successful execution through KeyRunner on December 18. Follow the [KeyRunner reference steps](odm-development-deploy-rest-keyrunner.md#6-send-the-request-from-keyrunner) to repeat that workflow. The curl instructions below remain an optional alternative and were not run in this session.

Obtain the actual execution URL from the deployed ruleset's REST description. Its documented shape is:

```text
https://<tenant>/odm/dev/DecisionService/rest/v1/<RuleApp>/<RuleAppVersion>/<Ruleset>/<RulesetVersion>
```

Use the generated URL as authoritative. `/res/api/...` is a management API and Decision Center's API manages authoring/deployment; neither should be substituted for the execution URL. See [calling a ruleset through REST](https://www.ibm.com/docs/en/odmoc?topic=rulesets-using-rest-api-call-ruleset) and [endpoint URIs](https://www.ibm.com/docs/en/odmoc?topic=service-endpoint-uris).

Inspect the tenant's supported service credentials before running the command. Browser SSO does not automatically authenticate curl. IBM documents Basic authentication and API-only service credentials for ODM on Cloud; confirm that this applies to our account. Obtain credentials through the tenant's approved flow, not by copying browser cookies. See [REST/SOAP authentication](https://www.ibm.com/docs/en/odmoc?topic=rules-authentication-rest-soap-invocation).

If Basic authentication is confirmed, use the following template from the repository root. Replace the placeholders locally. Supplying only the username makes curl prompt for the password, keeping it out of shell history and the saved command:

```bash
ODM_EXECUTION_URL='REPLACE_WITH_VERIFIED_DEVELOPMENT_EXECUTION_URL'
ODM_SERVICE_USER='REPLACE_WITH_SERVICE_USERNAME'

curl --silent --show-error --fail-with-body \
  --user "$ODM_SERVICE_USER" \
  --header 'Content-Type: application/json' \
  --header 'Accept: application/json' \
  --data-binary @001learning/evidence/milestone-12/request-average-11.json \
  --output /tmp/odm-m12-average-11-response.json \
  --write-out '\nHTTP %{http_code}\n' \
  "$ODM_EXECUTION_URL"
```

Check `curl --version` if `--fail-with-body` is unsupported; use `--fail` on an older client. Inspect `/tmp/odm-m12-average-11-response.json` and compare the decision field with the browser result. Runtime-generated identifiers or timestamps can differ; the business decision for the same input/version should agree. Keep passwords, tokens, and authentication headers out of Git and screenshots.

## Checkpoint 6 — Check boundaries and validation

Reuse the same JSON structure and the same explicit deployed version for these cases:

| Case | QC passed | Measurements | Expected result |
| --- | --- | --- | --- |
| QC failure | false | [10, 12] | HOLD |
| QC priority with one measurement | false | [11] | HOLD |
| No measurements | true | [] | REPEAT |
| One measurement | true | [11] | REPEAT |
| Below old threshold | true | [8, 10] | LOW |
| Old boundary | true | [8, 12] | LOW |
| Between thresholds | true | [10, 12] | LOW |
| New boundary | true | [10, 14] | HIGH |
| Above new threshold | true | [12, 14] | HIGH |

These expected decisions come from the agreed threshold-12 specification and Milestone 11 cloud cases. They are not claimed to be freshly verified local-runtime results. Explain a mismatch before editing rules, expectations, or versions.

## Troubleshooting

| Symptom | Inspect first |
| --- | --- |
| Create/deploy action missing | Role, configuration availability, branch, and target permissions |
| Build or missing-class error | Deployment report, operation dependencies, and Java XOM packaging/compatibility |
| 401 / 403 from curl | Supported service authentication and execution access; preserve the error without recording secrets |
| 404 | Generated execution URL, environment, names, and installed versions |
| 400 / input parsing error | Actual generated JSON schema and required fields |
| Average 11 returns HIGH | Addressed deployment version and source revision; the old threshold would explain this outcome |
| Cloud test passes but API differs | Compare test source against deployed source/version, inputs, and XOM |

## Completion checks and evidence

- [ ] Tested source revision/snapshot and report identified.
- [x] Dedicated Development configuration reviewed and deployed successfully; user confirmed the deployment report.
- [x] Exact RuleApp/ruleset versions recorded; documented endpoint and instructions to capture the actual URL are in the reference. Exact KeyRunner URL variant was not captured.
- [x] Generated JSON inspected and corrected; user confirmed average-11 success in browser and KeyRunner. Curl not run; raw KeyRunner response not captured.
- [ ] Boundary and validation cases match the table above.
- [ ] Synthetic payloads/results and credential-free commands saved under `001learning/evidence/milestone-12/`.
- [ ] Authoring, synchronization, deployment, execution, and Git operations explained separately.

| Record | Actual value |
| --- | --- |
| Lesson prepared | 2026-12-17 |
| Source branch | learning-threshold-12 |
| Source revision / snapshot / cloud report | Deployment snapshot `m12-development-reviewSample_2026-12-18_15-01-03-761`; earlier M11 tested snapshot/report linkage remains unconfirmed |
| Deployment configuration / report | `m12-development-reviewSample`; `Report 2026-12-18_15-01-55-162`, successful per user |
| Development RuleApp / version | `sampleReviewLearning/1.0` |
| Ruleset / version / XOM | `reviewSample/1.0`; Java `learning.samplereview.model.Sample`, one managed URI shown in RES |
| Execution URL / request schema | Documented versioned URL and working JSON in reference; exact KeyRunner URL variant unrecorded |
| Browser / KeyRunner / curl | Average 11 → LOW in browser; KeyRunner worked per user; curl not run |
| Boundary/validation results | Average-11 case confirmed; remaining API cases pending |
| Local threshold-12 regression | Skipped by agreement in Milestone 11 |
| Evidence / Git review | Pending |

**Pause point (2026-12-18):** deployment and average-11 browser/KeyRunner checks succeeded. Use the [reference guide](odm-development-deploy-rest-keyrunner.md) for repeatable steps. Resume with average exactly 12 (`[10, 14]` → HIGH), then the remaining validation cases. Test-environment deployment is a later milestone; local threshold-12 regression remains skipped unless separately performed.
