# Milestone 7 — Make the Sample Review tests repeatable

Status (2026-12-14): completed in the hands-on session. The suite reports 11 executions, 11 passed, 0 failed. The steps below remain as a repeatable walkthrough; the completion record captures the observed results. Git commit/push of these closing notes is separate.

[Learning plan](learning-plan.md) · [Previous: decision table](milestone-06-decision-table.md)

## Goal

Run a collection of Sample Review cases with one Java launch and get a clear PASS or FAIL for each case. A wrong result must fail the run instead of relying on us to notice a Console difference.

Keep our current policy:

- Failed QC → HOLD, regardless of measurement count.
- Passed QC with fewer than two measurements → REPEAT.
- Passed QC with at least two measurements and an average below 10 → LOW.
- Passed QC with at least two measurements and an average at least 10 → HIGH.

Think of the test runner as an examiner. It supplies the question (sample input), calls the actual ODM rules, and compares the answer with an answer key (expected result). The examiner must not implement a second copy of the decision rules.

## What we already know

You reported these Milestone 6 results:

- Two measurements averaging 7 → LOW.
- Two measurements averaging exactly 10 → HIGH.
- Three measurements averaging 12 → HIGH.
- Passed QC with one measurement → REPEAT, with no Average line.
- Failed QC with one measurement → HOLD, with no Average line.

These were the successful manual baseline runs. The automated results are recorded separately below.

The core working Decision Operation configurations are now saved as shared .launch files under sampleReviewRules/launch. The Java Sample class already has public setters/getters, getMeasurementCount(), and calculateAverage(). The reviewSample operation uses reviewSampleFlow and passes sample as an IN_OUT parameter.

## Approach and scope

First preserve the existing Eclipse run configurations as shared files. Then create a small Java project, sampleReviewTests, that references sampleReviewXOM and executes an exported ODM ruleset locally.

We will use a plain Java main method and explicit result comparisons for this first runner. Maven and JUnit are not necessary to learn the basic test pattern. No cloud deployment or new web service is needed.

The installed ODM 9.6 IF007 engine library contains the decision-engine loading and execution APIs. The adapter was smoke-tested against our exported ruleset before expanding the suite: LOW_TWO returned LOW with average 7.0.

An Eclipse Launch Group could launch the existing configurations in sequence, but it would not itself compare the answers or test the same Java object twice. That is why our final goal includes a Java runner.

## Terms for this lesson

- **Test case:** input plus the expected result.
- **Assertion:** a check that the actual result equals the expected result.
- **Test suite:** the collection of cases run together.
- **Regression:** a change breaks behavior that previously worked.
- **Ruleset archive:** a compiled snapshot of the ODM rules and flow that an engine can load.
- **Runtime adapter:** the small piece of Java code that loads the ruleset, supplies sample, executes it, and returns its output.

## Checkpoint 1 — Preserve the existing run configurations

1. Save all Eclipse editors and check the learning projects in Problems.
2. Under sampleReviewRules, create a regular folder named launch using New → Folder. This is not a rule package.
3. Open Run → Run Configurations → Decision Operation.
4. Select one working reviewSample configuration.
5. On its Common tab, change Save as from Local file to Shared file. Browse to the launch folder in sampleReviewRules, then Apply.
6. Confirm a .launch file appears under that folder and rerun it once.
7. Repeat for the other working Sample Review configurations.

Use clear names such as QC fails - HOLD, QC passes - one measurement - REPEAT, QC passes - LOW, and QC passes - boundary 10. The saved HOLD configuration still has QC passes in its name while its body sets qcPassed to false; renaming it remains optional naming cleanup. The function body determines the input, not the configuration name.

Shared files make the inputs reviewable in Git. Saving them does not upload them, and it does not create assertions. Do not copy the entire .metadata directory.

**Pause:** inspect one shared .launch file and confirm it still runs before exporting the rest.

## Checkpoint 2 — Write down the answer key

The runner will hold these eight independent cases. Each starts with a fresh Sample whose review result is NOT_REVIEWED.

- LOW_TWO: QC true; measurements {6.0, 8.0}; expect LOW; expected printed average 7.0.
- BOUNDARY_TEN: QC true; {8.0, 12.0}; expect HIGH; average 10.0.
- HIGH_TWO: QC true; {12.0, 14.0}; expect HIGH; average 13.0.
- HIGH_THREE: QC true; {8.0, 12.0, 16.0}; expect HIGH; average 12.0.
- EMPTY: QC true; empty array; expect REPEAT; no Average line.
- ONE: QC true; {8.0}; expect REPEAT; no Average line.
- QC_FAIL_TWO: QC false; {8.0, 12.0}; expect HOLD; no Average line.
- QC_FAIL_ONE: QC false; {8.0}; expect HOLD; no Average line.

The automated business assertion will check the returned Sample's reviewResult. Console average lines help us inspect the path, but final-result assertions alone do not prove which tasks ran. Use a breakpoint/trace check for the validation bypass paths at Checkpoint 7.

We will also add three executions of the same object at Checkpoint 6. Null Sample inputs, null measurements, NaN, and infinities are separate policy questions and are not silently assigned new expectations here.

## Checkpoint 3 — Create a small Java test project

1. Choose File → New → Java Project.
2. Name it sampleReviewTests and select JavaSE-21, matching sampleReviewXOM.
3. Use the location my-odm-lib/sampleReviewTests inside the existing Git repository. Check the location before finishing; do not accidentally create another checkout.
4. Add it to the my-odm-lib working set so it appears with the other learning projects.
5. Open Properties → Java Build Path → Projects and add sampleReviewXOM as a dependency.
6. Create package learning.samplereview.tests under src.

We will create two small classes:

- OdmSampleReviewer: loads and invokes the actual compiled ruleset.
- SampleReviewRegression: constructs test samples, checks expected results, and prints the suite summary.

Keep expected outputs and test-only helpers in this project. The decision table remains responsible for deciding LOW or HIGH.

The engine JAR found in this installation is:

```text
/Applications/Eclipse.app/Contents/Eclipse/plugins/com.ibm.rules.engine_9.6.0.0-IF007/lib/jrules-engine.jar
```

Use a named Eclipse User Library for the local ODM runtime so shared project files need not hard-code this machine's installation path. In Eclipse Settings/Preferences → Java → Build Path → User Libraries, create ODM_RUNTIME_9_6, add this JAR, then add the user library to the test project's build path. If execution identifies another required runtime dependency, verify it from the installed distribution before adding it. Do not copy all Eclipse plug-ins into the project or commit IBM runtime JARs.

**Pause:** confirm the Java project compiles and can reference Sample before writing engine calls.

## Checkpoint 4 — Export and smoke-test the real ruleset

1. Save the rule project and resolve its build errors.
2. Open the Eclipse Export wizard from sampleReviewRules and find Rule Designer → Ruleset Archive (the category wording may vary).
3. Export the current decision-engine ruleset to a local runtime folder in sampleReviewTests, with a descriptive name such as reviewSample.dsar.
4. Inspect the export settings and the resulting ruleset contract: the selected flow must be reviewSampleFlow and the parameter sample must be IN_OUT. A project export is not automatically proof that its contract matches reviewSample.dop.
5. If the project export cannot preserve that operation contract, use an operation-aware RuleApp export and identify the contained reviewSample ruleset. Review the wizard together before choosing a different path.
6. Add the generated runtime archive folder to the test project's .gitignore. Document how to reproduce the export.

The .dsar archive contains compiled rules/flow; the Java XOM classes must also be on the runner's classpath through sampleReviewXOM.

Next implement OdmSampleReviewer against the installed decision-engine API. Its responsibilities are:

- Read the archive path from a program argument; fail clearly if it is missing or cannot be loaded.
- Load the ruleset definition once per suite run.
- Create an appropriate fresh execution instance per invocation.
- Supply the Sample under the actual ruleset parameter name sample.
- Execute the exported entry point and obtain the IN_OUT output Sample.
- Return that output to the tests; propagate loading/execution errors as failures.

Use the decision-engine EngineLoader/EngineDefinition APIs supported by the installed JAR, not an assumed classic-engine example. Confirm exact signatures while implementing. The exported flow is the system under test: do not call SampleDemo or reproduce the HOLD/REPEAT/LOW/HIGH logic in Java.

Run only LOW_TWO first. Confirm that the actual ODM flow prints average 7.0 and returns LOW. This smoke test establishes that the Java-to-ODM connection works before adding more test cases.

**Pause:** do not expand the runner until this one real ruleset invocation succeeds.

## Checkpoint 5 — Add assertions and run the suite

For each independent case, the runner will:

1. Construct a fresh Sample through its Java setters.
2. Set its id, qcPassed, measurements, and initial reviewResult.
3. Call OdmSampleReviewer and inspect the returned output.
4. Compare getReviewResult() with the case's expected string.
5. Print PASS, or print FAIL with case id, inputs, expected result, and actual result.
6. Count failures and finish with a nonzero process exit if any case failed or execution raised an error.

Use explicit checks (for example, expected.equals(actual)) rather than Java's assert keyword, which can be disabled unless enabled at launch.

Example report format, not a recorded result:

```text
PASS LOW_TWO expected=LOW actual=LOW
PASS BOUNDARY_TEN expected=HIGH actual=HIGH
...
8 executions, 8 passed, 0 failed
```

In Eclipse, launch SampleReviewRegression with Run As → Java Application. Save that Java launch as a shared configuration in sampleReviewTests/launch. Use the Arguments tab for the archive path, preferably with an Eclipse workspace variable rather than an absolute user path.

After initial setup, running this saved configuration runs all cases without editing each input by hand. Rule edits still require a fresh export before this runner sees them.

## Checkpoint 6 — Reuse a sample without erasing its old result

Use one Sample instance for this sequence:

1. Set QC false and measurements {8.0}; execute; expect HOLD.
2. Change QC to true but keep one measurement; execute again; expect REPEAT.
3. Change measurements to {8.0, 12.0}; execute again; expect HIGH.

Do not reset reviewResult to NOT_REVIEWED between these calls. Feed the previously returned object into the next call and confirm the local Java XOM path retains the intended object identity; investigate if the adapter copies it. Use fresh engine execution state for each invocation so this test focuses on stale object results rather than session reuse.

These checks prove that a prior HOLD or REPEAT cannot survive when the current inputs require a new result. Running three launch configurations that each create a new object would not test this behavior.

With the eight independent cases and these three executions, the target summary is **11 executions, 11 passed, 0 failed**. This result was achieved in the session, with same object=true on the reuse checks.

## Checkpoint 7 — Prove failures are detected and inspect routing

Temporarily change LOW_TWO's expected answer in the test data from LOW to HIGH. Run the suite: it must report a failure and exit unsuccessfully. Restore LOW, save, and rerun to green. Leave the production rules unchanged during this experiment. This confirms the test harness can reject a wrong result.

Then use the existing Decision Operation debug configurations to inspect one failed-QC and one invalid-count case. Use task/rule breakpoints or the available execution trace to confirm neither reaches classification, and confirm no Average line appears. If the editor cannot place a task breakpoint, stop in the relevant rule and step through the flow. Record which technique worked.

## Routine after a rule change

1. Save and build the rule and XOM projects; resolve errors.
2. Re-export the current ruleset to the runner's configured archive path.
3. Run SampleReviewRegression.
4. Inspect its summary and failure details.
5. Use a focused Decision Operation debug configuration when a case fails.

An archive is a snapshot. A green test against yesterday's archive does not validate today's table edit. Print the archive path and modification time in the runner's report so it is clear which artifact was tested. Automating the build/export can be a later improvement.

## Common failure categories

- Java compilation error: investigate the test/XOM source and build path.
- Rule validation error: investigate the BAL, table, vocabulary, and flow in sampleReviewRules.
- Archive loading error: check the path, runtime dependencies, export format, and XOM classpath.
- Missing parameter or entry-point error: compare the exported contract with reviewSample.dop.
- Wrong business result: inspect the input, table conditions, rule selection, and route taken.
- Old behavior after editing rules: rebuild and re-export before rerunning.

Do not change expected answers just to obtain a green run. An expectation changes only when we deliberately change the policy.

## Completion record — 2026-12-14

- Created sampleReviewTests with JavaSE-21, a sampleReviewXOM dependency, and the named ODM_RUNTIME_9_6 user library.
- OdmSampleReviewer loads the real exported ruleset once, creates a fresh Engine per call, supplies sample, executes ODM, and returns the IN_OUT Sample.
- All eight independent cases passed. The same Sample was then reviewed as HOLD → REPEAT → HIGH without clearing its previous result. The identity checks printed same object=true, and the final summary was **11 executions, 11 passed, 0 failed**.
- Changing LOW_TWO's expected result to HIGH made the suite fail as intended. Restoring LOW returned all 11 executions to passing.
- Task breakpoints worked in the graphical ruleflow. The failed-QC case stopped at checkQC, then finished with HOLD and no Average line. The one-measurement QC-passing case stopped at checkQC and checkCount, then finished with REPEAT and no Average line. Neither reached classifySample. Breakpoints were disabled afterward.
- The saved Java launch reran the suite successfully. The runner prints the archive path/modification time and checks results; the ruleflow prints Average and the business result.

### Reproduce the local run

1. Save/build sampleReviewXOM and sampleReviewRules.
2. Select sampleReviewRules and use Export → Ruleset Archive. In this installation the wizard asks for the rule project and archive file, without an operation selector.
3. Export to sampleReviewTests/runtime/reviewSample.dsar. The working archive's inspected signature has sample IN_OUT of type learning.samplereview.model.Sample, and the smoke test confirmed the intended sample flow behavior. Recheck the export contract when adding another entry flow in Milestone 8.
4. Run the saved SampleReviewRegression Java launch. Its program argument is:

```text
"${workspace_loc:/sampleReviewTests/runtime/reviewSample.dsar}"
```

5. Confirm **11 executions, 11 passed, 0 failed**. Export again after changing rules; the Java launch does not rebuild the ruleset archive itself.

The .launch file is a saved recipe for starting the program: project, main class, arguments, and other settings. The launch folder is a convention that keeps these recipes together. It does not contain test results. Open Run Configurations to select and run it; double-clicking the file may simply open its XML. Another checkout can reuse it after importing the projects, configuring the local ODM user library, and recreating the ignored runtime archive.

### Troubleshooting and Git bookkeeping

- A GBRSM0276E build failure was accompanied by a null syntaxTree error in ruleflow code generation. Save All and Project → Clean for the learning XOM/rule projects restored execution. Stale build state was suspected; the exact root cause was not established.
- A misspelled OdmSampleReviewer constructor name caused Java errors. Matching the constructor to the class name and saving resolved them.
- sampleReviewTests/.gitignore contains /runtime/. The archive had already been committed, so ignoring it alone did not stop tracking it. Closing bookkeeping removes reviewSample.dsar from the Git index with git rm --cached while preserving the local file; commit that staged removal with the notes. Future exports stay local.
- The tracked sampleReviewRules/resources/xom-libraries/sampleReviewXOM.zip had identical class bytes and only changed ZIP timestamps. That rebuild-only change was restored to HEAD. Keep the existing tracked ZIP: a real model change in Milestone 8 may change its contents and needs review.
- Runtime JARs and Eclipse workspace metadata stay outside Git. Shared project configuration, source, and launches stay in Git. No commit or push is implied by completing this checklist.

## Completion checklist

- [x] Core working Decision Operation configurations and the Java regression configuration are saved as shared .launch files.
- [x] One Java invocation executes the actual exported Sample Review ruleset successfully.
- [x] All eight independent cases pass automated reviewResult assertions.
- [x] All three same-object executions pass without manually resetting the result.
- [x] The deliberate wrong-expectation check fails, then passes after restoration.
- [x] Validation paths are inspected to confirm they skip classification.
- [x] The runner reports its archive identity, case outcomes, and failure count.
- [x] A fresh export and a single saved Java launch reproduce the suite.
- [x] Git changes are reviewed; generated archives, runtime JARs, and workspace metadata are excluded.

Suggested commit: `Add repeatable Sample Review regression tests`.

## Explain it back

- How does an assertion differ from printing a result?
- Why must the test runner execute ODM rather than copy its decision logic?
- Why do we test exactly 10 as well as values on either side?
- Why does the reused-object case keep its previous result?
- Why must we export again after editing a rule?
- Does a passing result assertion alone prove which path executed?

## References

- [Eclipse: sharing launch configurations through the Common tab](https://help.eclipse.org/latest/topic/org.eclipse.jdt.doc.user/reference/ref-launchconfiguration-commontab.htm)
- [Eclipse: Launch Groups](https://help.eclipse.org/latest/topic/org.eclipse.platform.doc.isv/guide/debug_launch_groups.htm)
- [IBM: deployable packages and ruleset archives](https://www.ibm.com/docs/en/odm/9.6.0?topic=options-deployable-packages)
- [IBM: decision engine](https://www.ibm.com/docs/en/odm/9.6.0?topic=engine-decision)
- [IBM: decision-engine API](https://www.ibm.com/docs/en/odm/9.6.0?topic=engine-application-programming-interface-api-decision)

Next milestone: [evaluate a plate containing multiple samples](milestone-08-plate-review.md), using this suite to protect the single-sample behavior as the model grows.
