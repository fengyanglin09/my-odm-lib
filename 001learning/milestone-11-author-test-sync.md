# Milestone 11 — Author, test, and synchronize in Decision Center

**Status (2026-12-17): complete for the agreed learning scope — cloud authoring, cloud testing, and synchronization into Eclipse. The repeated local export, regression-expectation edits, and local test rerun were explicitly skipped at the user’s request. Skipped is not a passing test result.**

[Learning plan](learning-plan.md) · [Previous milestone](milestone-10-publish-learning-service.md) · [Next milestone](milestone-12-deploy-development-api.md) · [Connection and synchronization reference](odm-cloud-connect-publish-sync.md)

## Goal

Make a deliberate business-rule change in our own Development Decision Center service, prove its behavior with cloud tests, and bring that same change back into Eclipse. Complete one checkpoint at a time using the actual screens.

Think of Decision Center as the shared recipe book. We will edit a recipe, check examples against it, and update the developer's copy. Runtime deployment is a later milestone.

## Starting evidence and scope (historical baseline)

- `sampleReviewRules` appeared in Development Decision Center Library on 2026-12-16 at 17:18.
- Cloud Eclipse runs ODM 9.5.0.1-IF020; the local regression suite passed 11 executions, four plate-model checks passed, and the plate demo returned HOLD and LOW.
- At the start of this milestone, published-artifact inspection and cloud authoring/testing were pending. The completed evidence and remaining limits are recorded below.
- Local source: `sampleReviewRules/rules/classification/Classify sample by average.dta`.
- Operation: `reviewSample`, using `reviewSampleFlow` with the `sample` IN_OUT parameter.
- Repository: `$HOME/eclipse-workspace-odm-cloud/my-odm-lib`.
- Work only in our learning service. Keep `main` as the baseline while experimenting on a separate Decision Center branch. No deployment or API credentials are required for the authoring exercise itself; server-side test access must be checked.

The prior plan combined publishing and authoring in Milestone 10. We closed its publication scope and moved the remaining authoring/testing/synchronization work here. Development deployment is now Milestone 12; Test-environment validation is Milestone 13.

## Agreed change and expected behavior

Raise the fictional classification threshold from **10 to 12**. Keep QC and measurement-count validation unchanged.

| Condition after validation | Baseline | New branch |
| --- | --- | --- |
| Average below threshold | Below 10 → LOW | Below 12 → LOW |
| Average at or above threshold | At least 10 → HIGH | At least 12 → HIGH |

Change both threshold cells together so the ranges stay adjacent. Do not change the Java average calculation, ruleflow, HOLD rule, or REPEAT rule. This is teaching data, not a clinical policy.

## Checkpoint 1 — Inspect the published service

1. In Development Decision Center, open **Library → sampleReviewRules → Branches → main → Decision Artifacts**.
2. Select all relevant project/artifact types if the table, flows, or operations are hidden.
3. Inspect `classification → Classify sample by average`. Confirm the populated rows use less than 10 → LOW and at least 10 → HIGH. Do not edit yet.
4. Inspect the two validation rules, `reviewSampleFlow`, and the `reviewSample` operation. Confirm the operation parameter matches the local IN_OUT sample contract.
5. Check Resources for `xom-libraries/sampleReviewXOM.zip`. Its presence does not prove server Java compatibility; a successful cloud test will provide stronger evidence.

**Checkpoint evidence:** screenshot of the published table and current branch. IBM documents artifact filtering and editors in [Decision artifacts](https://www.ibm.com/docs/en/odmoc?topic=rules-decision-artifacts).

## Checkpoint 2 — Create an authoring branch and baseline snapshot

1. Return to the service's **Branches** page and locate the create-branch action. Create `learning-threshold-12` from `main`. If the controls differ or are unavailable, inspect that screen before proceeding.
2. Confirm the branch displayed in the page header is `learning-threshold-12`.
3. Use the branch snapshot action to capture `m11-before-threshold-change`, with a description stating that the threshold is 10 and validation is unchanged. Inspect the available snapshot controls if necessary.
4. Leave `main` unchanged. A Decision Center branch does not create or switch a Git branch in Eclipse.

See IBM's [branching tutorial](https://www.ibm.com/docs/en/odm/9.6.0?topic=branches-task-1-creating-modifying-rules) and [snapshots](https://www.ibm.com/docs/en/odmoc?topic=branches-snapshots). The tutorial is reference material; follow the controls present in our tenant.

## Checkpoint 3 — Establish a passing cloud baseline

1. Within `learning-threshold-12`, open the **Tests** tab and select `reviewSample`. Create a test suite named `m11-sample-baseline-10` using the available create action. If the operation selector appears elsewhere, inspect the page before choosing.
2. Generate an Excel scenario template for that operation. Include an equality check on the returned sample's review result in **Expected Results**. Download the template before entering data.
3. Inspect the generated columns and their comments. The `double[]` measurements representation must come from this template; the bracketed lists below describe values, not literal spreadsheet syntax. Do not invent headers or change the generated structure.
4. Populate the nine cases below using baseline expectations. Use matching scenario IDs on the input and expected-result sheets. Initialize review result to `NOT_REVIEWED` if that input is exposed; satisfy any other required columns according to the generated model.
5. Upload the workbook, select the configured test execution server if prompted, save, and run the suite. Inspect its report for **9 scenarios, 9 passing result assertions**, with no errors or skipped result checks. Save the report and workbook as evidence.

| ID | QC passed | Measurements | Average when evaluated | Baseline 10 | New 12 |
| --- | --- | --- | --- | --- | --- |
| QC_FAIL | false | [10, 12] | Bypassed | HOLD | HOLD |
| QC_FAIL_ONE | false | [11] | Bypassed | HOLD | HOLD |
| EMPTY | true | [] | Bypassed | REPEAT | REPEAT |
| ONE | true | [11] | Bypassed | REPEAT | REPEAT |
| BELOW_OLD | true | [8, 10] | 9 | LOW | LOW |
| AT_OLD | true | [8, 12] | 10 | HIGH | LOW |
| BETWEEN | true | [10, 12] | 11 | HIGH | LOW |
| AT_NEW | true | [10, 14] | 12 | HIGH | HIGH |
| ABOVE_NEW | true | [12, 14] | 13 | HIGH | HIGH |

These cases establish the old/new boundary behavior and ensure classification does not overwrite HOLD or REPEAT. They do not replace the existing same-object reuse tests or broader plate testing.

IBM explains [Business console testing](https://www.ibm.com/docs/en/odmoc?topic=console-testing-in-business) and [Excel scenario files](https://www.ibm.com/docs/en/odmoc?topic=console-excel-scenario-files). Expected-result cells must be populated: an empty expectation can skip the check.

**If test setup fails:** capture the exact error. Distinguish a template/BOM construction problem, an absent XOM or unsupported class-file version, and unavailable test-server access. A Decision Runner instance is required for Business console testing ([IBM Decision Runner](https://www.ibm.com/docs/en/odm/9.5.0?topic=center-working-decision-runner)). Local Java tests do not substitute for completing this cloud checkpoint.

If the browser cannot generate the template, inspect **Testing and simulation → Check project** in Rule Designer for the relevant project/operation, then use its scenario-template generation workflow if appropriate. Any required BOM changes must be reviewed and synchronized to the intended branch before retrying. See [project validation](https://www.ibm.com/docs/en/odm/9.6.0?topic=files-validating-project).

## Checkpoint 4 — Edit the table and inspect history

1. Confirm `learning-threshold-12` remains selected.
2. Open `classification → Classify sample by average` and enter its edit mode.
3. Change the LOW condition from less than **10** to less than **12**.
4. Change the HIGH condition from at least **10** to at least **12**.
5. Review table validation for gaps, overlaps, and new errors. Inspect any existing empty-row warnings separately; avoid unrelated table cleanup during this exercise.
6. Save with an explanation such as: `Learning exercise: raise LOW/HIGH threshold from 10 to 12; preserve QC/count validation.`
7. Open the artifact's history/timeline and compare with the prior revision. Record the author, time, and changed values. Capture the changed table and comparison.

## Checkpoint 5 — Prove that tests detect the edit

1. Run `m11-sample-baseline-10` against the changed branch without changing its expectations. Expect **7 pass and 2 fail**, specifically AT_OLD and BETWEEN. Other failures need investigation.
2. Preserve that report. It demonstrates that the tests detect the intended behavioral difference.
3. Create a second suite/workbook named `m11-sample-threshold-12`, using the same inputs and the New 12 expectations. Keep the baseline workbook intact; change only the two affected expected outputs in the new workbook.
4. Run the new suite. Require **9 passing scenarios**, no execution errors, and populated result assertions for every case.
5. Capture snapshot `m11-threshold-12-tested` and record the successful report. Verify `main` still has threshold 10.

Do not change expectations merely to make an unexplained failure pass. They come from the agreed threshold change and validation requirements above.

## Checkpoint 6 — Bring the tested branch into Eclipse

First save local work and review Git state. The two histories are separate: Decision Center branch `learning-threshold-12` and an optional Git work branch such as `codex/m11-author-test-sync`.

```bash
cd "$HOME/eclipse-workspace-odm-cloud/my-odm-lib"
git status --short
git diff --stat
git diff --cached --stat
```

1. Preserve outstanding local edits before changing the ODM connection. Review and checkpoint the prior guide/ignore cleanup separately if it is still pending. Do not discard `.syncEntries` or unrelated work to obtain a clean screen.
2. In Project Explorer, inspect the `sampleReviewRules` Decision Center connection. It currently originated from publishing to `main`; select/reconnect to the existing **learning-threshold-12** branch for this exercise.
3. If the UI requires **Decision Center → Disconnect** before **Connect**, retain connection entries when offered. Reconnect to the existing service and intended branch; do not create a second service or change UUIDs. Inspect the branch-selection screen before completing the switch.
4. Open **Window → Show View → Other → Team → Synchronize**, select the ODM participant, and refresh. Verify the destination branch explicitly.
5. Compare the incoming decision-table change. Choose **Update** to bring Decision Center changes into Eclipse. **Publish** sends local changes to Decision Center. If there is a conflict or unexpected deletion, inspect both versions before choosing a direction; do not bulk-override.
6. Verify the Eclipse table now uses 12 in both populated conditions. Refresh synchronization and confirm the intended change is resolved.

IBM describes branch connection handling in [Publishing decision services](https://www.ibm.com/docs/en/odm/9.0.0?topic=designer-publishing-decision-services-decision-center) and the directions in [Synchronization commands](https://www.ibm.com/docs/en/odmoc?topic=designer-synchronization-commands-in-rule). The observed reconnect screens and both synchronization directions are now documented in the [reference guide](odm-cloud-connect-publish-sync.md). Branch merging into `main` is a separate decision after this exercise.

## Checkpoint 7 — Local verification (skipped by agreement)

**Skipped on 2026-12-17:** the user chose not to repeat this familiar local testing exercise. The procedure below is retained as an optional reference, not an outstanding condition for this milestone’s agreed completion. No threshold-12 local export, regression-expectation update, or sample/plate rerun is claimed. The last inspected runtime archives were from December 16 and the regression source still used threshold-10 expectations. Git commit/push remains a separate action.

1. Build and inspect Problems. Re-export `localReview.jar` and refresh both runtime `.dsar` files using the [reference guide](odm-cloud-connect-publish-sync.md). Testing stale exports would not verify the incoming edit.
2. Run the existing local regression once with its baseline expectations. With threshold 12, expect BOUNDARY_TEN and REUSE_HIGH to return LOW instead of HIGH; record these two anticipated failures.
3. Update the local test specification deliberately: BOUNDARY_TEN now expects LOW. Keep same-object reuse coverage by expecting LOW at average 10 and then changing that same object's measurements to an average of 12 and asserting HIGH. Add an explicit average-11 LOW case and retain an exact-12 HIGH case. Adjust the printed test count to match the actual checks.
4. Run the revised suite, PlateModelCheck, and PlateReviewDemo. The existing two-sample plate should still produce HOLD then LOW. Record actual counts and results; no new pass count is assumed in advance.
5. Review Git differences. Expect the table and intentional test changes plus any explained synchronization metadata. Java model and validation rules should be unchanged.

```bash
cd "$HOME/eclipse-workspace-odm-cloud/my-odm-lib"
git diff -- 'sampleReviewRules/rules/classification/Classify sample by average.dta'
git diff -- sampleReviewTests/src/learning/samplereview/tests/SampleReviewRegression.java
git status --short
```

Save the two scenario workbooks and useful exported reports under `001learning/evidence/milestone-11/` when they exist. Do not put hand-authored test data in ignored runtime/output folders. Record the cloud branch, snapshot, report time, and local test results here. Review and commit the intended source/test/evidence changes together; synchronization itself makes no Git commit or push.

## Completion record for the agreed scope

- [x] Learning branch `learning-threshold-12` and baseline snapshot `m11-before-threshold-change` identified.
- [x] Nine baseline cloud scenarios passed with one result assertion per scenario.
- [x] Both classification threshold cells changed to 12 in Decision Center.
- [x] Old expectations detected exactly AT_OLD and BETWEEN as failures (7 passed, 2 failed).
- [x] User reported all nine updated threshold-12 scenarios passed.
- [x] Correct Eclipse branch connection and incoming comparison reviewed; subsequent disk inspection found both local conditions at 12.
- [x] Both synchronization directions documented for reuse and onboarding.
- **Skipped by agreement:** fresh local export, local regression expectation changes, and local sample/plate test rerun.

Completion applies to the agreed learning scope. A detailed rule-history review, full independent inspection of every operation/XOM artifact, a final empty Synchronize view, and creation of `m11-threshold-12-tested` were not independently confirmed. Preserve these evidence limits; confirm the tested source/snapshot in Milestone 12 before deployment. Git commit/push and archival of exported cloud reports are not recorded as completed.

## Progress record

| Item | Actual result |
| --- | --- |
| Lesson prepared | 2026-12-16 |
| Scope closed | 2026-12-17, by user agreement with local testing skipped |
| Published table | Original threshold-10 table inspected in the browser |
| Branch / baseline snapshot | learning-threshold-12 / m11-before-threshold-change; snapshot visible in the test settings |
| Baseline cloud report | m11-baseline-10-run-01 — 2026-12-17_08-37-34-567; UI displayed 2:37 PM; 9 passed, 0 failed |
| Table change | < 12 → LOW and ≥ 12 → HIGH; browser metadata/automatic row ordering also changed |
| Expected-failure report | m11-baseline-10-run-01 — 2026-12-17_09-03-51-923; UI displayed 3:03 PM; 7 passed, 2 failed (AT_OLD, BETWEEN) |
| Updated cloud test | User reported 9/9 passed; final report identifier not captured in these notes |
| Tested snapshot | m11-threshold-12-tested proposed; creation not confirmed |
| Eclipse synchronization | Connected to learning-threshold-12; Local/Remote comparison inspected; local source subsequently confirmed at threshold 12 |
| Local runtime verification | SKIPPED by agreement; no new local pass result |
| Git | Changes remain for separate review; no commit/push performed as part of this closure |

The completed workbooks are `m11-sample-baseline-10.xlsx` and `m11-sample-threshold-12.xlsx`, currently saved under `$HOME/Documents/ChatGPT/NERDS_ODM/outputs/odm-m11-20261217/`. They have not yet been copied into the proposed repository evidence directory. The original blank template in Downloads is a different file despite sharing the baseline filename.

**Next action:** start [Milestone 12 — Deploy and call the Development API](milestone-12-deploy-development-api.md) by opening the learning branch’s **Deployments** tab. Use the tested cloud source; do not use the old local runtime archives as threshold-12 evidence.
