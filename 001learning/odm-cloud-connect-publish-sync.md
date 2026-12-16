# Connect Eclipse to ODM Cloud, publish, and synchronize

Reference date: 2026-12-16. This guide follows our `sampleReviewRules` learning service.

## Verified starting point

- Eclipse Modeling Tools 4.34 (2024-12), macOS Apple Silicon.
- IBM ODM on Cloud Rule Designer 9.5.0.1-IF020, offered by our tenant for 2025.07.
- Eclipse uses its bundled Java 21. Use the package offered by your tenant when repeating this setup; do not substitute the newest Eclipse automatically.
- Workspace: `$HOME/eclipse-workspace-odm-cloud`.
- Repository: `$HOME/eclipse-workspace-odm-cloud/my-odm-lib`.
- Projects: `sampleReviewXOM` (Java model), `sampleReviewRules` (decision service), and `sampleReviewTests` (local runners).
- Local verification passed: 8 Java files compiled against ODM 9.5; 11 sample executions passed; 4 plate-model checks passed; the plate demo returned HOLD and LOW as expected.
- At 17:18 on 2026-12-16, the browser Library showed `sampleReviewRules` in Development Decision Center. Inspecting all cloud artifacts, browser authoring, and cloud execution remain separate checks.

The installation and Zscaler truststore procedure is in the companion `odm-cloud-rule-designer-macos-onboarding.md`, saved separately in `Documents/ChatGPT/NERDS_ODM`.

## Three different destinations

| Action | Destination | Purpose |
| --- | --- | --- |
| Publish / Update in ODM Synchronize | Decision Center / Eclipse | Share editable decision-service artifacts |
| Deploy a RuleApp | Rule Execution Server | Install executable rules and required XOM |
| Git commit / push | Local Git history / Git remote | Version and share source files |

Publishing to Decision Center is like putting the editable recipe in the shared cookbook. Runtime deployment equips the kitchen to execute it. A Git push is a separate source-control operation.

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

## 4. Synchronize later changes

Synchronization applies to the selected Decision Center branch. Check that branch before transferring changes; a Git branch is a separate selection.

1. Save your edits. Open **Window → Show View → Other → Team → Synchronize**.
2. Use the Synchronize toolbar to refresh. If no participant is selected, use its drop-down → **Synchronize**, select the ODM synchronization participant, and select the connected project/branch.
3. Review each difference before applying an action:

   | Direction | Action | Transfer |
   | --- | --- | --- |
   | Outgoing: changed in Eclipse | **Publish** | Eclipse → Decision Center |
   | Incoming: changed in the browser | **Update** | Decision Center → Eclipse |
   | Conflict: changed on both sides | Compare, then deliberately resolve | Choose the intended version |

4. For conflicts, **Override and Update** retains the cloud version; **Override and Publish** retains the local version. Either can discard the other edit. Resolve the content first instead of applying an override indiscriminately.
5. Refresh again and verify the intended differences are cleared. Review deletions as carefully as modifications.

These are IBM's [Rule Designer synchronization commands](https://www.ibm.com/docs/en/odmoc?topic=designer-synchronization-commands-in-rule). This later synchronization workflow is documented for the next exercise; we have not yet verified a browser-edit round trip in this project.

After incoming rule changes, build, regenerate the local ruleset archives, and rerun the test runners. Review the source diff before making a Git commit. ODM synchronization does not commit or push Git changes.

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
- **Service visible but execution untested:** inspect the published artifacts next, then complete cloud testing and runtime deployment as separate exercises.
