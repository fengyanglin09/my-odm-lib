# Milestone 9 — Explore the cloud read-only

Status (2026-12-16): completed for the agreed cloud-orientation scope. The user chose to move on to creating our own learning service. Decision Center source browsing, Development deployed versions/parameters, and the REST testing interface were inspected. A browser-test response returned Unknown assay. for placeholder inputs. Test comparison, source-to-deployment mapping, tenant compatibility confirmation, and publishing/deployment permissions are deferred to the dependent lessons. External API service credentials will be requested from the administrator later.

[Learning plan](learning-plan.md) · [Previous: plate review](milestone-08-plate-review.md)

## Goal

Find where business-rule source lives, where deployed rules execute, and which environments and actions your account can access. Work through one checkpoint at a time, recording what the actual portal shows.

Think of Decision Center as the recipe workshop and Rule Execution Server as the kitchen using a particular published edition. Changing a recipe in the workshop does not automatically replace the edition being used in the kitchen.

## Starting point and scope

Milestone 8 demonstrated local plate execution through Eclipse and Java. localReview.jar contains the reviewSample and reviewPlate rulesets. Generating that archive locally did not install it in the cloud. Sample Review is not assumed to exist in Decision Center or on any cloud execution server.

This lesson browses existing services in Development and, where available, Test. Open source/details views and read metadata. Editing, creating branches, publishing, deploying, changing permissions, and executing test requests belong to later lessons. Existing shared services remain unchanged; Production is outside this course.

Use your existing portal and sign-in. Do not put passwords, tokens, session URLs, or business payloads in Git. Notes need artifact names, versions, and observations—not copied production data.

Deferred plate regression tests and optional shared Decision Operation launches do not block this read-only lesson.

## Checkpoint 1 — Identify the portal and environments

1. Open the cloud portal you already use and sign in normally.
2. Locate the Development environment and its Decision Center link, if those labels are present.
3. Note which other environment links are visible, particularly Test and Rule Execution Server.
4. Record the actual labels. If they differ from this walkthrough, inspect the visible options before choosing a destination.

**Pause:** identify the environment and destination before opening a console. A visible tile alone does not prove all operations are permitted.

If a link is missing or access is denied, record that observation and continue with an accessible read-only checkpoint. Do not create an environment or change access settings to make the exercise proceed.

### Observed portal — 2026-12-16

The signed-in landing page is titled **IBM ODM on Cloud**. The screenshot shows:

| Environment heading | Visible console tiles |
| --- | --- |
| Development environment | Decision Center Business Console; Rule Execution Server |
| Test environment | Rule Execution Server |

No Decision Center tile is shown under Test in this screenshot. These are observed navigation options, not proof of console access or authoring/deployment/execution permissions. Next, open **Decision Center Business Console** under **Development environment** and inspect the landing page.

### Observed Decision Center landing page — 2026-12-16

The Development Decision Center Business Console opened successfully on **HOME**, with **LIBRARY** and **WORK** navigation tabs. The Home page shows Get Started, Recent Activities, and Stream. Its empty Followed Rules and Rules Recently Worked On panels describe personal activity; they do not establish whether the Library contains services. Next, click **LIBRARY** and inspect the service list. Access to this landing page does not establish authoring or deployment permissions.

## Checkpoint 2 — Browse one decision service

1. Open the Decision Center Business console from the portal.
2. Open **Library** and select an existing service you are allowed to inspect. Sample Review may not be present yet.
3. Inspect the available regular branches or governed releases/activities. Record which source context you enter; use the existing context without creating one.
4. Record the service name and one contained rule project.

A decision service groups rule projects. Its authoring context can use regular branches or governed releases and activities. These are Decision Center concepts; they are separate from the Git branch named master in our learning repository. [IBM: decision services](https://www.ibm.com/docs/en/odmoc?topic=services-decision)

**Pause:** explain which service and source context you opened. If the Library is empty, record it as an access/content gap rather than assuming the local project was published.

### Observed Library — 2026-12-16

The **LIBRARY → Decision Services** page shows **Total: 1**, with **EIMS Nursing** as the single visible service and an empty Filter field. This records what this account can see in this view, not the total services across all environments or accounts. Sample Review is not listed. At that checkpoint the service had not yet been opened. The next observation records its service page.

### Observed service page and page guide — 2026-12-16

Opening EIMS Nursing displays **Releases** and **Branches** tabs. **Branches** is selected and **main** is visible as a collapsed entry. The right-hand Decision Service panel shows creator/change metadata and an empty description. The branch contents have not been opened, and the Releases tab has not been inspected; no release count or deployment status is inferred.

| Page or area | What it is for |
| --- | --- |
| Cloud portal | Choose an environment and console |
| Decision Center Home | Personal starting page with guidance, recent activity, and followed items |
| Library | Find the decision services visible to this account |
| Work | Find ongoing activities in which the user participates |
| EIMS Nursing service page | Choose an existing branch or governed release of this service |
| Branches / main | Browse a line of rule-source development; main is the branch name shown here |
| Releases | Browse source releases managed through the governance workflow |
| Decision Service panel | Read service-level metadata and description |

Home, Library, and Work have distinct navigation roles. [IBM: Business console navigation](https://www.ibm.com/docs/en/odm/9.6.0?topic=console-becoming-familiar-business) Decision Center supports regular branches and governed releases/activities. A release here is an authoring/governance concept, not proof that rules have been deployed. [IBM: decision services](https://www.ibm.com/docs/en/odmoc?topic=services-decision)

Think of Library as a bookshelf, EIMS Nursing as one rulebook, and a branch as a separate working copy of that book. The main branch in Decision Center is separate from our local Git master branch. Next, click the blue **main** name to inspect its contents; leave the plus and description-edit controls unused during this read-only walkthrough.

## Checkpoint 3 — Read an artifact and connect it to Eclipse

1. Open **Decision Artifacts** in the selected source context.
2. View an action rule or decision table without entering edit mode. Read its conditions and result actions.
3. Record its name and a short explanation in your own words. Use one hypothetical input to explain which condition would match; do not execute a request.
4. If available, view a ruleflow or decision operation and identify its role. Some artifact types can be hidden by the type filter; inspect **All types** if shown.
5. If history/details are visible, inspect an existing entry without restoring or changing it.

Decision Artifacts includes rules, decision tables, ruleflows, variables, and decision operations; some types require enabling their display filter. [IBM: decision artifacts](https://www.ibm.com/docs/en/odmoc?topic=rules-decision-artifacts)

| Cloud artifact | Familiar local example | Purpose |
| --- | --- | --- |
| Action rule | Hold sample when QC fails | Express a business decision |
| Decision table | Classify sample by average | Organize condition/result combinations |
| Ruleflow | reviewPlateFlow | Arrange tasks and routing |
| Decision operation | reviewPlate | Define the executable operation and parameter contract |

**Pause:** describe the rule in plain language and distinguish its business logic from the flow that schedules it. Record only artifact types you actually viewed.

### Observed main branch artifact view — 2026-12-16

The user opened **EIMS Nursing → main → Decision Artifacts**. The left navigation shows an EIMS Nursing root and a collapsed **flows** folder. **All Projects** and **Types (1 / 7)** are displayed above it. The selected root’s central list says **Total: 0** and **There are no items to display**. Because a type filter is active and flows is not expanded, this does not establish that the branch is empty. Opening the filter confirmed that only **Rules and Decision Tables** is selected. **All Types**, Ruleflows, Operations, Variable Sets, Resources, Technical Rules, and Functions are unchecked. On the project side, All Projects and EIMS Nursing are checked.

This page is the source browser for the selected branch: the left tree chooses a location, the center lists matching artifacts, and the right Branch panel shows branch metadata, goals, and linked-project information. It is similar to using Eclipse’s Project Explorer alongside an artifact list. Other visible tabs are Queries, Tests, Simulations, Deployments, Snapshots, and Model; none has been inspected yet.

The filter popover includes an **Apply** button. Next, check **All Types**, click **Apply**, then expand/select **flows** to inspect what becomes visible. These actions change the browsing view, not the rule definitions. No individual rule or table has been opened yet.

### Observed All Types view — 2026-12-16

After selecting **All Types** and opening **flows**, the central list shows **Total: 1**, with the ruleflow **MainFlow**. The left tree now exposes **Operations** with a badge of 2, **Resources**, the variable set **parameters**, and additional folders including Adult Congenital TTE, Adult TTE, Fetal, For Later, Modifier Testing, Pediatric TTE, Required Statements, and Stress. Folder contents and operation names have not yet been inspected. The earlier zero-result view did not mean the branch was empty.

The familiar roles are: MainFlow is a ruleflow artifact, comparable in artifact type to our reviewPlateFlow; parameters is a variable set, comparable to reviewParameters; Operations groups decision-operation definitions. The name MainFlow alone does not establish its tasks, behavior, or which operation uses it. Next, click **MainFlow** in the central list to inspect its diagram without editing.

### Observed MainFlow diagram — 2026-12-16

The user opened **EIMS Nursing / main / flows / MainFlow** in the diagram viewer. The visible portion contains diamonds labeled Is Adult TTE?, Is Clinical Research Adult TTE?, Is Research Research Adult TTE, Is Research Congenital TTE?, Is Adult Congenital TTE?, Is Pediatric TTE?, and Is Fetal?. Yes/No transition labels connect these branches. Blue subflow-task boxes labeled **Adult TTE** and **Adult Congenital TTE** are visible.

For example, the visible Yes route from **Is Adult TTE?** goes to **Adult TTE**, while its No route proceeds to **Is Clinical Research Adult TTE?**. This is an observation of displayed routing and labels, not verification of the underlying condition expressions or clinical policy. Only part of the diagram is visible, so its full entry/exit behavior has not been established.

The connection to Milestone 8 is the subflow task: reviewOneSample called reviewSampleFlow; here MainFlow has named subflow tasks for different routes. Think of the outer flow as a dispatcher directing work to another procedure. The actual rules inside those procedures remain to be inspected. This is a cloud source inspection, not evidence of which version is deployed, and it is not the deferred NERDS plate/specimen-flow comparison.

Next, expand the **Adult TTE** folder in the left tree and inspect the listed artifact names. Keep the diagram in viewing mode; no pencil/edit action is needed.

### Observed Adult TTE folder — 2026-12-16

Expanding **Adult TTE** reveals the ruleflow **All Adult TTE** and subject folders: Cardiac Valves, CRDs, Great Vessels, Left Atrium, Left Ventricular, Other, Prosthetic Cardiac Valves, Right Atrium, Right Ventricular, and Strain. The main diagram still shows a subflow task labeled Adult TTE. A task label and a ruleflow artifact name can differ, as reviewOneSample and reviewSampleFlow did locally; the exact target reference of this cloud task has not been inspected. Folder nesting by itself does not establish execution order or task selection.

The user reported opening **All Adult TTE** and understanding the flow/subflow relationship, and chose to move on. No screenshot of that diagram was supplied, so its internal tasks and routing are not recorded as verified. Next, expand **Right Atrium** under Adult TTE (its visible badge was 1) to identify a rule or decision table for inspection. No business-rule condition or result has been interpreted yet.

### Observed Right Atrium / Size — 2026-12-16

Opening **Adult TTE → Right Atrium → Size** shows another ruleflow, not a standalone action rule or decision table. Its purple boxes have lightning-bolt action-task icons. The R1/R2/R3 prefixes are displayed task labels; they do not establish separate rule artifacts.

The visible routing is:

- Start → branch labeled **Does m2788 contain a value?**
- The route labeled ***Yes** leads to **Is m2788 > normal high?**
- That comparison’s **No** route leads to **R2: Add impression 50832 (normal)**; its ***Yes** route leads to **R3: add impression 50832 (enlarged)**.
- The other route from the first branch leads to **R1: Add impression 50832 (normal)**.
- All three action tasks lead to Stop.

These are diagram labels and visible connections. The actual condition expressions, action bodies, meaning of m2788, threshold value, and meaning of the asterisk have not been inspected. No clinical correctness or execution result is inferred from the labels. The source-browser lesson has demonstrated ruleflows, routing, and action/subflow task types; the original standalone rule/table inspection remains unfulfilled. The next walkthrough step moves to Development Rule Execution Server to inspect deployed identifiers and versions, without editing this shared source.

### Branch tabs and supporting artifacts

The Operations screenshot shows two definitions: **eims-mdf** and **Test Adult TTE**. Resources is expanded and contains **xom-libraries** with a badge of 1. Operation signatures, entry flows, and resource contents have not yet been opened.

| Tab | Purpose |
| --- | --- |
| Decision Artifacts | Browse rules, tables, flows, variables, operations, and supporting resources. |
| Queries | Find project artifacts using criteria; saved queries can also select rules for an operation. Queries can include actions, so distinguish viewing results from applying modifications. |
| Tests | Run scenarios and compare actual results with expected results. Comparable in purpose to our local regression checks, but configured as Decision Center test suites. |
| Simulations | Explore the impact of rule changes across scenarios and summarize results using business metrics/KPIs. |
| Deployments | Manage deployment configurations and inspect deployment reports. A configuration alone does not prove a version is deployed. |
| Snapshots | Inspect saved states of a branch for comparison or recovery. A snapshot alone does not imply deployment. |
| Model | Inspect authoring vocabulary, BOM paths, and configured domains. Relates to our local BOM/vocabulary work. |

A **decision operation** defines the ruleset contents, selected ruleflow, and input/output signature. Compare this with our local reviewSample.dop and reviewPlate.dop. The name Test Adult TTE does not make it a test suite or prove which subflow it starts. Open its definition to establish its contract.

**Resources** holds supporting files. The xom-libraries folder conventionally carries compiled XOM packages, comparable to our resources/xom-libraries/sampleReviewXOM.zip. Its actual file and classes remain unverified. Java source normally comes from the source repository. **parameters** is a variable set; the operation signature determines which variables are exposed as inputs/outputs.

References: [decision operations](https://www.ibm.com/docs/en/odm/9.5.0?topic=artifacts-decision-operations), [queries](https://www.ibm.com/docs/en/odm/9.6.0?topic=queries-creating-running-query), [testing and simulation](https://www.ibm.com/docs/en/odm/9.5.0?topic=rulesets-overview-testing-simulation), [snapshots](https://www.ibm.com/docs/en/odmoc?topic=branches-snapshots), [Model features](https://www.ibm.com/docs/en/odm/9.5.0?topic=rules-key-features), [XOM publishing](https://www.ibm.com/docs/en/odm/9.0.0?topic=services-xom-deployment-decision).

Next, open **eims-mdf** in viewing mode and inspect its signature and ruleflow selection. Then resume Checkpoint 4 in Rule Execution Server.

## Checkpoint 4 — Inspect a deployed ruleset

1. Return to the portal and open the Development Rule Execution Server console, if available.
2. Locate the RuleApps view/list and select an existing RuleApp.
3. Select a specific RuleApp version, then a ruleset and its specific version.
4. Record all four identifiers. If the console displays a full ruleset path, copy it into the observation record.
5. Inspect available parameter names, types/directions, properties, and XOM references. Record only details the console actually exposes.
6. If Test is accessible, inspect a deployed version there as well. The same names do not prove the same versions or content are installed.

Rule Execution Server provides management views of deployed executable artifacts. Viewing a deployment is distinct from reading its original authored rules in Decision Center. [IBM: rule artifact management and deployment](https://www.ibm.com/docs/en/odmoc?topic=server-rule-artifact-management-deployment)

A fully versioned ruleset path has this form:

```text
/<RuleApp name>/<RuleApp version>/<ruleset name>/<ruleset version>
```

The RuleApp and ruleset each have their own version. [IBM: version policies](https://www.ibm.com/docs/en/odmoc?topic=applications-version-policies)

This is an artifact identifier, not a complete HTTP execution URL. Later we will obtain the actual endpoint and request contract from the deployed service's supported description/testing interface.

**Pause:** identify the exact deployed version. If you cannot establish a link between this ruleset and the source inspected earlier, record the relationship as unknown; matching names alone are insufficient evidence.

### Observed Development RES ruleset

The user opened Development Rule Execution Server and selected **NERDS / 1.0 / consultant / 1.2** in Explorer. The fully versioned ruleset identifier is `/NERDS/1.0/consultant/1.2` (not a complete HTTP endpoint).

- RuleApp: **NERDS**, version **1.0**.
- Ruleset: **consultant**, version **1.2**. Other consultant versions are visible in the tree; the latest version and callers' selected versions are not established.
- Info shows **Status enabled**, **Debug disabled**, and **2 ruleset parameters**. The later expanded screenshot shows:
  - `consultantDecision`, kind `JAVA`, XOM type `nerds.ConsultantDecision`; icon indicates input.
  - `consultantResult`, kind `JAVA`, XOM type `nerds.ConsultantResult`; icon indicates output.
  - Direction tooltips were not shown. At this point object fields were uninspected; later request-template observations are recorded below. These parameter types do not establish the Java compiler/runtime version.
- The managed library reference is `reslib://NERDS_library/1.0`. Its contents have not been inspected.
- The engine badge reads **de 1.50.10**, alongside a warning that this ruleset was built with a previous decision-engine version. This does not establish the server's current product/runtime version or supported Java target, and no execution was observed at that point; the later response is recorded below.
- Visible properties include Decision Center build/URL metadata and branch name `dev_consultant_2024-11-06_15-52-55-607`. These do not establish a relationship to the previously viewed EIMS Nursing/main source.

The deployed contract has now been inspected at parameter level. Next: return to the portal and open Test Rule Execution Server to record viewing access and compare any matching RuleApp/ruleset versions. No execution is required; do not assume the Development path exists in Test.

### Observed REST request template

Opening **Test ruleset** for `/NERDS/1.0/consultant/1.2` displayed the Development REST Service testing page (`DecisionService/run.jsp` with the ruleset path in its query string). The page is a browser test interface; its address is not the REST POST execution endpoint.

The selected request format is **XML**. The generated request contains optional `DecisionID` and `consultantDecision`; the latter shows `testName`, `decision`, `relatedFinal`, and `familiarFinal`, each with a `string` placeholder and an Optional comment. These are template placeholders, not actual business data or evidence of valid business values. Schema optionality alone does not establish what the business logic requires. The screenshot shows an empty Server Response area; no execution result was observed.

IBM's documented cloud format gives the expected POST URL `https://cv-eims-mdf-odm.bpm.ibmcloud.com/odm/dev/DecisionService/rest/v1/NERDS/1.0/consultant/1.2`. This URL is derived, not invocation-tested. Appending `/openapi?format=JSON` requests the API description; this description has not yet been inspected. [IBM REST invocation](https://www.ibm.com/docs/en/odmoc?topic=rulesets-using-rest-api-call-ruleset) · [Endpoint descriptions](https://www.ibm.com/docs/en/odmoc?topic=service-endpoint-uris)

For the current endpoint exploration, select **JSON** in Execution Request to view the generated JSON structure. Leave **Execute Request** unused for this read-only lesson. Test-environment comparison remains pending.

### Observed JSON response and external-client setup

The 15:31 screenshot shows a JSON request with `__DecisionID__` and `consultantDecision` containing testName, decision, relatedFinal, and familiarFinal, all set to the generated `string` placeholders. The Server Response now contains `consultantResult.errorMsg` = `Unknown assay.` and echoes the decision ID. This is evidence of a browser-test call and an application-level error response; its HTTP status and the exact outgoing URL are not visible. A valid business test case has not been established. Earlier empty-response observations describe earlier screenshots only. The walkthrough was intended to be read-only, but the user's later screenshot records an execution response; the assistant has made no cloud execution calls.

For KeyRunner, configure POST to the documented Development execution URL above, JSON body, Content-Type and Accept application/json, and service-credential Basic Auth with Development execution permission. Browser SSO access does not by itself provide external-client authentication. IBM documents that SAML portal credentials cannot be used directly for API authentication. Keep credentials in the client's secret/auth fields, outside lesson notes. [IBM authentication](https://www.ibm.com/docs/en/odmoc?topic=rules-authentication-rest-soap-invocation) · [KeyRunner JSON body](https://docs.keyrunner.app/docs/RequestBodyTypes.html)

To inspect the browser's actual execution URL, open Chrome Developer Tools → Network, select the execution POST if captured, then Headers → General → Request URL. If the prior call was not captured, inspect the next intended test with Network open. This distinguishes the outgoing endpoint from run.jsp (the test UI). No KeyRunner request has been configured or sent by the assistant.

## Checkpoint 5 — Record access and compatibility

Keep browsing rights separate from authoring, deployment, and execution rights. Use visible account/role information, environment documentation, or an administrator's confirmation. Do not attempt an edit or deployment merely to test permission.

| Capability | Development | Test | Evidence |
| --- | --- | --- | --- |
| View Decision Center source | Confirmed: source diagrams viewed | Pending/not offered | Page viewed or explicit access message |
| View deployed RuleApps/rulesets | Confirmed: NERDS/1.0/consultant/1.2 viewed | Pending | Page viewed or explicit access message |
| Author/publish source | Unverified | Unverified/not applicable | Role documentation or administrator confirmation |
| Deploy learning service | Unverified | Unverified | Role documentation or administrator confirmation |
| Invoke an execution endpoint | Browser response observed; external client unverified | Unverified | Browser test returned Unknown assay.; service credentials pending |

Also record:

- The ODM product/runtime version, from a visible version page or environment documentation.
- The supported Java target for our XOM, from documentation applicable to that environment or administrator confirmation.
- The evidence source and any unresolved compatibility questions.

Our local projects use JavaSE-21. That does not establish which Java class-file version the cloud accepts. Do not change the local compiler target or upload the XOM in this lesson. If the server details are unavailable, leave them unverified and resolve them before publishing/deployment work.

## Checkpoint 6 — Explain the lifecycle and record findings

| Action | Meaning | Lesson |
| --- | --- | --- |
| Author | Create or change rule source | Milestone 10 |
| Publish/synchronize | Transfer source between Rule Designer and Decision Center | Milestone 10 |
| Deploy | Build/install an executable version in an execution environment | Milestone 11, then Test in 12 |
| Execute | Send business inputs to an installed ruleset and receive outputs | Milestone 11 |

The ODM cloud workflow separates publishing a decision service from deploying its rules for execution. [IBM: executing rulesets in the decision engine](https://www.ibm.com/docs/en/odmoc?topic=rules-executing-rulesets-in-decision-engine)

Fill this record as we go; do not replace pending entries with inferred values:

| Observation | Actual value |
| --- | --- |
| Inspection date | 2026-12-16 — portal landing page |
| Portal/environment labels | IBM ODM on Cloud; Development environment: Decision Center Business Console and Rule Execution Server; Test environment: Rule Execution Server |
| Decision Center service / project | EIMS Nursing visible in Library (Total: 1); contained project pending |
| Branch or release/activity | main opened on Decision Artifacts; All Types selected and flows opened; Releases tab not inspected. |
| Artifact inspected and plain-language explanation | flows/MainFlow routing and Adult TTE/Right Atrium/Size diagram viewed. Size branches lead to three labeled action tasks. Actual expressions/action bodies and standalone rules/tables not inspected. |
| Development RuleApp name / version | NERDS / 1.0 |
| Development ruleset name / version | consultant / 1.2; full path /NERDS/1.0/consultant/1.2 |
| Visible parameter contract | consultantDecision: nerds.ConsultantDecision (JAVA, input icon); consultantResult: nerds.ConsultantResult (JAVA, output icon). XML request template shows testName, decision, relatedFinal, familiarFinal; response fields and OpenAPI schema not inspected. |
| Test deployment/version or access gap | Deferred to Milestone 12; a browser tab title alone did not establish deployed versions or access scope |
| Source-to-deployment relationship and evidence | Unestablished for EIMS Nursing versus NERDS/consultant; demonstrate with our own service in Milestones 10–12 |
| ODM runtime / supported XOM Java target and evidence | Tenant version unverified; confirm in Milestone 10 before publishing. The old ruleset engine badge is not the current server version. |
| Access findings and open questions | Portal, Development Decision Center Home, and Library access succeeded; EIMS Nursing is visible. Source-diagram viewing and Development RES ruleset viewing succeeded; Test access and write permissions remain unverified; a Development browser-test response was later observed, but external-client authentication/permissions remain unverified |

## Completion and agreed follow-up

The user closed this milestone on 2026-12-16 after the cloud orientation, and chose to begin our own learning service. This revised scope supersedes the original full-inspection checklist; deferred items are not represented as completed checks.

- [x] Browse EIMS Nursing/main and explain MainFlow and Size routing diagrams.
- [x] Identify deployed RuleApp NERDS/1.0 and ruleset consultant/1.2.
- [x] Inspect the two Java parameters, managed library reference, and deployment metadata.
- [x] Explore REST request templates and record the browser response Unknown assay. to placeholder input.
- [x] Explain source publication, executable deployment, and API execution as separate actions.
- [x] Record the SSO versus external-client credential distinction; the user will ask the administrator later.

Deferred work:

| Item | When to resolve |
| --- | --- |
| Inspect/edit actual rule and table bodies | Milestone 10, in our own learning service |
| Confirm Rule Designer cloud login, new-service publishing rights, and tenant/XOM compatibility | Milestone 10 before publication/testing |
| Obtain service credentials and verify KeyRunner authentication | Milestone 11 before external API calls |
| Confirm deployment permissions and exact source/version linkage | Milestone 11, using our own RuleApp |
| Inspect Test access and compare installed versions | Milestone 12 before Test deployment/execution |

No cloud source edits or deployments were performed in this milestone. The user did make a browser test call, so the lesson was not wholly read-only. The assistant made no cloud execution calls. Commit/push of these notes remains separate.

## Explain it back

- Why might a service appear in Decision Center but not in Rule Execution Server?
- Why might deployed behavior differ from the source branch currently open?
- Which two version numbers identify a specific ruleset inside a RuleApp?
- Why does seeing a Deploy button not establish authorization to use it?
- Why was our local localReview.jar export not a cloud deployment?

Next: [Milestone 10 — Publish and author our learning service](milestone-10-publish-learning-service.md). Begin with the existing sampleReviewRules project and inspect Rule Designer’s cloud connection wizard.
