# Milestone 4 — Run and debug the first rule

Status: completed in our hands-on session, 2026-12-14. This note records the working lesson; it does not claim every future test has passed.

[Learning plan](learning-plan.md) · [Previous: BOM and vocabulary](milestone-03-bom-vocabulary.md) · [Next: graphical ruleflow](milestone-05-graphical-ruleflow.md)

## What we built

We passed a Java `Sample` into a local ODM decision operation. When QC failed, our rule changed `reviewResult` from `NOT_REVIEWED` to `HOLD`. We printed the value and used the debugger to inspect execution.

Think of the sample as a worksheet moving through a review desk. Java defines the boxes on the worksheet; the business vocabulary gives those boxes readable names; rules decide what to write; the ruleflow controls which review desk comes next.

## How the pieces connect

```text
Local debug configuration creates a Sample
    ↓
reviewSample decision operation accepts sample as input/output
    ↓
reviewSampleFlow: Start → checkQC → End
                           ↓          ↓
                    QC rule runs   print result
                           ↓
                 Java Sample.reviewResult becomes HOLD
```

- **XOM:** `sampleReviewXOM` contains the executable Java `Sample` class, its getters/setters, and calculation helpers.
- **BOM:** `sampleReviewRules/bom/sampleReview.bom` describes the business model used by rule authors.
- **Vocabulary:** `sampleReview_en_US.voc` supplies readable phrases. Mapping connects BOM members to the Java model; it does not create a second independent sample.
- **Variable set:** `rules/reviewParameters.var` declares `sample`, with the verbalization `the sample`.
- **Action rule:** `rules/validation/Hold sample when QC fails.brl` contains the condition and assignment.
- **Ruleflow:** `rules/reviewSampleFlow.rfl` controls execution order. Its `checkQC` rule task selects the QC rule.
- **Decision operation:** `deployment/reviewSample.dop` selects the flow and exposes `sample` as an input/output parameter.
- **Run/debug configuration:** `QC fails - HOLD` supplies a test object for local execution. This configuration is workspace-local unless explicitly shared.

Input/output means the caller supplies the sample and receives its updated state. Printing is a separate diagnostic action.

## The rule and its Java meaning

```text
if
    it is not true that 'the sample' is qc passed
then
    set the review result of 'the sample' to "HOLD";
```

Its meaning for our model is:

```java
if (!sample.isQcPassed()) {
    sample.setReviewResult("HOLD");
}
```

`'the sample' is qc passed` comes from the navigation phrase `{this} is qc passed`. The variable phrase `'the sample'` supplies the object in place of `{this}`.

The phrase reads the actual Boolean value. It does **not** assume or set `true`. With `qcPassed = false`, the outer `it is not true that` makes the condition match.

**Navigation** obtains a value: commonly a getter, but also a method returning a value, such as our `calculateAverage()`. **Action** performs an operation: here, setting `reviewResult`. A navigation phrase can also supply a value inside an action, as in printing the review result.

## Local test input

The decision-operation parameter Function body used BOM property access:

```java
learning.samplereview.model.Sample result =
    new learning.samplereview.model.Sample();
result.id = "QC-FAIL-001";
result.qcPassed = false;
result.measurements = new double[] {8.0, 12.0};
result.reviewResult = "NOT_REVIEWED";
return result;
```

This editor accepts BOM property syntax. It is not ordinary Java source to paste into `SampleDemo.java`, where the private fields require setters.

The End node's final action prints the result:

```text
print the review result of 'the sample';
```

Observed console output: `HOLD`. If QC passes, this single rule leaves the initial result unchanged; a passing QC value does not yet mean `LOW` or `HIGH`.

## Watch the value change

1. Open the actual QC `.brl` file and put a breakpoint on the assignment line using **Toggle Breakpoint** in the editor margin.
2. Launch **QC fails - HOLD** using Debug.
3. If the configuration stops at the first statement in the flow, inspect the selected frame in the **Debug** view. This initial stop may precede the rule.
4. Resume to the rule breakpoint. In **Variables**, expand `sample` and inspect `qcPassed` and `reviewResult`.
5. A breakpoint pauses before its statement executes. Use **Step Over** to execute the assignment, then inspect `reviewResult` for `HOLD`.
6. Resume to finish. The console prints `HOLD`; `<terminated>` means the process has finished.

Use the menu/toolbar labels if Mac function keys have another purpose. Eclipse commonly uses F6 for Step Over and F8 for Resume.

The selected debug frame identifies the execution context. Merely selecting a blue box in the diagram does not establish the current execution location.

## What confused us, and what helped

- **The operation's ruleflow link opened a chooser.** Open `rules/reviewSampleFlow.rfl` in Project Explorer to edit the diagram. Select the End node and inspect its Properties to edit its final action.
- **A run finished with no visible output.** Returning an updated object does not automatically print it. We added the End-node print action.
- **An old breakpoint did not stop.** After restoring rule content, we removed and recreated the breakpoint on the current assignment line.
- **Editor contents and saved files disagreed.** Overlapping parent/child Eclipse project registrations caused save errors. We removed the parent project's workspace registration while keeping its disk contents and the child projects. We then verified the saved artifacts and operation bindings.

Our current visual group `my-odm-lib` is a **working set** containing the three projects `001learning`, `sampleReviewRules`, and `sampleReviewXOM`. A working set is like a labelled binder: it groups projects without moving their files or adding another overlapping parent project. Git still tracks their common physical repository.

## Completion evidence and next step

- The console showed `HOLD` for the QC-failing input.
- The sample was visible in Variables with its initial `NOT_REVIEWED` value.
- After fixing the breakpoint, you confirmed debugging worked.
- Measurement-count validation and classification remain future work.

Next, follow [Milestone 5](milestone-05-graphical-ruleflow.md), one checkpoint at a time.

## References

- [IBM: stepping through rule execution](https://www.ibm.com/docs/en/odm/9.6.0?topic=rulesets-stepping-through-rule-execution-code)
- [IBM: vocabulary elements](https://www.ibm.com/docs/en/odm/9.6.0?topic=vocabulary-elements)
- [Eclipse: Project Explorer](https://help.eclipse.org/latest/topic/org.eclipse.platform.doc.user/reference/ref-27.htm)
