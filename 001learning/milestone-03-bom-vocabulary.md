# Milestone 3 — Create the BOM and business vocabulary

[Back to the learning plan](learning-plan.md)

[Previous lesson: Java XOM](milestone-02-java-xom.md)

Status: ready to begin. Follow these steps in Eclipse. Creating this lesson does not generate the BOM for you.

## What we are building

You have a working Java `Sample` class. Now we will give rule authors business terms for its data and methods.

Think of the XOM as the actual form with fields and values. The BOM describes which fields and operations a rule author can use. The vocabulary supplies readable labels and phrases. Mapping connects those business elements to the Java implementation.

For our learning application:

- **XOM:** `learning.samplereview.model.Sample`, including its getters, setters, and calculation helper.
- **BOM:** the business representation of Sample and its members.
- **Vocabulary:** terms such as sample, measurement count, and review result.
- **Rules, later:** decisions that read those values and write a result.

Generating a BOM does not create sample records or execute a decision. Your demo should still return `NOT_REVIEWED` afterwards.

## Before starting

- Save both Java files with **File → Save All**.
- Confirm `sampleReviewXOM` has no Java compilation errors. Enable **Project → Build Automatically** if it is off.
- Confirm `sampleReviewRules` is open. Its Java Execution Object Model settings should include `sampleReviewXOM` under required Java projects.
- Use the learning project, not `Nerds Rules`.
- If Milestone 2 has not been committed, save that Git checkpoint first. This makes the next change easier to review.

The earlier verification passed compilation, the demo, average calculations, and empty/null measurement checks. This lesson builds on that code.

## Step 1 — Open the BOM wizard

1. In **Rule Explorer**, expand `sampleReviewRules`.
2. Right-click its **bom** folder and choose **New → BOM Entry**.
3. Name the entry `sampleReview`.
4. Select **Create a BOM entry from a XOM**, then click **Next**.

If Project Explorer does not offer this command, use Rule Explorer for this step. Another route is selecting the rule project and choosing **Create BOM** in the Decision Service Map.

Project Explorer and Rule Explorer are two views of the same project. Switching views does not copy your files.

## Step 2 — Select the Java model

1. Click **Browse XOM**.
2. Select `platform:/sampleReviewXOM` and confirm.
3. Expand `learning.samplereview.model` and select **Sample**.
4. Keep **Load getters and setters as attributes** selected if shown.
5. Click **Next**.

Only Sample belongs in this BOM. `SampleDemo` is a Java program for testing the model, not a business concept. Leave the demo package and JRE libraries unselected.

These wizard steps follow [IBM's BOM creation procedure](https://www.ibm.com/docs/en/odm/9.6.0?topic=entries-creating-bom-entry-from-xom).

**Checkpoint:** before continuing, the selected application class should be `learning.samplereview.model.Sample`.

## Step 3 — Generate the vocabulary

On **BOM Verbalization**, keep the getter/setter options selected and enable **All Methods**. This includes `calculateAverage()`, which is not a JavaBean getter. Finish the wizard.

For this small model, All Methods is a convenient starting point. Later we can reduce the phrases exposed to authors. IBM uses this option in its [main rule project tutorial](https://www.ibm.com/docs/en/odm/9.6.0?topic=gsbr-task-1-designing-main-rule-project-in-decision-service).

Expect a BOM entry named `sampleReview` under `sampleReviewRules/bom`. Open it and expand the package, then open **Sample**.

In Project Explorer or Git, you may see separate source files such as:

- `sampleReview.bom`: model definitions.
- `sampleReview_en_US.voc`: vocabulary; the locale suffix depends on your settings.
- `sampleReview.b2x`: explicit mapping source, if generated or needed.

Rule Explorer may group related files into one BOM entry. A missing separate `.b2x` file alone does not prove a problem: matching Java elements can use automatic mapping. Inspect the editor and Problems view rather than creating a mapping file by hand.

## Step 4 — Understand the generated members

With getter/setter loading enabled, paired Java accessors normally appear as one BOM attribute. For example, `getReviewResult()` and `setReviewResult(...)` become the readable and writable `reviewResult` property.

### Sample identifier

- **Java:** `getId()` and `setId(...)`.
- **Business meaning:** which sample we are reviewing.
- **Look for:** an `id` member.

### QC status

- **Java:** `isQcPassed()` and `setQcPassed(...)`.
- **Business meaning:** whether QC passed.
- **Look for:** a Boolean `qcPassed` member.

### Measurements

- **Java:** `getMeasurements()` and `setMeasurements(...)`.
- **Business meaning:** the supplied numeric readings.
- **Look for:** a `measurements` member with an array type.

### Measurement count

- **Java:** `getMeasurementCount()`.
- **Business meaning:** how many readings are present.
- **Look for:** a read-only `measurementCount` member. There is no setter because Java calculates it from the array.

### Review result

- **Java:** `getReviewResult()` and `setReviewResult(...)`.
- **Business meaning:** the result a rule can assign.
- **Look for:** a writable `reviewResult` member.

### Average calculation

- **Java:** `calculateAverage()`.
- **Business meaning:** calculate the average of the supplied readings.
- **Look for:** a method returning a number. This is not a stored `average` field.

The getter-loading option explains why the BOM can look different from the Java method list. Do not add duplicate members just because you see `measurementCount` instead of `getMeasurementCount()`.

## Step 5 — Inspect the business phrases

Double-click a member in the BOM editor's **Members** list, or select it in **Outline**. Inspect **Member Verbalization**.

A **navigation phrase** reads a value, such as a sample's review result. An **action phrase** performs an operation, such as assigning that result.

Check these members first:

1. `qcPassed`: find the phrase expressing QC status.
2. `measurementCount`: find the phrase reading the count.
3. `reviewResult`: find both reading and assignment phrases.
4. `calculateAverage()`: confirm it has a verbalization.

ODM derives default wording from Java names. Boolean getters often produce a phrase shaped like “a sample is qc passed.” Ordinary methods can initially have code-like phrases. Inspect what your editor actually generates; examples in this lesson are meanings, not complete rules to paste. See [IBM default verbalization](https://www.ibm.com/docs/en/odm/9.6.0?topic=vocabulary-default-verbalization).

Open **Window → Show View → Vocabulary**. If absent, choose **Other** and search for Vocabulary. Select your learning BOM so the view shows vocabulary for `sampleReviewRules`, rather than the old NERDS project.

## Step 6 — Practice one small vocabulary edit

Use the identifier as a simple exercise:

1. Open the `id` member in the BOM editor.
2. In **Member Verbalization**, choose **Edit the subject used in phrases**.
3. Change the subject's singular wording from `id` to `sample identifier`. If a plural is shown, use `sample identifiers`.
4. Confirm the dialog and save with **Command+S**.
5. Inspect the updated phrase in Vocabulary.

The Java property remains `id`. You changed the business wording, not the Java field or the data stored in it.

Use the subject editor for a subject name. For other phrase changes, IBM supports the **Template** field and Content Assist. Preserve placeholders such as `{this}` and argument placeholders: they represent the object or value supplied to the phrase. See [editing a subject](https://www.ibm.com/docs/en/odm/9.6.0?topic=phrases-editing-subject-phrase) and [editing a phrase](https://www.ibm.com/docs/en/odm/9.6.0?topic=phrases-editing-phrase).

For this milestone, keep the generated QC and average phrases while you learn how they work. Record them below. We can refine awkward wording once we inspect your editor.

## Step 7 — Connect the words to execution

Consider this future rule, written here as an explanation:

```text
If the supplied sample failed QC,
set its review result to "HOLD".
```

Follow the path:

1. The author chooses QC and result phrases from the vocabulary.
2. Those phrases refer to typed BOM members.
3. Mapping connects those members to `isQcPassed()` and `setReviewResult(...)` in Java.
4. When the rules execute, they read and update the supplied Sample object.

The BOM supplies the available concepts; the author supplies the decision. A business user can later change a decision using those concepts without writing Java.

A class named Sample does not supply an actual sample for execution. In Milestone 4 we will introduce a ruleset parameter for the incoming object, then write and run the QC rule. Leave **Generate automatic variable** unchecked for now; it is a separate mechanism, not a replacement for the input/output contract.

Similarly, verbalizing `calculateAverage()` does not make it safe to call on empty measurements. Our later ruleflow must validate the measurements before calculating.

## Step 8 — Verify and save the checkpoint

Save the BOM and inspect **Problems**. Check the Resource and Path columns to distinguish learning-project issues from old NERDS issues.

Complete these checks:

- [ ] `sampleReview` appears under `sampleReviewRules/bom`.
- [ ] The application class imported into it is Sample, not SampleDemo.
- [ ] I can locate QC status, measurements, measurement count, review result, and average calculation.
- [ ] I can identify a reading phrase and an assignment phrase.
- [ ] The identifier wording changed without changing the Java `id` field.
- [ ] Vocabulary displays the learning project's business elements.
- [ ] There are no new build errors attributable to this BOM.
- [ ] I understand that no business decision has executed yet.

This milestone verifies model and vocabulary setup. Milestone 4 will verify the phrases in a real rule with an actual input object.

In Git Staging, review the new BOM/vocabulary files and any `.ruleproject` update. Keep these source artifacts in Git along with the lesson and plan. Generated Java classes and build output should stay ignored.

Suggested commit:

```text
Create Sample Review BOM and business vocabulary
```

## If something looks wrong

### Browse XOM does not show sampleReviewXOM

Check **sampleReviewRules → Properties → Java Execution Object Model → Required Java projects**. Confirm `sampleReviewXOM` is selected and open.

### Sample is missing from the class list

Save Sample.java, check its package and Java errors, and allow the Java build to finish. Reopen the wizard afterwards. Do not select the JRE as a substitute.

### A member is present but no phrase appears

Check its Member Verbalization section. An imported member and a verbalized member are different things. Use the available default verbalization action if needed; inspect any error before continuing.

### The average method is missing from the vocabulary

Confirm `calculateAverage()` is public in Sample and was selected for verbalization. All Methods includes ordinary methods as well as getters and setters.

### Java changes later do not appear in the BOM

Use **BOM Update** on the existing BOM entry and review the proposed changes. Do not create a second BOM entry for the same Sample class. Vocabulary changes may need review after a model update.

### The wizard or editor differs from these steps

Stop at that screen and share a screenshot. Keep the current model intact while we identify the matching option.

## My learning notes

- Generated QC phrase:
- Generated count phrase:
- Generated result assignment phrase:
- Generated average phrase:
- Identifier phrase after my edit:
- What XOM, BOM, vocabulary, and mapping mean in my own words:
- Errors and how I resolved them:
- Commit containing this milestone:

Next: return to [Milestone 4 in the learning plan](learning-plan.md) to write and run the first QC rule.
