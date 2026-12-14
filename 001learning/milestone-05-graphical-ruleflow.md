# Milestone 5 — Route the sample through validation

Status: next lesson / in progress. The steps and expected results below are a guide, not a record of completed implementation or passing tests.

[Learning plan](learning-plan.md) · [Previous: first rule and debugging](milestone-04-first-rule-local-debug.md)

## Goal

Extend the existing flow so QC failure produces `HOLD`, an invalid measurement count produces `REPEAT`, and only a valid sample reaches an average calculation. Classification into `LOW` or `HIGH` comes in Milestone 6.

Imagine two inspection desks. A failed QC check sends the worksheet directly to the exit. Only a sample that passes QC visits the measurement-count desk. This prevents a later rule from overwriting `HOLD` with `REPEAT`.

Keep using the existing Java and rule projects. No new project is needed.

## Checkpoint 1 — Create the second rule

In `sampleReviewRules`, select the `rules/validation` package and create an **Action Rule** named **Repeat sample when measurement count is invalid**.

Enter and save:

```text
if
    the measurement count of 'the sample' is not 2
then
    set the review result of 'the sample' to "REPEAT";
```

Use editor completion if a phrase is not accepted. The count phrase reads Java's `getMeasurementCount()`; the result action uses `setReviewResult(...)`.

**Pause here for our first hands-on checkpoint:** confirm the rule saves without a validation error. Creating this rule does not add it to the explicitly selected rules of the existing `checkQC` task.

## Checkpoint 2 — Add a separate rule task

Open `rules/reviewSampleFlow.rfl` from Project Explorer.

Add a rule task named `checkCount`. In its Properties, use its rule selection controls to select only the new measurement-count rule. Keep `checkQC` selecting only **Hold sample when QC fails**.

A **rule task** is a place where selected rules execute. A rule's `if` still determines whether its action runs when the task is reached.

## Checkpoint 3 — Route failed QC directly to End

The intended outgoing paths from `checkQC` are:

- To `checkCount` when `'the sample' is qc passed`.
- To End using the **Else** path.

Select each transition arrow and inspect its Properties. Use the BAL condition editor for the first condition and the transition's Else option for the fallback. Replace the old unconditional `checkQC → End` path; do not leave it as an additional unconditional exit.

An arrow is a **transition**. Its condition chooses the next task; it does not itself assign a review result. Here the QC rule writes `HOLD`, and the transition routes the sample out.

## Checkpoint 4 — Calculate only after both checks pass

Add an **action task** named `calculateAverage`. An action task executes its configured instructions when reached, without selecting a collection of rules.

For this milestone, use a small diagnostic action to calculate and display the average:

```text
print the average measurement of 'the sample';
```

The navigation phrase calls our existing Java `calculateAverage()` helper. Printing lets us verify the calculation without adding a Java field or another variable yet.

Configure the paths:

- `checkCount → calculateAverage`: `the measurement count of 'the sample' is 2`.
- `checkCount → End`: Else.
- `calculateAverage → End`: unconditional.

Keep the End-node final action from Milestone 4:

```text
print the review result of 'the sample';
```

```text
Start → checkQC
           ├─ QC passes → checkCount
           │                 ├─ count = 2 → calculateAverage → End
           │                 └─ Else → End (REPEAT)
           └─ Else → End (HOLD)
```

We route using input facts (`qcPassed` and measurement count), rather than relying on a possibly old review result. The count rule has no QC condition because the flow allows only QC-passing samples to reach it.

For now a valid sample still finishes with `NOT_REVIEWED`. The average is calculated and printed, but the classification rule has not been built. Milestone 6 will complete that path.

## Checkpoint 5 — Verify each path

Duplicate the working decision-operation run configuration for separate cases. Give each a clear name and construct a fresh sample with `reviewResult = "NOT_REVIEWED"` each time. Keep the same operation and input/output parameter.

These are expected results; check them off only after running them:

- [ ] QC false, measurements `{8.0, 12.0}` → `HOLD`; calculation task is skipped.
- [ ] QC false, measurements `{8.0}` → `HOLD`; count task is skipped, so it cannot overwrite the result.
- [ ] QC true, measurements `{8.0}` → `REPEAT`; calculation is skipped.
- [ ] QC true, empty measurements → `REPEAT`; no attempt to average an empty array.
- [ ] QC true, measurements `{8.0, 12.0, 16.0}` → `REPEAT`.
- [ ] QC true, measurements `{8.0, 12.0}` → average numerically equal to `10`, followed by result `NOT_REVIEWED` pending Milestone 6.

Use breakpoints and Variables to check which tasks and rules are reached. A null Sample object and non-finite numeric values are not covered by these cases; their handling has not been defined in this lesson.

Save all artifacts, review the Problems view for the learning projects, and review the Git diff before making a checkpoint commit. No deployment is involved.

## Explain it back

- Which rule writes `HOLD`, and which arrow prevents further checking?
- Why can a QC-failing sample with one measurement not become `REPEAT`?
- How does a rule task differ from an action task?
- Why does the valid sample still show `NOT_REVIEWED` at this milestone?

## References

- [IBM: creating a ruleflow](https://www.ibm.com/docs/en/odm/9.6.0?topic=ruleflows-creating-ruleflow)
- [IBM: ruleflow overview](https://www.ibm.com/docs/en/odm/9.6.0?topic=ruleflows-overview)
- [IBM: creating an action rule](https://www.ibm.com/docs/en/odm/9.6.0?topic=rules-creating-action-rule)
