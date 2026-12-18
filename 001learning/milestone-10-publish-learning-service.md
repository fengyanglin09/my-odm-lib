# Milestone 10 — Set up cloud Eclipse and publish our learning service

Status (2026-12-16): completed for the agreed cloud setup and initial-publication scope. The 17:18 screenshot confirms sampleReviewRules in Development Decision Center Library. Cloud Eclipse 9.5.0.1-IF020 and the migrated projects passed the recorded local checks: 11 sample executions, four plate-model checks, and the HOLD/LOW plate demo. No runtime deployment was performed.

**Scope update:** the user chose initial publication as this milestone boundary. Detailed artifact inspection, browser authoring, cloud testing, and synchronization back to Eclipse are now [Milestone 11](milestone-11-author-test-sync.md). The original planning/checkpoint notes below are retained as history; their pending installation/publication statements describe the earlier session, not the current state. See the [connection and synchronization guide](odm-cloud-connect-publish-sync.md) for the working procedure.

[Learning plan](learning-plan.md) · [Previous: cloud exploration](milestone-09-explore-cloud.md)

## Goal

Publish our existing Sample Review decision service into Development Decision Center as a separate service, then learn browser authoring, testing, history, and synchronization. Work through one checkpoint at a time using the actual UI.

## Starting point verified locally

- `sampleReviewRules/.ruleproject` declares `isADecisionService="true"`, uses the decision engine, and has its own UUID.
- Its project configuration references `sampleReviewXOM` and its own BOM; no references to EIMS Nursing or NERDS were found there.
- The operations are reviewSample and reviewPlate. The existing localReview deployment configuration has both and no target-server entries.
- The compiled XOM package exists at resources/xom-libraries/sampleReviewXOM.zip. Existence does not establish server compatibility or freshness.
- The existing project was created for learning; we do not need to copy their service or create another model from scratch.
- Project name currently remains sampleReviewRules. Earlier Library screenshots showed EIMS Nursing only, but visibility is not a global uniqueness check. Review the name and identity before first publication; if a distinct name is needed, use Eclipse's supported refactoring and review affected references.

Keep our service independent of shared source projects. Later runtime deployment will use a unique learning RuleApp name. Service names, RuleApp names, ODM branches, and Git branches are separate concepts.

## Checkpoint 1 — Inspect the cloud connection

In Eclipse, open **File → Configure IBM ODM on Cloud or CP4BAaaS connection**. First inspect the wizard and its existing settings. This setup wizard configures cloud connections; it is separate from the project publication wizard.

Use the tenant's actual portal URL when configuring the connection; the known tenant host is cv-eims-mdf-odm.bpm.ibmcloud.com. Do not substitute a ruleset execution URL or the RES UI URL. Follow the supported interactive login shown by the cloud integration. The user uses company SSO; do not assume entering an SSO password into a generic Basic Auth form works.

If this menu is absent, inspect the installed Rule Designer features and the cloud portal's Rule Designer download information. Determine whether the cloud integration is installed before changing software. Do not uninstall or upgrade the working local setup just to guess at a fix.

[IBM cloud Rule Designer connection setup](https://www.ibm.com/docs/en/odmoc?topic=services-installing-rule-designer)

**Observed on 2026-12-16:** the File menu screenshot has no cloud connection command. Local installation inspection found IBM ODM for Developers branding, version 9.6.0.0-IF007, and no cloud-named registered bundles or cloud feature. This is an installation prerequisite, not evidence of a project problem. The screenshot also shows the Debug perspective, but switching perspective does not install the missing cloud integration.

**Portal download information observed at 15:52 on 2026-12-16:**

- Eclipse Modeling Tools 4.34.
- Cloud Rule Designer update site: https://raw.githubusercontent.com/DecisionsDev/ruledesigner/2025.07-ooc-9.5.0.x/p2
- The page requires Java and links to IBM's JDK download, but does not show a Java version in this screenshot.
- This identifies the package offered by the tenant; it does not independently establish the running server build.

**Immediate next action:** download Eclipse Modeling Tools 2024-12 (4.34), macOS AArch64, from the portal link or [Eclipse's matching package page](https://www.eclipse.org/downloads/packages/release/2024-12/r/eclipse-modeling-tools). Recommend a separate application installation and a fresh cloud-learning workspace because the existing setup uses ODM for Developers 9.6 and the offered cloud package is 9.5. Do not replace /Applications/Eclipse.app or open the existing workspace with the older installation. Inspect project compatibility on a separate copy before publication. No download, software installation, or publication has been verified yet.

## Checkpoint 2 — Confirm publication prerequisites

Confirm the tenant release and appropriate cloud Rule Designer installation, publishing rights, and unique project identity. Review the project list to be synchronized so that only our learning projects are included.

Our XOM targets Java 21. The tenant download page offers the 2025.07 cloud 9.5.0 package and Eclipse 4.34, so the previously considered 2026.07/Eclipse 4.38 combination is not the setup shown by this tenant. Confirm Java requirements and source compatibility with the offered package before publishing or running remote tests. The de 1.50.10 badge on an old NERDS ruleset does not establish the current server release. [IBM Java/Eclipse requirements](https://www.ibm.com/support/pages/java-and-eclipse-upgrades-ibm-operational-decision-manager-cloud) · [Engine compatibility](https://www.ibm.com/support/pages/upgrade-decision-engine-cloud-offerings)

Service credentials for KeyRunner are a separate follow-up. IBM distinguishes API service credentials from Rule Designer/portal login; do not paste functional API credentials into the interactive Rule Designer login. [IBM authentication overview](https://www.ibm.com/docs/en/odmoc?topic=authentication-overview-client-application)

## Checkpoint 3 — Publish our own service

After the connection and prerequisites are established, right-click the learning main rule project → **Decision Center → Connect**. Review the destination, service identity, dependencies, and synchronization choices. **Finish publishes the source**, so review those details before using it. If a conflict or unexpected existing service appears, inspect the cause rather than selecting an overwrite or deleting an existing service.

After publication, open Development Decision Center → Library and verify our own service → Branches → main → Decision Artifacts. Select All Types if needed. Verify the expected rules, table, flows, operations, and XOM resources. Record the actual cloud name and branch.

[IBM publication walkthrough](https://www.ibm.com/docs/en/odmoc?topic=designer-task-6-publishing-decision-center)

## Checkpoint 4 — Author and test a controlled change

Use a learning branch within our service, with a name such as learning-authoring. Inspect the QC action rule and classification decision table. Save a baseline snapshot, then choose a small, deliberate rule change and state its expected behavior before editing. Record history for the change.

Create a Decision Center test suite for the appropriate operation using generated scenario files. Start with baseline HOLD, REPEAT, LOW, and HIGH cases including the threshold boundary; when changing the threshold, include cases that distinguish old and new results. Verify remote testing/XOM setup before running the suite. Record actual results rather than assuming local tests establish cloud results.

## Checkpoint 5 — Synchronize and review

Synchronize the selected learning branch back to Rule Designer. Review the changes before accepting them, validate the project, and inspect the Git diff. Rule Designer synchronization does not make a Git commit or push. Leave deployment/API execution for Milestone 11.

## Progress record

| Item | Status |
| --- | --- |
| Local decision service | sampleReviewRules, inspected |
| Dependencies in project configuration | Own XOM and BOM; no shared-project references found |
| Cloud integration/login | Local ODM for Developers 9.6.0.0-IF007 identified; cloud package absent; tenant offers cloud 9.5.0 (2025.07), Eclipse 4.34 |
| Tenant release and Java/XOM compatibility | Download package identified; running server build and project compatibility still unverified |
| Publish permission and final service identity | Pending |
| Cloud service / authoring branch | Not created/published |
| Browser edit / test suite / synchronization | Pending |
| External API credentials | User will request from administrator later; Milestone 11 |

## Completion checks

- [ ] Our separate service is visible in Decision Center with the expected contents.
- [ ] A controlled rule change and its history are inspected in our authoring branch.
- [ ] A test suite verifies expected results, including the relevant boundary.
- [ ] Changes are synchronized back to Eclipse and the Git diff is reviewed.

Next: Milestone 11 covers authoring, testing, and synchronization. Milestone 12 deploys our own RuleApp to Development and calls it through the console and an external client.
