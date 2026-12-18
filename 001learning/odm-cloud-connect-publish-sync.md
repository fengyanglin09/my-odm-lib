# Connect Eclipse to ODM Cloud, publish, and synchronize

Updated: 2026-12-17. Onboarding and working reference for our `sampleReviewRules` learning service.

Start with sections 1–3 for first-time setup. For an existing project, use [section 4: synchronization in both directions](#4-synchronize-changes-in-both-directions). Section 5 covers generated archives and Git. The hands-on exercise is [Milestone 11](milestone-11-author-test-sync.md).

## Verified starting point

- Eclipse Modeling Tools 4.34 (2024-12), macOS Apple Silicon.
- IBM ODM on Cloud Rule Designer 9.5.0.1-IF020, offered by our tenant for 2025.07.
- Eclipse uses its bundled Java 21. Use the package offered by your tenant when repeating this setup; do not substitute the newest Eclipse automatically.
- Workspace: `$HOME/eclipse-workspace-odm-cloud`.
- Repository: `$HOME/eclipse-workspace-odm-cloud/my-odm-lib`.
- Projects: `sampleReviewXOM` (Java model), `sampleReviewRules` (decision service), and `sampleReviewTests` (local runners).
- Local verification passed: 8 Java files compiled against ODM 9.5; 11 sample executions passed; 4 plate-model checks passed; the plate demo returned HOLD and LOW as expected.
- At 17:18 on 2026-12-16, the browser Library showed `sampleReviewRules` in Development Decision Center. This was the initial publication checkpoint. December 17 authoring/testing and synchronization evidence is recorded at the end of section 4.

The installation and Zscaler truststore procedure is in the companion `odm-cloud-rule-designer-macos-onboarding.md`, saved separately in `Documents/ChatGPT/NERDS_ODM`.

## Three different destinations

| Action | Destination | Purpose |
| --- | --- | --- |
| Publish / Update in ODM Synchronize | Decision Center / Eclipse | Share editable decision-service artifacts |
| Deploy a RuleApp | Rule Execution Server | Install executable rules and required XOM |
| Git commit / push | Local Git history / Git remote | Version and share source files |

Publishing to Decision Center is like putting the editable recipe in the shared cookbook. Runtime deployment equips the kitchen to execute it. A Git push is a separate source-control operation.

## Who supplies what?

Developers establish the executable model (XOM), the business object model (BOM) and readable vocabulary, decision operations and ruleflow, and application integration. Authorized business authors can create and change rules using that vocabulary in Decision Center, then test and version their changes.

For example, changing our threshold from 10 to 12 requires no new Java model. Adding a business concept that the vocabulary does not yet expose usually requires developer work. The BOM maps business-facing concepts to the XOM; uploading Java classes alone does not provide a complete authoring experience. See [IBM's BOM/XOM overview](https://www.ibm.com/docs/en/odmoc?topic=models-overview-bom-execution-object-model-xom).

A cloud author needs access to the intended service/branch and the relevant test facilities. A developer also needs compatible Rule Designer tooling and the local projects. Team roles determine who may author, publish, test, or deploy; this guide's learning setup does not grant permissions.

## 1. Configure the portal connection

1. Launch the cloud Eclipse application and select the cloud workspace.
2. Open **File → Configure IBM ODM on Cloud or CP4BAaaS connection**.
3. Enter the portal root URL:

   ```text
   https://cv-eims-mdf-odm.bpm.ibmcloud.com/
   ```

4. Click **Connect** and complete the company sign-in flow.
5. Confirm the wizard displays your authenticated user name, then click **Finish** to save the connections.

This wizard establishes the tenant connections. Project publication uses a separate wizard below. IBM describes the portal configuration in [Installing Rule Designer](https://www.ibm.com/docs/nl/odmoc?topic=services-installing-rule-designer).

If authentication fails, inspect **Show Error Log**. Our earlier failure was a Java certificate trust problem resolved by importing the company-provided Zscaler CA into the truststore used by this Eclipse JVM. Follow the companion guide for a confirmed PKIX error. Do not disable TLS validation or save authentication tokens in notes.

## 2. Prepare the local project

1. In Eclipse, use **Project Explorer** to locate `sampleReviewRules`. The **Git Repositories** view shows a different context menu and will not provide the same ODM project actions.
2. For a fresh checkout, import the repository with **File → Import → General → Existing Projects into Workspace**, enable **Search for nested projects**, and select the three implementation projects. Leave **Copy projects into workspace** unchecked when importing the repository in place.
3. Build the projects and inspect **Problems**. Resolve build errors and run the local tests before publication.
4. Check that the Java XOM resource needed for cloud use is available. Generated archives are intentionally excluded from Git; see the reconstruction notes below.
5. Open Development Decision Center → **Library**. For a first publication, check for an existing service with the intended name. If one exists, identify it before proceeding; preserve the existing identity when reconnecting to your service. Do not delete a shared service to make room for a learning project.

Our published service is `sampleReviewRules`. `localReview` is its RuleApp configuration name, not its Decision Center service name.

## 3. Publish the service for the first time

1. Right-click **sampleReviewRules → Decision Center → Connect**.
2. Verify the Development Decision Center URL:

   ```text
   https://cv-eims-mdf-odm.bpm.ibmcloud.com/odm/dev/decisioncenter
   ```

3. In our session, authentication was already populated. **Data source** was blank and **Synchronization Filter** was unchecked; both were left unchanged.
4. Click **Connect**. Confirm the message **Connection with Decision Center established**.
5. Click **Finish** to publish. If extra settings appear, inspect the service, branch, and dependencies first.
6. Dismiss **Synchronize Complete** with **OK**. Accept **Team Synchronizing** if prompted.
7. Refresh the browser Library. Open **sampleReviewRules → Branches → main → Decision Artifacts**. Adjust the project/type filters to show all artifacts, then inspect the rules, decision table, ruleflows, operations, and resources.

Our Library changed from one visible service to two after publication. That confirms service creation; local tests alone do not confirm remote execution. See [IBM's publication walkthrough](https://www.ibm.com/docs/en/odmoc?topic=designer-task-6-publishing-decision-center).

## 4. Synchronize changes in both directions

This walkthrough uses the screens observed in our December 17 session. Menu labels can vary across ODM versions. The example uses Development Decision Center, service `sampleReviewRules`, and branch `learning-threshold-12`.

### Choose the direction

Both transfers are initiated in **Eclipse's ODM Synchronize view**:

| Where the edit was made | What you want | Command on the artifact |
| --- | --- | --- |
| Eclipse / Rule Designer | Send local edits to the selected cloud branch | **Publish** |
| Decision Center browser | Bring cloud edits into the local project | **Update** |
| Both places | Preserve and reconcile both authors' work | Review the conflict before choosing a version |

Think of **Publish** as sending your recipe to the shared cookbook, and **Update** as bringing its revised recipe back to your desk. Synchronization is an explicit action, not continuous background sharing. See [IBM's synchronization commands](https://www.ibm.com/docs/en/odmoc?topic=designer-synchronization-commands-in-rule).

### A. Select the correct service and branch

Before either direction, save local editors and inspect outstanding local edits. Agree which branch and rule revision the team intends to exchange. Our learning branch is `learning-threshold-12`; `main` holds the original baseline.

1. Open **Window → Show View → Other → Team → Synchronize**.
2. If needed, open the drop-down beside the Synchronize toolbar button and choose **Synchronize…**.
3. Select **Rule Designer – Decision Center Synchronization**, then **Next**. Do not select Git or Synchronize with Patch.
4. Select `sampleReviewRules` in the roots list and click **Finish**.
5. Read the Synchronize heading. For this exercise it must show `sampleReviewRules - learning-threshold-12`.

In our installed version, the roots-selection dialog listed the project and did **not** offer a branch selector. Choosing that project again did not switch its existing connection from `main`.

**To switch an existing connection to another Decision Center branch:**

1. Preserve outstanding work first; switching the cloud connection is not a backup of local edits.
2. In **Project Explorer**, right-click `sampleReviewRules` → **Decision Center → Disconnect**. Retain the connection entries: leave any option to delete them unchecked.
3. Right-click the same project → **Decision Center → Connect**. Use the Development URL from section 3, authenticate, and click **Connect**.
4. Continue to **Synchronization Settings**. Confirm project `sampleReviewRules` and select `learning-threshold-12` under **Select a branch or release**.
5. Our learning service uses regular branches, so **Use Decision Governance Framework** remains unchecked. Preserve the project's existing security settings; this example is not a recommendation to disable security for other services.
6. Click **Finish**, reopen/refresh the ODM Synchronize participant, and verify its heading.

IBM documents [disconnecting and reconnecting to branches](https://www.ibm.com/docs/en/odm/9.0.0?topic=designer-publishing-decision-services-decision-center). Preserve `.syncEntries`: it stores the comparison reference used to recognize changes. Deleting it can create apparent conflicts. Do not copy another person's connection state or edit artifact UUIDs to force a match. See [synchronization architecture](https://www.ibm.com/docs/en/odm/9.6.0?topic=rules-synchronization-architecture).

The Decision Center branch and the Git branch are independent. Seeing `learning-threshold-12` in Synchronize does not switch Git from `master`, and it does not merge the cloud branch into `main`.

### B. Eclipse → Decision Center: Publish

Use this path for a developer-authored rule change or a reviewed model/vocabulary update. First-time service publication is covered in section 3; these steps apply to an existing connection.

1. Confirm the destination with section 4A. Refresh synchronization before editing so you can account for teammates' incoming work.
2. Edit the intended artifact in its normal Rule Designer editor and save it. For a table, review the conditions and actions together. For XOM changes, rebuild the Java model and refresh the packaged resource as described in section 5; synchronizing a rule alone does not rebuild Java code.
3. Build and inspect **Problems**. Run relevant local checks using fresh exports where required.
4. Open Synchronize and refresh. Expand the project/package, then double-click each intended outgoing artifact to inspect its comparison. Include required dependent changes, such as a vocabulary change and rules that use it.
5. Right-click the reviewed artifact(s) in the **Synchronize tree → Publish**. Read any confirmation, including the target and selected scope.
6. In the browser, refresh **Library → sampleReviewRules → learning-threshold-12 → Decision Artifacts**. Open the artifact and verify the expected content and revision/history.
7. Run the appropriate cloud test suite and record its report. Refresh Eclipse synchronization and check that the transferred differences are resolved.

**Example:** if a developer changes an approved threshold in Eclipse, publication makes that table revision available to authors on the selected cloud branch. The browser check and cloud test establish that the intended revision arrived and behaves correctly.

### C. Decision Center → Eclipse: Update

This is the path used for our threshold-12 exercise.

1. In the browser, confirm `learning-threshold-12`, edit the table, and save the new version with a meaningful comment. Test it on that branch. For a reproducible handoff, record the revision, test report, and snapshot name; coordinate further edits while the developer retrieves it.
2. In Eclipse, confirm the same branch with section 4A and refresh Synchronize to discover remote edits.
3. Expand **rules/classification → Classify sample by average.dta** and double-click it. In our comparison, **Local File** is left and **Remote File** is right. Read the labels rather than assuming every comparison uses that layout.
4. Review the intended behavior using the table below. Preserve any local edits that must survive before accepting the cloud version.
5. Right-click that artifact in the **Synchronize tree → Update**. This applies the incoming version to the local project. Use this named action rather than guessing the direction of the comparison toolbar's copy arrows.
6. Open the file through **Project Explorer → sampleReviewRules → rules → classification** in the normal decision-table editor. Verify both populated rows.
7. Refresh Synchronize. Confirm that this incoming difference is resolved. Then build, export fresh runtime archives, and run the relevant local tests as described in section 5 and [Milestone 11](milestone-11-author-test-sync.md).

| Behavior to review | Original local table | Tested cloud table |
| --- | --- | --- |
| LOW | Average < 10 | Average < 12 |
| HIGH | Average ≥ 10 | Average ≥ 12 |
| QC/count validation | Existing HOLD/REPEAT behavior | Intended to remain unchanged |

**When the XML comparison is difficult to read:** our browser editor reordered the populated rows, added `UI.MediaType = Web` and `RowOrdering = Automatic`, and changed XML formatting/empty-row representation. The large highlighted block therefore contains more than the threshold edit. Review conditions paired with their actions, not matching line numbers. For these two mutually exclusive conditions, either row order yields the same classification. This does not imply row order is irrelevant for every decision table.

For an ordinary incoming change with no local edits to preserve, use the tested cloud table as the visual reference, apply **Update**, and inspect the resulting local table in its normal editor. If the comparison indicates a conflict, use section 4D before applying it. Updating the local file alone does not prove that a previously exported `.dsar` contains the new rules.

### D. Conflicts and unexpected changes

| Situation | Response |
| --- | --- |
| Same artifact edited on both sides | Preserve both versions, agree the intended combined content, then resolve explicitly. ODM does not automatically merge the conflict. |
| Cloud version is the agreed version | **Override and Update** replaces the local version with the cloud version. |
| Local version is the agreed version | **Override and Publish** replaces the cloud version with the local version. |
| An addition or deletion is unexpected | Check branch, scope, and history before transferring it. An incoming deletion can remove a local artifact; an outgoing deletion can remove a remote artifact. |

Do not use an override merely to clear the list. A successful transfer can still discard an author's intended change. Use the [IBM command reference](https://www.ibm.com/docs/en/odmoc?topic=designer-synchronization-commands-in-rule) when interpreting the entry's direction and change type.

### E. Troubleshooting and handoff

| Symptom | First check |
| --- | --- |
| No changes, although the browser rule changed | Save the browser revision, refresh ODM Synchronize, and verify service/branch. Our initial `main` connection correctly showed no threshold-12 change. |
| Wizard only lists a project, not branches | Use the project's connection settings/reconnect procedure in section 4A. |
| Update or Publish is unavailable | Check whether the entry is incoming, outgoing, or conflicting and whether it belongs to the ODM participant. Inspect the exact error/menu before using an override. |
| Text Compare calls a block “outgoing” | Check the artifact's synchronization state and Local/Remote labels; a compare-pane label alone is insufficient to choose a transfer direction. |
| Local tests still behave as before | Rebuild/export the rules and verify the runner uses the newly generated archive. |
| Git shows `.syncEntries` or documentation changes | Review them separately from business-rule content. ODM synchronization does not stage, commit, or push files. |

For onboarding practice, have the new member explain the destination before clicking: **Publish → cloud; Update → local**. Use an agreed disposable learning branch and complete both a local-authored publication and a browser-authored update, with content checks and tests after each transfer.

Record a handoff with:

```text
Service / environment / Decision Center branch:
Changed artifacts and intended behavior:
Source revision / snapshot (if created):
Cloud test report and result:
Transfer direction and completion time:
Local content check / fresh export / local test result:
Git commit or PR (if created):
Outstanding work:
```

**Our evidence as of 2026-12-17:** initial Eclipse publication was observed on December 16. Cloud baseline testing passed 9/9; the unchanged baseline expectations detected the threshold change with 7 passes and 2 failures. The user reported 9/9 for the updated expectations. The Eclipse branch selection and incoming comparison were observed, and a subsequent disk check found both local conditions at 12. A clear final synchronization view and creation of `m11-threshold-12-tested` have not yet been verified. The user subsequently chose to skip the repeated local export and regression exercise and close Milestone 11 for the agreed learning scope. No fresh local runtime pass is claimed; see [Milestone 12](milestone-12-deploy-development-api.md) for the next lesson.


## 5. Generated files and Git policy

Project-specific `.gitignore` files exclude:

| Project | Generated locations |
| --- | --- |
| sampleReviewXOM | `bin/`, `target/`, `output/`; JAR/ZIP exports directly under `dist/` |
| sampleReviewRules | `output/`, `reports/`; ZIP/JAR packages under `resources/xom-libraries/` |
| sampleReviewTests | `bin/`, `target/`, `output/`, `runtime/` |

Java source, rules, BOM files, operation/deployment definitions, shared launch configurations, `.project`, `.classpath`, and `.settings` remain eligible for tracking. Archive extensions are not ignored globally: a deliberate dependency elsewhere remains visible for review.

The previously tracked `resources/xom-libraries/sampleReviewXOM.zip` was removed from the Git index, with its local bytes preserved. This supersedes the older Milestone 7 note that recommended retaining that ZIP in Git. Existing Git history still contains earlier versions; no history rewrite was performed.

**Git ignore rules do not control ODM publication.** Keep the generated XOM package available locally when needed by Decision Center. A fresh checkout will not contain it or the test runtime archives.

### Recreate the learning archives on a fresh checkout

Build the Java model first. The following macOS commands recreate a ZIP of its compiled classes in the location used by this learning project. They require the JDK `jar` tool; the bundled path below is specific to our installation. Repeat packaging after model changes. This packages existing classes, so the Eclipse build must have succeeded first.

```bash
cd "$HOME/eclipse-workspace-odm-cloud/my-odm-lib"
ODM_JAR_TOOL="/Applications/Eclipse-ODM-Cloud/Eclipse.app/Contents/Eclipse/plugins/org.eclipse.justj.openjdk.hotspot.jre.full.macosx.aarch64_21.0.5.v20241023-1957/jre/bin/jar"
test -x "$ODM_JAR_TOOL" && test -f sampleReviewXOM/bin/learning/samplereview/model/Sample.class && test -f sampleReviewXOM/bin/learning/samplereview/model/Plate.class && mkdir -p sampleReviewRules/resources/xom-libraries && "$ODM_JAR_TOOL" --create --file sampleReviewRules/resources/xom-libraries/sampleReviewXOM.zip -C sampleReviewXOM/bin .
```

Refresh `sampleReviewRules` in Eclipse afterward and review its resource changes in ODM Synchronize. This manual packaging recipe is provided for reconstruction; the successful publication used the XOM resource already present in the workspace. Server Java compatibility must still be checked before remote execution.

For local test archives, open `sampleReviewRules/deployment/localReview.dep`, ensure both operations are included, and use **Proceed to RuleApp deployment** to export to the filesystem directory `sampleReviewTests/runtime`. Our local export uses **Deploy the XOM: No** because the Java runner classpath supplies the model.

If the export produces only `localReview.jar`, extract its two rulesets with this command (Python 3 required):

```bash
cd "$HOME/eclipse-workspace-odm-cloud/my-odm-lib"
python3 - <<'PY'
from pathlib import Path
from zipfile import ZipFile

runtime = Path('sampleReviewTests/runtime')
with ZipFile(runtime / 'localReview.jar') as archive:
    if archive.testzip() is not None:
        raise RuntimeError('RuleApp archive is corrupt')
    rulesets = {
        name: archive.read(f'localReview/1.0/{name}/1.0/ruleset.dsar')
        for name in ('reviewSample', 'reviewPlate')
    }
for name, data in rulesets.items():
    destination = runtime / f'{name}.dsar'
    destination.write_bytes(data)
    print(destination, len(data), 'bytes')
PY
```

The entry paths above match our RuleApp and ruleset versions 1.0. Adjust them if those versions change. Run the saved `SampleReviewRegression` and `PlateReviewDemo` launch configurations against these regenerated archives.

### Inspect Git state

```bash
cd "$HOME/eclipse-workspace-odm-cloud/my-odm-lib"
git status --short
git diff --stat
git diff --cached --stat
git ls-files '*.zip' '*.jar' '*.dsar' '*.class'
git check-ignore -v sampleReviewRules/resources/xom-libraries/sampleReviewXOM.zip sampleReviewRules/output/localReview.jar sampleReviewTests/runtime/localReview.jar sampleReviewXOM/bin/learning/samplereview/model/Sample.class
```

Adding an ignore rule does not untrack an existing file. For a specific generated file that was accidentally added later, use `git rm --cached -- path/to/file` to stop tracking it while preserving the working copy. Commit the reviewed ignore changes and index removals together. Never use `git rm` without `--cached` for this purpose.

## Common checkpoints

- **Decision Center menu missing:** use the imported rule project in Project Explorer, not the Git working-tree folder.
- **Authenticated but Finish disabled:** click Connect in the project wizard and inspect the result.
- **Cloud edits not visible locally:** refresh the ODM Synchronize participant and check its selected branch.
- **Files missing after cloning:** regenerate ignored XOM and runtime archives before use.
- **New untracked `.syncEntries`:** this publication created local ODM connection state. Its Git policy was left unchanged by this archive cleanup; review it separately before committing.
- **Service visible but execution untested on a new setup:** inspect the published artifacts, then complete cloud testing. Runtime deployment remains a separate exercise.
