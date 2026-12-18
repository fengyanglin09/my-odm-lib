# ODM and Eclipse learning plan

Started: 2026-12-09  
Repository: `my-odm-lib`  
Learning application: **Sample Review**

## Goal and approach

Build a small decision service from scratch while learning Eclipse, Java models, IBM ODM rules, and Git. Follow the broad structure of NERDS_ODM with a Java XOM project, an ODM rule project, and a Java regression-test helper. This is a teaching application with fictional thresholds, not a clinical decision system.

Work through one small milestone at a time. For each milestone, explain the purpose, perform the steps in Eclipse, inspect the result, test the behavior, and commit the change. Keep notes about surprises and errors so that the repository records both the application and the learning process.

## The application we will build

A sample has an identifier, a QC result, measurements, and a review result. The first version evaluates one sample using these rules in order:

### QC fails

`HOLD`

### QC passes, but there are fewer than two measurements

`REPEAT`

### QC passes, there are at least two measurements, and their average is below 10

`LOW`

### QC passes, there are at least two measurements, and their average is at least 10

`HIGH`

QC and measurement-count checks must prevent later classification from overwriting `HOLD` or `REPEAT`. We will define behavior for missing or invalid inputs before expanding the model. Later, a plate will contain multiple samples and the decision service will evaluate the batch.

## Repository structure

```text
my-odm-lib/
├── .gitignore
├── 001learning/              # Eclipse notes project
│   ├── .project
│   ├── learning-plan.md
│   ├── milestone-01-odm-foundations.md
│   ├── milestone-02-java-xom.md
│   ├── milestone-03-bom-vocabulary.md
│   ├── milestone-04-first-rule-local-debug.md
│   ├── milestone-05-graphical-ruleflow.md
│   ├── milestone-06-decision-table.md
│   ├── milestone-07-repeatable-tests.md
│   ├── milestone-08-plate-review.md
│   ├── milestone-09-explore-cloud.md
│   ├── milestone-10-publish-learning-service.md
│   ├── milestone-11-author-test-sync.md
│   ├── milestone-12-deploy-development-api.md
│   ├── odm-cloud-connect-publish-sync.md
│   └── odm-development-deploy-rest-keyrunner.md
├── sampleReviewXOM/           # Java data model and calculation helpers
│   └── src/
├── sampleReviewRules/         # ODM main rule project
│   ├── bom/
│   ├── rules/
│   └── deployment/
└── sampleReviewTests/         # Java adapter and regression tests
    ├── src/
    ├── launch/
    └── runtime/              # Local generated archives; ignored by Git
```

The rule-project folders will be created by ODM tooling as needed. The tests project was added in Milestone 7. Its generated runtime archives must be recreated after cloning.

A Git repository tracks all these projects together. An Eclipse workspace records which projects are open and their locations. Importing a project registers its existing files with Eclipse. It does not copy them or push them to GitHub. Our current Project Explorer groups `001learning`, `sampleReviewRules`, `sampleReviewXOM`, and `sampleReviewTests` in a working set named `my-odm-lib`. This is a visual group, not another project or a new disk folder. The overlapping repository-root project registration was removed after save conflicts; the physical repository remains in place. A leftover root `.project` file on disk does not mean that project is currently imported.

## Starting checkpoint

- [x] Create and clone the `my-odm-lib` GitHub repository.
- [x] Create `sampleReviewXOM` inside the repository using JavaSE-21.
- [x] Add a repository-level `.gitignore` for generated output and workspace metadata.
- [x] Group the three learning projects in a `my-odm-lib` working set. (This replaces the original overlapping repository-root project registration.)
- [x] Practice staging and committing; a local `init project` commit was visible.
- [x] Create the `001learning` folder.
- [ ] Confirm the latest commit and files are visible on GitHub.
- [x] Create the companion `sampleReviewRules` project.

The branch shown during setup was `master`. We can keep that name, or deliberately rename it to `main` and update GitHub's default branch. These names do not change Git's behavior.

## Milestone 1 — Learn the Eclipse layout and finish the scaffold

**Lesson:** [Understand ODM and finish the project setup](milestone-01-odm-foundations.md). Start here for XOM, BOM, vocabulary, mapping, and the Eclipse setup walkthrough.

**Progress note:** Milestone 1 technical setup was verified on 2026-12-09: `sampleReviewRules` exists as a main rule project and references `sampleReviewXOM`. BOM generation remains in Milestone 3. Use the lesson checklist to assess your understanding of the concepts.

Learn how the Java XOM, business object model (BOM), vocabulary, and rules work together. Also learn the difference between a workspace, repository, project, perspective, and view. Practice Project Explorer, Git Repositories, Git Staging, Problems, and Console. Distinguish old NERDS project errors from errors in the learning application.

Create an ODM **Main Rule Project** named `sampleReviewRules` at `my-odm-lib/sampleReviewRules`. Add `sampleReviewXOM` as its required Java execution object model. Save BOM generation until the Java classes exist.

**Completion check:** explain XOM, BOM, and mapping using the Sample example; confirm both learning projects are registered in Eclipse inside the same Git checkout and the rule project references the XOM project. A generated BOM is not required at this milestone.

Suggested commit: `Create Sample Review rule project and link XOM`.

## Milestone 2 — Create the Java execution object model (XOM)

**Lesson:** [Build the Java execution object model](milestone-02-java-xom.md). Follow its Eclipse steps, code examples, experiments, and completion checklist.

Learn how to create a Java package and class, add fields and methods, generate getters and setters, and run a small Java program. Create a `Sample` class with the inputs and outputs needed by the initial decision service. Choose simple types and define initial values explicitly.

**Progress note (2026-12-10):** Milestone 2 implementation verified: Java compilation and the demo passed, along with checks for accessors, averages, empty/null measurements, and the unchanged `NOT_REVIEWED` result before rule execution. Git commit/push is a separate checkpoint.

Keep threshold decisions in ODM. Java can provide data access and a calculation helper such as the average of valid measurements. Decide how missing measurements are represented and validate them before calculating an average.

**Completion check:** construct a sample, inspect its fields, and verify a two-measurement average without ODM. The XOM project has no compilation errors.

Suggested branch: `feature/sample-model`.

## Milestone 3 — Create the business object model (BOM) and vocabulary

**Lesson:** [Generate the BOM and business vocabulary in Eclipse](milestone-03-bom-vocabulary.md). Import Sample, inspect its generated members and phrases, and practice a vocabulary edit.

Generate a BOM entry from the Java XOM. Learn how Java classes and properties become business terms used in rule editors. Inspect and adjust verbalizations so rules read clearly.

The XOM is the executable Java model. The BOM is the typed business-facing model that rule authors use; its vocabulary supplies readable phrases, and mapping connects the model to Java.

**Completion check:** the BOM editor and Vocabulary view expose the sample's QC status, measurements, count, review result, and average calculation without new build errors. Verify these phrases in a running rule in Milestone 4.

## Milestone 4 — Run the first rule locally

**Lesson:** [First rule, local execution, and debugging recap](milestone-04-first-rule-local-debug.md).

**Progress note (2026-12-14):** completed in the hands-on session. The QC-failing sample printed `HOLD`, and you confirmed debugging worked after recreating the rule breakpoint. The recap connects the artifacts and records the troubleshooting.

Create one action rule: if the sample fails QC, set its result to `HOLD`. Introduce the sample ruleset parameter, an initial ruleflow with a rule task, and a decision operation that exposes the intended input/output contract. Configure local execution or debugging using the tools available in this ODM installation.

**Completion check:** a QC-failing sample returns `HOLD`, and the debugger shows the rule executing. Understand why a decision operation, a ruleflow, and an action rule are different artifacts.

Suggested branch: `feature/qc-rule`.

## Milestone 5 — Build the graphical ruleflow

**Lesson:** [Route the sample through validation](milestone-05-graphical-ruleflow.md).

**Progress note (2026-12-14):** core functional checks completed in the hands-on session. You confirmed HOLD for failed QC, REPEAT for zero/one measurement, and printed averages for two/three measurements. The chosen requirement is now at least two measurements: the REPEAT rule uses less than 2 and the calculation transition uses at least 2. Valid samples still finish with NOT_REVIEWED until Milestone 6. Rename the transition label to “At least two measurements”; review and Git commit/push remain separate checkpoints.

Extend the ruleflow to validate measurement count and calculate the average only for valid samples. Print the average to verify this path; add LOW/HIGH classification in Milestone 6. Learn start/end nodes, rule tasks, action tasks, transitions, and conditional paths. Use the graphical editor and inspect task properties.

**Completion check:** QC failure ends with `HOLD`; a QC-passing sample with fewer than two measurements ends with `REPEAT`; QC-passing samples with at least two measurements reach the calculation path that will lead to classification in Milestone 6.

## Milestone 6 — Add a decision table

**Lesson:** [Classify the sample with a decision table](milestone-06-decision-table.md).

**Progress note (2026-12-14):** core implementation completed in Eclipse. You confirmed LOW below 10, HIGH at exactly 10, HIGH with three measurements averaging 12, REPEAT with QC passing and one measurement, and HOLD with QC failing and one measurement. The remaining regression cases and automated checking are covered by Milestone 7. Git commit/push is a separate checkpoint.

Implement the `LOW` and `HIGH` classification as a decision table. Learn condition columns, action columns, operators, gaps, overlaps, and boundary values. Interpret warnings before deciding whether a table needs changing.

**Completion check:** an average below 10 produces `LOW`; an average exactly 10 or above produces `HIGH`. The two classification ranges do not overlap or leave a gap for valid numeric averages.

Suggested branch: `feature/classification-table`.

## Milestone 7 — Make tests repeatable

**Lesson:** [Make the Sample Review tests repeatable](milestone-07-repeatable-tests.md).

**Progress note (2026-12-14):** completed. The real ODM regression suite reports 11 executions, 11 passed, 0 failed, including same-object reuse. A deliberately wrong expectation failed and passed again after restoration. Task breakpoints confirmed HOLD/REPEAT bypass classification and average calculation. Shared launches reproduce the runs. Closing bookkeeping untracks the generated runtime archive while retaining the local copy; commit/push of the notes and index cleanup is a separate step.

Save the working Decision Operation configurations as shared .launch files. Add a small Java test project that references the XOM, invokes the actual exported ODM ruleset, and checks expected results automatically. Use one saved Java launch to run the suite; rebuild and re-export after rule edits. Maven and JUnit are not required for this first runner. Learn breakpoints, execution traces, and the difference between Java build errors, rule validation errors, and failed assertions.

Cover QC failure, zero/one/three measurements, valid low/high samples, and the threshold boundary. Test a sample evaluated twice after its inputs change so an old result cannot accidentally survive. Add missing-input cases once their behavior has been defined.

**Completion check:** eight independent cases and three same-object executions pass automated result assertions; a deliberately wrong expectation fails the run; validation bypass paths are inspected; a fresh export and one shared Java launch reproduce the suite.

## Milestone 8 — Evaluate a plate of samples

**Lesson:** [Evaluate a plate using the sample review subflow](milestone-08-plate-review.md).

**Progress note (2026-12-16):** core implementation completed. Plate model/BOM, the outer loop and reused sample subflow, both operation exports, and OdmPlateReviewer/PlateReviewDemo are working. Model checks, HOLD → LOW debugging, empty-plate execution, and the Java demo passed the recorded checks. The local export fix initializes the internal plate variable with `new learning.samplereview.model.Plate()` instead of null. Broader automated plate regression, a final rerun of the single-sample suite, and the NERDS comparison remain deferred/not yet recorded. Implementation committed as 0baf699 during the review, including generated reports identified for later tracking cleanup. This completion-note update remains uncommitted; shared plate launches remain a follow-up and push status was not checked. See the lesson for exact evidence and limits.

Add a `Plate` model containing samples. Build an outer loop that calls reviewSampleFlow as a subflow, preserving the existing single-sample operation. Verify empty input, continuation after HOLD/REPEAT, iteration state, and operation-specific exports. Compare with the existing NERDS plate/specimen flow when its source is available.

**Agreed completion scope:** the two-sample HOLD → LOW plate and empty plate work, and the exported plate operation returns the expected results through Java. The original broader goal of proving no result or iterator state leaks across repeated/reused plates remains deferred automated coverage.

## Cloud tools and the rule lifecycle

### Build the Java model, vocabulary, and decision-service structure

Rule Designer in Eclipse

### Browse and edit published business rules

Development environment → Decision Center Business Console

### Inspect deployed RuleApps and ruleset versions

Rule Execution Server in the relevant environment

### Try an execution request and inspect its response

A deployed ruleset's REST testing interface in Rule Execution Server

### Run integration checks against a separately deployed version

Test environment → Rule Execution Server

To see existing rule source, open **Decision Center → Library**, select a decision service, open its branch or release/activity, and browse **Decision Artifacts**. The visible services and editing actions depend on permissions. A service in GitHub is not automatically present in Decision Center.

Business users create action rules and decision tables using the vocabulary prepared by developers. For example, an author can change the classification threshold without editing Java. New data concepts may still require developer changes to the XOM and BOM. Think of Decision Center as the recipe workshop and Rule Execution Server as the kitchen using a published recipe.

```text
Author rules → Test rules → Deploy a version
                                  ↓
Application sends sample data → ODM evaluates it → Application receives results
```

Publishing makes source artifacts available in Decision Center. Deploying builds and installs executable rules on an execution server. Calling the execution API sends input data to those deployed rules and receives a decision. An ordinary execution request does not upload new rule definitions.

For Sample Review, inputs include QC status and measurements; outputs include the review result. The decision operation defines the inputs and outputs. After deployment, ODM exposes an execution endpoint, so this exercise does not require a custom web controller.

The authenticated execution call uses HTTP POST. We will obtain the real URL and request/response format from the deployed ruleset's **Hosted Transparent Decision Services (HTDS)** description and REST testing options. The endpoint identifies the environment and ruleset, with explicit RuleApp and ruleset versions for repeatable exercises. Exact UI labels and supported descriptions depend on the server version.

The cloud Test environment is suitable for testing deployed services, subject to account access. It is separate from Decision Center test suites, which compare rule results against expected scenarios during authoring. We will use both: rule tests before deployment and integration tests against the deployed Test endpoint.

References: [IBM decision artifacts](https://www.ibm.com/docs/en/odmoc?topic=rules-decision-artifacts), [Decision Center testing](https://www.ibm.com/docs/en/odmoc?topic=services-testing-simulation-in-decision-center), and [cloud execution API](https://www.ibm.com/docs/en/odmoc?topic=rulesets-using-rest-api-call-ruleset).

## Milestone 9 — Explore the cloud

**Lesson:** [Explore the cloud read-only](milestone-09-explore-cloud.md).

**Progress note (2026-12-16):** completed for the agreed orientation scope. EIMS Nursing/main flow diagrams, Development /NERDS/1.0/consultant/1.2, Java parameters, managed library and REST templates were inspected. The browser returned Unknown assay. for placeholder input. The user chose to proceed to our own service. Actual rule/table authoring and tenant compatibility/publishing checks move to Milestone 10; service credentials and external API checks to Milestone 12; Test comparison to Milestone 13 (renumbered when the authoring lesson became Milestone 11). No source edits or deployment occurred.

Browse existing services read-only. Use Decision Center to inspect business-rule source, and Rule Execution Server to inspect deployed versions. Record the distinction between authoring, publishing, deployment, and execution in learning notes.

Verify the cloud runtime version, the compatible XOM Java target, and the account's viewing, authoring, deployment, and execution permissions. The Java version used to run Eclipse does not by itself establish what bytecode the deployment server accepts. Visible portal tiles do not establish permission to perform every action.

**Agreed completion checks:**

- [x] Inspect accessible source flow diagrams and distinguish them from rule/table bodies.
- [x] Identify a deployed RuleApp/ruleset and both versions.
- [x] Inspect the parameter contract and browser REST interface.
- [x] Record known access and explicitly defer unresolved permissions/compatibility checks.
- [x] Explain where authoring source lives and where executable rules run.

## Milestone 10 — Set up cloud Eclipse and publish the learning service

**Lesson:** [Publish our learning service](milestone-10-publish-learning-service.md). **Reference:** [Connect, publish, and synchronize](odm-cloud-connect-publish-sync.md).

**Progress note (2026-12-16):** completed for the agreed setup and initial-publication scope. Cloud Rule Designer 9.5.0.1-IF020 is configured, the repository was migrated into the cloud workspace, and local checks passed (11 sample executions, four plate-model checks, and the HOLD/LOW plate demo). The 17:18 screenshot confirms sampleReviewRules in Development Decision Center Library. Detailed published-artifact inspection and cloud execution remain pending.

The original authoring/testing/synchronization work has moved to the focused Milestone 11 below. Git commit/push is a separate checkpoint.

## Milestone 11 — Author, test, and synchronize in Decision Center

**Lesson:** [Author, test, and synchronize](milestone-11-author-test-sync.md).

**Progress note (2026-12-17):** complete for the agreed learning scope. Cloud baseline: 9/9 passed. After the threshold-12 edit, old expectations produced exactly 7 passes and 2 failures; the user reported 9/9 with updated expectations. Eclipse was connected to learning-threshold-12 and the local table now contains both threshold-12 conditions. Both synchronization directions are documented in the reference guide.

**Scope adjustment:** the repeated local export, regression-expectation changes, and local sample/plate test rerun were explicitly skipped at the user’s request. No fresh local runtime pass is claimed. Tested-snapshot creation and some detailed inspection evidence remain unconfirmed; these limits are recorded in the lesson. Git commit/push is separate.

## Milestone 12 — Deploy and call the Development API

**Lesson:** [Deploy and call the Development API](milestone-12-deploy-development-api.md). **Reference:** [Deployment, browser REST testing, and KeyRunner](odm-development-deploy-rest-keyrunner.md).

**Progress note (2026-12-18):** paused after successful deployment of `sampleReviewLearning/1.0/reviewSample/1.0` to Development. The user confirmed average 11 → LOW in the browser and that the KeyRunner API request worked. The reference records deployment, both testing workflows, the calculated-field request fix, and Eclipse troubleshooting. Remaining boundary/validation API cases are pending; Milestone 12 is not marked complete.

Create a deployment configuration for the dedicated learning service, including its decision operation, explicit versions, Development target, and required XOM. Deploy it and inspect the resulting RuleApp and ruleset in Rule Execution Server.

Open the ruleset's HTDS description/testing options and inspect the generated input/output contract. Execute a known JSON request in the console, then repeat it with KeyRunner using the execution endpoint and supported service authentication. Curl remains an optional alternative in the lesson. Explain the difference between an execution API and APIs for managing or deploying rules.

Save example payloads, expected responses, and commands with credential placeholders under the learning notes. Use synthetic inputs and keep credentials outside Git. Record the deployed versions so results can be reproduced.

**Completion checks:**

- [x] Identify deployed versions and document the execution URL format; actual KeyRunner URL variant was not captured.
- [x] Average-11 input succeeded through the browser and KeyRunner per user confirmation; curl was not run and raw KeyRunner response was not captured.
- [ ] Verify QC failure, wrong measurement count, and averages below, equal to, and above the selected source version’s threshold against the agreed threshold-12 specification and cloud-test expectations. Fresh local runtime verification was skipped in Milestone 11.
- [ ] Explain which parts of the request are business inputs and which concern authentication or execution metadata.

## Milestone 13 — Validate in Test

Deploy the same validated decision-service version and required XOM to the Test environment through the appropriate deployment configuration. Confirm the destination and installed versions. Run the same synthetic cases against the Test endpoint and compare their decision outputs with Development and the agreed expected results. Compare with local execution only if fresh local archives and tests are produced; Milestone 11 local verification was skipped.

Next, make a controlled threshold change in the learning authoring branch. Demonstrate that saving source changes alone leaves the previously deployed version's behavior unchanged. Test the new rule, deploy an explicitly identified new version to Development and then Test, and call that version to observe the intended change. Use boundary cases that distinguish the old and new thresholds.

**Completion checks:**

- [ ] Confirm the baseline service version is deployed in Test.
- [ ] Match baseline outputs across Development and Test against the agreed expected results; record local verification as skipped unless later performed.
- [ ] Demonstrate that an undeployed source change does not change the deployed baseline's results.
- [ ] Trace the changed result to its source revision, tests, deployment, and executed version.

Use our dedicated learning service for all changes. Existing shared services remain read-only, and Production deployment is outside this course. Actual URLs, authentication details, permissions, and runtime compatibility will be verified during the cloud lessons rather than inferred from the portal screenshot.

## Git practice throughout the course

1. Begin from the chosen base branch (`master` or `main`) and pull its latest changes.
2. Create and check out a feature branch for the next milestone.
3. Make a small change and verify it.
4. Review the diff in Git Staging and stage only the intended files.
5. Commit with a message describing the change.
6. Push the feature branch to `origin`.
7. Open a GitHub pull request, review it, and merge when ready.
8. Check out the base branch in Eclipse and pull the merged result.

Branch operations apply to the entire repository, including all learning projects. Commit saves a local checkpoint. Push uploads existing commits. Commit and Push performs both operations. Push HEAD pushes from the currently checked-out position; pushing an already-uploaded commit does not duplicate it.

Keep Java source, ODM source assets, learning notes, and shared Eclipse project configuration in Git. Ignore generated classes and build output. Do not delete a cloned folder while Eclipse projects still reference files in it.

## Learning notes template

For each milestone, add a short Markdown note under `001learning` containing:

- What I wanted to build.
- New concepts and what they mean in my own words.
- Steps I performed in Eclipse.
- Input and expected/actual output for the checks I ran.
- Errors encountered, their causes, and how I resolved them.
- Commit or pull request containing the work.
- Questions to revisit.

## Reference documentation

- [IBM ODM 9.6 — Design a main rule project](https://www.ibm.com/docs/en/odm/9.6.0?topic=gsbr-task-1-designing-main-rule-project-in-decision-service)
- [IBM ODM 9.6 — Define a Java XOM](https://www.ibm.com/docs/en/odm/9.6.0?topic=project-defining-java-xom)
- [IBM ODM 9.6 — Create an action rule](https://www.ibm.com/docs/en/odm/9.6.0?topic=rules-creating-action-rule)
- [IBM ODM 9.6 — Create a ruleflow](https://www.ibm.com/docs/en/odm/9.6.0?topic=ruleflows-creating-ruleflow)
- [IBM Cloud — Publish to Decision Center](https://www.ibm.com/docs/en/odmoc?topic=designer-task-6-publishing-decision-center)
- [IBM Cloud — Decision artifacts and business-rule authoring](https://www.ibm.com/docs/en/odmoc?topic=rules-decision-artifacts)
- [IBM Cloud — Testing and simulation in Decision Center](https://www.ibm.com/docs/en/odmoc?topic=services-testing-simulation-in-decision-center)
- [IBM Cloud — Deploy from Decision Center](https://www.ibm.com/docs/en/odmoc?topic=applications-deploying-from-decision-center)
- [IBM Cloud — Test in the execution server and deploy to Test](https://www.ibm.com/docs/en/odmoc?topic=cloud-task-5-testing-in-execution-server)
- [IBM ODM 9.6 — Test ruleset REST execution](https://www.ibm.com/docs/en/odm/9.6.0?topic=rulesets-testing-ruleset-rest-execution)
- [IBM Cloud — Call a ruleset through REST](https://www.ibm.com/docs/en/odmoc?topic=rulesets-using-rest-api-call-ruleset)
- [Eclipse — Project Explorer](https://help.eclipse.org/latest/topic/org.eclipse.platform.doc.user/reference/ref-27.htm)
- [Eclipse EGit — Git tasks](https://help.eclipse.org/latest/topic/org.eclipse.egit.doc/help/EGit/User_Guide/Tasks.html)

**Next session:** resume [Milestone 12](milestone-12-deploy-development-api.md) with the exact-threshold REST case `[10, 14]` → HIGH and remaining validation cases. Deployment and the average-11 browser/KeyRunner checks are recorded in the [reference guide](odm-development-deploy-rest-keyrunner.md).
