# Milestone 6 — Classify the sample with a decision table

Status (2026-12-14): lesson prepared; implementation and tests are pending. Check off results only after running them in Eclipse.

[Learning plan](learning-plan.md) · [Previous: graphical ruleflow](milestone-05-graphical-ruleflow.md)

## Goal

Give a valid sample a final review result:

- Average less than 10: LOW.
- Average at least 10: HIGH.

Keep the requirement you chose in Milestone 5: QC must pass and there must be **at least two measurements** before classification. Failed QC still produces HOLD. Fewer than two measurements with QC passing still produces REPEAT.

Think of the existing flow as two inspection desks followed by a classification desk. The first desks decide whether the sample can proceed. The final desk uses a small lookup sheet to assign LOW or HIGH. That sheet is our decision table.

These thresholds belong to our learning example.

## What connects to what

- `Sample.java` in sampleReviewXOM holds the measurements and review result. Its calculateAverage() helper returns their average.
- The BOM vocabulary exposes the helper as `the average measurement of 'the sample'`.
- A decision table uses this numeric value in its condition column and sets the review result through its action column.
- A new rule task, classifySample, selects and executes the table.
- The ruleflow decides when that task can be reached.
- The existing decision operation and run configurations remain our entry point for testing.

A table row is one rule. A condition column supplies part of its IF; an action column supplies part of its THEN. Unlike a spreadsheet formula, a table cell supplies a value or comparison for the rule definition. See [IBM: decision tables](https://www.ibm.com/docs/en/odm/9.6.0?topic=work-decision-tables).

The calculateAverage action task currently **prints** an average; it does not save it in a new field. The table calls the same helper through the navigation phrase. This is enough for our small example. We do not need another Java field or ruleset parameter.

## Checkpoint 1 — Create the table

1. Save the current work in Eclipse.
2. In Project Explorer, expand sampleReviewRules → rules.
3. Right-click rules and choose New → Decision Table. If it is not offered directly, choose New → Other and search for Decision Table.
4. In the wizard, select source folder `sampleReviewRules/rules`, package `classification`, and name `Classify sample by average`.
5. Click Finish.

If the wizard requires an existing package, cancel it, create a Rule Package named classification under rules, and then create the table in that package.

Expected location:

```text
sampleReviewRules/rules/classification/Classify sample by average.dta
```

The package is a group of rules inside the existing rule project. It is not another Eclipse project.

**Pause:** inspect the new table editor together before defining its columns. Menu wording can vary between editor versions; if it differs, use the visible column-definition controls rather than guessing from an unrelated view.

## Checkpoint 2 — Define the condition column

We need one condition column, named Average, and one action column, named Review result. If the new table contains extra empty condition columns, remove only those unused columns through their header menu.

1. Open the condition column's definition, using its header context menu (Define Column) or the definition editor opened by double-clicking its header.
2. Build this condition using completion:

```text
the average measurement of 'the sample' is less than <a number>
```

3. Leave the number as an editor placeholder. Each row will provide its own value. Do not fix the threshold at 10 inside the column definition.
4. Confirm the definition and label the column Average.

The angle-bracket text represents the editor's number placeholder. Use the placeholder offered by completion if its displayed name differs. Do not add IF or THEN to a column definition.

The default comparison is less than. We will override it for the HIGH row. IBM documents that a condition cell can override the column's default operator. See [IBM: setting default operators](https://www.ibm.com/docs/en/odm/9.6.0?topic=operators-setting-default-columns).

**Pause:** confirm that the column definition accepts the average navigation phrase without a red underline.

## Checkpoint 3 — Define the action column

1. Open the action column's definition through its header.
2. Use completion to build:

```text
set the review result of 'the sample' to <a string>;
```

3. Leave the string as a placeholder so each row can supply LOW or HIGH.
4. Confirm the definition and label the column Review result.

This is the same setter phrase used by the HOLD and REPEAT rules. Only the assigned value changes.

## Checkpoint 4 — Fill two rows

Use the row context menu to insert a second row if needed. Complete each condition cell before its action cell.

Row 1:

- Average: value 10, operator less than (`<`).
- Review result: string LOW.

Row 2:

- Average: value 10, operator at least (`>=`, sometimes displayed as `≥`).
- Review result: string HIGH.

For Row 2, right-click the condition cell and use Change Operator to select at least. Enter the numeric value separately; do not assume changing the column title changes the comparison. When the cell opens a BAL expression editor, string literals are written as `"LOW"` and `"HIGH"`; the table may display them without quotes.

Inspect the resulting row statements or rule preview if available. Their meaning must be:

```text
if
    the average measurement of 'the sample' is less than 10
then
    set the review result of 'the sample' to "LOW";
```

```text
if
    the average measurement of 'the sample' is at least 10
then
    set the review result of 'the sample' to "HIGH";
```

Save the table. Check the Problems view for errors in sampleReviewRules.

### Why the boundary matters

An average of exactly 10 belongs to HIGH.

- Using `< 10` and `> 10` would leave a **gap**: neither row handles 10.
- Using `<= 10` and `>= 10` would create an **overlap**: both rows handle 10.
- Using `< 10` and `>= 10` handles the boundary once.

Read any gap or overlap warning before proceeding. These comparisons cover the ordinary finite numeric averages in our tests. Special numeric inputs such as NaN are outside this lesson's defined cases.

**Pause:** confirm two populated rows, correct operators, and no unresolved table errors. Creating the table alone does not add it to a rule task's explicit selection.

## Checkpoint 5 — Connect the table to the ruleflow

1. Open rules/reviewSampleFlow.rfl.
2. Add a **rule task** using the gear icon, and name it classifySample.
3. Select classifySample. In Properties → Rule Selection, click Edit and select only classification.Classify sample by average. Keep the rule-selection mode consistent with the existing tasks.
4. Delete only the transition arrow from calculateAverage directly to its End node.
5. Add an unconditional transition from calculateAverage to classifySample.
6. Add an unconditional transition from classifySample to that End node.
7. Keep checkQC selecting only the HOLD rule, and checkCount selecting only the REPEAT rule.
8. Save.

The completed flow should mean:

```text
Start → checkQC
           ├─ QC passes → checkCount
           │                 ├─ count >= 2 → calculateAverage → classifySample → End
           │                 └─ Else → End (REPEAT)
           └─ Else → End (HOLD)
```

The calculation transition condition remains:

```text
the measurement count of 'the sample' is at least 2
```

Use At least two measurements as its descriptive label. The REPEAT rule remains less than 2. No condition needs to be added between calculation, classification, and End.

Keep the diagnostic action:

```text
print "Average = " + the average measurement of 'the sample';
```

Keep the End action:

```text
print the review result of 'the sample';
```

The table does not need to repeat the QC and count conditions because this ruleflow protects access to it. If the table is later invoked from a different flow, that flow must provide the same validation.

## Checkpoint 6 — Test locally

Use Run → Run Configurations → Decision Operation. Duplicate a working reviewSample configuration and give each case a clear name. In Parameters & Arguments, edit the sample value using its Function body. Keep the same decision operation and input/output parameter.

Construct a fresh sample for each run, initially NOT_REVIEWED. For the first LOW case:

```java
learning.samplereview.model.Sample result =
    new learning.samplereview.model.Sample();
result.id = "LOW-001";
result.qcPassed = true;
result.measurements = new double[] {6.0, 8.0};
result.reviewResult = "NOT_REVIEWED";
return result;
```

These property assignments use the ODM parameter editor's model syntax. Ordinary Java source uses our Sample setters for its private fields.

Expected output:

```text
Average = 7.0
LOW
```

Run these cases one at a time. All results below are **expected, not yet confirmed**:

- [ ] QC true, `{6.0, 8.0}` → Average = 7.0, then LOW.
- [ ] QC true, `{8.0, 12.0}` → Average = 10.0, then HIGH. This checks the exact boundary.
- [ ] QC true, `{12.0, 14.0}` → Average = 13.0, then HIGH.
- [ ] QC true, `{8.0, 12.0, 16.0}` → Average = 12.0, then HIGH. This preserves the at-least-two requirement.
- [ ] QC true, `{8.0}` → REPEAT, with no Average line.
- [ ] QC true, empty measurements → REPEAT, with no Average line. Use `new double[0]` for this case.
- [ ] QC false, `{8.0, 12.0}` → HOLD, with no Average line.
- [ ] QC false, `{8.0}` → HOLD, with no Average line. This checks that count validation cannot overwrite HOLD.

**Pause after the first LOW run:** inspect its actual output before testing the boundary case.

## If the result is unexpected

### Average prints, but result remains NOT_REVIEWED

Check that the path actually goes through classifySample, that its Rule Selection includes this table, and that both action cells are populated and enabled. Inspect the condition operators and Problems view. Confirm you launched the updated reviewSample operation.

### Exactly 10 produces LOW or no result

Inspect both condition cells. LOW must use less than, and HIGH must include equality through at least. Row order is not a substitute for nonoverlapping conditions.

### HOLD or REPEAT gets overwritten

Inspect the diagram and task selections. The two validation exits must go directly to End. The classification table must not be selected inside checkQC or checkCount.

### A vocabulary phrase is red

Use completion to check the existing phrase and verify that reviewParameters still exposes the Sample variable as the sample. Unlike print, this numeric condition does not require string concatenation. Do not change calculateAverage() to return a string.

## Completion checkpoint

- [ ] Explain how each table row becomes an IF/THEN rule.
- [ ] Explain why classifySample is a rule task and calculateAverage is an action task.
- [ ] Confirm the boundary value 10 produces HIGH.
- [ ] Confirm three measurements are accepted after QC passes.
- [ ] Confirm validation failures bypass classification.
- [ ] Complete the test checklist and save all artifacts.
- [ ] Review changes in Git Staging before making a checkpoint commit.

Suggested commit message: `Classify valid samples with a LOW HIGH decision table`.

Expected implementation changes are the new classification package/table and reviewSampleFlow.rfl. Eclipse may update associated metadata. Review it rather than staging unrelated workspace changes. No server deployment is required for these local tests.

## Explain it back

- What does the table read, and what does it change?
- Why is an average of 10 HIGH?
- What would happen if both rows included 10?
- Why can this table assume there are at least two measurements?
- Does the calculateAverage task store an average anywhere?
- Why does creating a table not automatically make it execute?

## References

- [IBM: decision tables](https://www.ibm.com/docs/en/odm/9.6.0?topic=work-decision-tables)
- [IBM: setting default operators and overriding cell operators](https://www.ibm.com/docs/en/odm/9.6.0?topic=operators-setting-default-columns)
- [IBM: specifying cell values](https://www.ibm.com/docs/en/odm/9.6.0?topic=operators-specifying-values)
- [IBM: creating a ruleflow](https://www.ibm.com/docs/en/odm/9.6.0?topic=ruleflows-creating-ruleflow)

Next milestone: make these checks repeatable so a later rule change can be verified without manually rebuilding each input.
