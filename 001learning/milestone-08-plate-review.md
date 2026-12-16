# Milestone 8 — Evaluate a plate of samples

Status (2026-12-14): plan prepared. Plate implementation and plate test results are pending. Work through one checkpoint at a time in Eclipse.

[Learning plan](learning-plan.md) · [Previous: repeatable tests](milestone-07-repeatable-tests.md)

## Goal

Send one Plate to ODM and receive a review result for every sample it contains. Reuse the existing single-sample rules and protect their behavior with the Milestone 7 suite.

Think of a plate as a tray of forms. The outer flow picks up one form, sends it through the existing review procedure, and then picks up the next. HOLD on one form must not stop the whole tray.

## Starting point and scope

Milestone 7 finished with 11 passing executions, including eight independent samples and three evaluations of the same object. A deliberately incorrect expectation failed, and restoring it returned the suite to green. Eclipse task breakpoints confirmed the HOLD and REPEAT bypass paths.

Use the existing three implementation projects: sampleReviewXOM, sampleReviewRules, and sampleReviewTests. Add a Plate model, a plate ruleflow and operation, and a separate plate adapter/test runner. Keep the existing reviewSample operation usable. No new server, framework, or cloud deployment is needed.

The current policy continues to apply independently to each sample:

| Input | Result |
| --- | --- |
| QC fails | HOLD |
| QC passes, count below 2 | REPEAT |
| QC passes, count at least 2, average below 10 | LOW |
| QC passes, count at least 2, average at least 10 | HIGH |

## Checkpoint 1 — Baseline and input contract

1. In Eclipse, save the learning projects and check their Problems entries.
2. Run the saved SampleReviewRegression Java configuration. Record 11 executions, 11 passed, 0 failed before changing the model.
3. Review the Plate contract below before implementing its Java class.

Planned supported inputs are a non-null Plate with a non-null ordered list of non-null Sample objects. An empty list is valid: return the empty plate without reviewing any sample. Preserve list order, sample identifiers, and membership. Review results belong to samples; this lesson does not introduce a plate-wide HIGH/LOW result. Use distinct sample objects within a plate; duplicate references and concurrent mutation are outside this lesson.

Proposed handling for malformed structure: reject a null plate, null list, or null element with a clear error before reviewing the first sample. Confirm that choice during the walkthrough, then implement it consistently for both Decision Operation and Java entry points. Do not silently treat missing structure as an empty plate or invent a business result for it. Java structural checks can enforce this contract; classification remains in ODM. New policies for null measurements, NaN, or infinity remain separate from this milestone.

**Pause:** understand the difference between an empty plate and a missing plate. No new test expectation should be inferred from accidental exception behavior.

## Checkpoint 2 — Add Plate to the Java XOM

1. In sampleReviewXOM/src, open package learning.samplereview.model.
2. Use New → Class to create Plate.
3. Add a String id and a List<Sample> samples, initialized to an empty ArrayList.
4. Add normal getters/setters. Add only simple access or structural-validation helpers needed by the flow, such as getSampleCount() and getSampleAt(int index), if the BOM collection expressions are awkward.
5. Keep the loop index out of Plate: it is execution state, not business data.
6. Construct an empty plate and a two-sample plate in a small Java check. Confirm count, order, and object references without invoking ODM.

Use JavaSE-21, matching the existing projects. Do not copy or rewrite Sample's classification behavior. If we adopt structural rejection, validate the complete input before any business result is changed; a failure must not be presented as a fully reviewed plate.

**Pause:** Plate compiles, and an empty plate is representable without special placeholder samples.

## Checkpoint 3 — Update BOM and vocabulary

1. In sampleReviewRules, update the existing sampleReview BOM entry from the XOM and include Plate.
2. Review the generated changes before applying them so the customized Sample vocabulary and mappings are preserved.
3. Inspect the Plate type, samples collection element type, count, and any indexed-access helper.
4. Verify phrases for the plate and its samples in the vocabulary/editor completion. Record the actual phrases offered by this installation rather than assuming generated names.
5. Rebuild and rerun a single-sample Decision Operation to check that the original rules still compile and run.

**Pause:** the BOM recognizes Plate and Sample, with no new learning-project errors. BOM changes may regenerate the tracked XOM ZIP: inspect its contents rather than automatically discarding a real model change.

## Checkpoint 4 — Define the plate operation and iteration variables

Create plate-specific variables in a new variable set, such as plateReviewParameters:

| Variable | Purpose | External parameter? |
| --- | --- | --- |
| plate, type Plate | Input plate and reviewed output | IN_OUT on reviewPlate |
| sampleIndex, integer | Zero-based position in this execution | No |
| Existing sample variable | Current sample supplied to the reused subflow | No on reviewPlate; remains IN_OUT on reviewSample |

Create decision operation reviewPlate with reviewPlateFlow as its entry flow and plate as its sole public IN_OUT parameter. Keep reviewSample bound to reviewSampleFlow with sample IN_OUT. A ruleset variable can be internal in one operation and exposed by another; verify both signatures in the operation editors. [IBM: decision operations](https://www.ibm.com/docs/en/odm/9.6.0?topic=artifacts-decision-operations)

Initialize sampleIndex to zero on every plate execution. Initialize or clear the internal current-sample reference before the empty-list branch. Never expose the index as a required client argument.

## Checkpoint 5 — Build the outer ruleflow in Eclipse

Use the graphical editor to create this sequence. This is design pseudocode, not text to paste into BAL:

```text
Start
  → validate plate structure
  → initialize sampleIndex = 0 and current sample = null
  → more samples?
       yes → sample = plate.samples[sampleIndex]
           → reviewOneSample (subflow: reviewSampleFlow)
           → sampleIndex = sampleIndex + 1
           → back to more samples?
       else → End
```

1. Create the start/end nodes and the initialization action.
2. Add a branch with a condition equivalent to sampleIndex < plate sample count and an Else route to End.
3. Add an action that selects the current sample only after that condition succeeds.
4. Add a Subflow Task named reviewOneSample and select reviewSampleFlow in its properties.
5. Add an increment action after the subflow and connect it back to the branch.
6. Check that incrementing happens after every sample result, including HOLD and REPEAT.

Use the editor's supported BAL vocabulary for business expressions. If index/list manipulation needs a technical action, inspect the available IRL setting and validate a small action first. Exact syntax will be checked during implementation; no untested expressions are prescribed here.

IBM documents subflow tasks as references to another ruleflow, configured through the Subflow Task properties. [Creating a ruleflow](https://www.ibm.com/docs/en/odm/9.6.0?topic=ruleflows-creating-ruleflow)

**Critical pause:** run an empty plate and then a two-sample plate whose first sample produces HOLD and whose second produces LOW. Verify that finishing the inner flow returns to the outer loop. If the second sample is not reviewed, inspect the subflow return/end behavior before adding more cases. Do not duplicate the single-sample rules to work around a routing error.

## Checkpoint 6 — Debug the loop

1. Save a Decision Operation configuration for reviewPlate with a small mixed plate.
2. Add task breakpoints at sample selection, reviewOneSample, and increment.
3. Inspect plate id, sampleIndex, sample id, and reviewResult at each pause.
4. Resume through a HOLD sample and confirm the next sample is selected.
5. Repeat with a REPEAT sample before a valid sample.
6. Debug an empty plate: it must take the Else branch before any sample access or subflow invocation.
7. Disable the breakpoints when finished and save the useful configurations under sampleReviewRules/launch.

The index is like a bookmark: reset it for each new tray. A leftover index can silently skip the beginning of the next plate.

## Checkpoint 7 — Export the correct operation and add Java checks

Adding a second entry flow makes export selection important. The project-only export wizard used in Milestone 7 does not display operation selection. Do not assume changing the output filename chooses the correct flow or signature.

Use an operation-aware export, such as a deployment configuration/RuleApp archive containing reviewSample and reviewPlate. Inspect the wizard together and extract the appropriate ruleset archives for local execution. Alternatively, use a verified operation-specific ruleset export if available. Confirm each archive's signature and entry behavior before invoking it:

- reviewSample.dsar: sample IN_OUT, existing single-sample entry flow.
- reviewPlate.dsar: plate IN_OUT, plate entry flow and referenced sample subflow.

Keep both generated archives under sampleReviewTests/runtime, which is ignored by Git. Document the exact successful export procedure in this lesson. Do not overwrite the working sample archive with the plate contract.

Create OdmPlateReviewer and PlateReviewRegression in learning.samplereview.tests. Follow the working EngineLoader → EngineDefinition → fresh Engine pattern. Supply parameter plate and inspect the returned Plate. First smoke-test one LOW sample through the actual plate ruleset, then add the case matrix below. Save the runner's Java launch under sampleReviewTests/launch and pass the archive path through a workspace variable.

The Java runner creates inputs and compares expected answers. The outer ODM flow performs the iteration, and the existing ODM rules determine each sample's result. Print archive path and modification time, per-case outcomes, and a summary. Any mismatch or execution exception must fail the suite.

## Plate test answer key

Use distinct sample ids and compare each returned sample with its expected result, as well as the plate size, order, and ids. These are planned results, not recorded passes.

| Case | Inputs in list order | Expected results |
| --- | --- | --- |
| EMPTY_PLATE | No samples | Empty output; no sample tasks |
| SINGLE_LOW | QC true, {6,8} | LOW |
| MIXED_PLATE | false {8}; true {6,8}; true {8}; true {8,12}; true {8,12,16}; true {} | HOLD, LOW, REPEAT, HIGH, HIGH, REPEAT |
| REVERSED_MIXED | The same kinds of samples in reverse order | Corresponding results in reverse order |
| NEXT_PLATE | After mixed plate, a fresh plate with true {12,14} | HIGH; begins at index zero |
| REUSED_PLATE | Reuse one Plate and Sample: false {8} → true {8} → true {8,12}, preserving previous results | HOLD → REPEAT → HIGH |
| EMPTY_AFTER_NONEMPTY | After a nonempty execution, execute an empty plate | No stale sample is processed |

For structural rejection, add null plate/list/element cases only after confirming the contract at Checkpoint 1. A null element test should verify that earlier samples were not partially reviewed before rejection.

Use fresh engine execution state on each adapter call, as in Milestone 7. Reusing an engine session is a separate topic. Plate/sample object identity checks should establish that the reuse scenario really uses the original objects.

After exporting both current operations, rerun the original SampleReviewRegression and confirm all 11 executions still pass. An old archive passing does not verify new source changes.

## Checkpoint 8 — Compare with NERDS and finish

When the existing NERDS plate/specimen flow is available, inspect it read-only. Map its input collection, current item, loop state, subflow call, and termination condition to this small example. Record the actual project/artifact names inspected; this plan does not claim an unseen NERDS flow uses exactly this design.

Review Git changes: keep model source, BOM/vocabulary/mapping, variable sets, flows, operations, tests, shared launches, and notes. Exclude generated test archives, bin output, runtime JARs, and workspace metadata. A real Plate addition can change generated XOM content; review the repository's existing tracked XOM package deliberately.

Suggested commit: `Add plate review using the sample review subflow`.

## Completion checklist

- [ ] Plate model and input contract are implemented and documented.
- [ ] BOM exposes Plate while preserving Sample vocabulary.
- [ ] reviewSample and reviewPlate have the intended distinct signatures.
- [ ] Outer flow resets iteration state, guards empty input, and advances once per sample.
- [ ] HOLD and REPEAT finish one sample and allow subsequent samples to run.
- [ ] Plate cases pass automated per-sample assertions, including reuse and empty input.
- [ ] An intentionally wrong plate expectation fails; restoring it passes.
- [ ] The original 11 single-sample executions pass against a newly exported current ruleset.
- [ ] Debugger observations and the verified export steps are recorded.
- [ ] Shared launches and Git changes are reviewed; generated archives remain ignored.

## Explain it back

- What belongs in the Plate business model, and what belongs in execution state?
- Why does the empty-list check happen before selecting a sample?
- Why do we reuse the sample subflow rather than copy its rules?
- What should happen to the next sample after HOLD or REPEAT?
- Why do two decision operations need separately verified archive signatures?
- How could a stale index or stale archive produce a misleading result?

## References

- [IBM: ruleflow overview and subflow tasks](https://www.ibm.com/docs/en/odm/9.6.0?topic=ruleflows-overview)
- [IBM: creating a ruleflow](https://www.ibm.com/docs/en/odm/9.6.0?topic=ruleflows-creating-ruleflow)
- [IBM: decision operations and parameter directions](https://www.ibm.com/docs/en/odm/9.6.0?topic=artifacts-decision-operations)
- [IBM: variables available for rule authoring](https://www.ibm.com/docs/en/odm/9.6.0?topic=variables-available-rule-authoring)
- [IBM: decision-engine API](https://www.ibm.com/docs/en/odm/9.6.0?topic=engine-application-programming-interface-api-decision)

Next milestone: explore the cloud authoring and execution environments read-only.
